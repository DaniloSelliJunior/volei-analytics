import { useCallback, useEffect, useMemo, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import Mensagem from '../../components/Mensagem'
import AbasPartida from '../../components/AbasPartida'
import { api } from '../../services/api'
import { data, dataHora, FORMATO, POSICAO, STATUS_EVENTO } from '../../services/formatos'
import './EscalacaoView.css'

/**
 * TR.07 - Definir a escalação titular (6 jogadores) e o líbero antes de iniciar uma Partida (dono: André).
 * «view» EscalacaoView: abrirTelaEscalacao, exibirJogadoresDisponiveis, submeterEscalacao e exibirMensagem.
 */
export default function EscalacaoView() {
  const { idEvento } = useParams()
  const [painel, setPainel] = useState(null)
  const [selecao, setSelecao] = useState({})
  const [mensagem, setMensagem] = useState(null)
  const [enviando, setEnviando] = useState(false)

  function exibirMensagem(tipo, texto) {
    setMensagem({ tipo, texto })
  }

  const aplicarPainel = useCallback((dados) => {
    setPainel(dados)
    const mapa = {}
    for (const pos of dados.posicoes) {
      mapa[pos.codigo] = ''
    }
    for (const item of dados.itens) {
      mapa[item.posicaoQuadra] = String(item.jogadorId)
    }
    setSelecao(mapa)
  }, [])

  useEffect(() => {
    setMensagem(null)
    api.get(`/eventos/${idEvento}/escalacao`)
      .then((dados) => {
        aplicarPainel(dados)
        if (!dados.elencoSuficiente) {
          exibirMensagem('erro', `A instituição precisa ter pelo menos ${dados.minimoJogadores} jogadores ativos para definir a escalação.`)
        } else if (dados.somenteLeitura) {
          exibirMensagem('erro', 'A partida não está Aberta. Escalação disponível apenas para leitura.')
        }
      })
      .catch((e) => exibirMensagem('erro', e.message))
  }, [idEvento, aplicarPainel])

  const jogadoresDuplicados = useMemo(() => {
    const contagem = {}
    for (const idStr of Object.values(selecao)) {
      if (!idStr) continue
      contagem[idStr] = (contagem[idStr] ?? 0) + 1
    }
    const repetidos = new Set()
    for (const [idStr, total] of Object.entries(contagem)) {
      if (total > 1) repetidos.add(idStr)
    }
    return repetidos
  }, [selecao])

  function alterarPosicao(codigoPosicao, jogadorId) {
    setMensagem(null)
    setSelecao((anterior) => ({
      ...anterior,
      [codigoPosicao]: jogadorId,
    }))
  }

  async function submeterEscalacao(evento) {
    evento.preventDefault()
    if (!painel) return

    const obrigatorias = painel.posicoes.filter((p) => p.obrigatoria)
    const faltantes = obrigatorias.filter((p) => !selecao[p.codigo])
    if (faltantes.length > 0) {
      exibirMensagem(
        'erro',
        'Preencha todas as 6 posições obrigatórias de linha (Levantador, Oposto, Ponta 1, Ponta 2, Central 1 e Central 2).',
      )
      return
    }

    if (jogadoresDuplicados.size > 0) {
      exibirMensagem('erro', 'Um mesmo jogador não pode ocupar mais de uma posição na escalação.')
      return
    }

    const itens = painel.posicoes
      .filter((p) => Boolean(selecao[p.codigo]))
      .map((p) => ({
        posicaoQuadra: p.codigo,
        jogadorId: Number(selecao[p.codigo]),
      }))

    setEnviando(true)
    setMensagem(null)
    try {
      const dados = await api.put(`/eventos/${idEvento}/escalacao`, { itens })
      aplicarPainel(dados)
      exibirMensagem('sucesso', 'Escalação definida e vinculada à partida.')
    } catch (e) {
      exibirMensagem('erro', e.message)
    } finally {
      setEnviando(false)
    }
  }

  if (!painel) {
    return (
      <section>
        <Link to="/" className="voltar">‹ Eventos</Link>
        <Mensagem mensagem={mensagem} />
        {!mensagem && <p>Carregando escalação…</p>}
      </section>
    )
  }

  const { evento } = painel
  const bloqueado = painel.somenteLeitura || !painel.elencoSuficiente
  const posicoesLinha = painel.posicoes.filter((p) => p.obrigatoria)
  const posicaoLibero = painel.posicoes.find((p) => !p.obrigatoria)
  const preenchidasLinha = posicoesLinha.filter((p) => Boolean(selecao[p.codigo])).length

  return (
    <section className="escalacao">
      <Link to="/" className="voltar">‹ Eventos</Link>
      <div className="cabecalho-pagina">
        <div>
          <p className="eyebrow sobretitulo">Partida · {data(evento.dataHora)} · {FORMATO[evento.formato]}</p>
          <h1>{evento.instituicaoNome} vs {evento.adversario}</h1>
        </div>
        <span className={`etiqueta etiqueta-${evento.status.toLowerCase()}`}>{STATUS_EVENTO[evento.status]}</span>
      </div>
      {painel.dataDefinicao && (
        <p className="suave escalacao-data">Escalação definida em {dataHora(painel.dataDefinicao)}</p>
      )}
      <AbasPartida idEvento={idEvento} />

      <Mensagem mensagem={mensagem} />

      {jogadoresDuplicados.size > 0 && !painel.somenteLeitura && (
        <p className="aviso-duplicado" role="alert">
          Atenção: há jogador selecionado em mais de uma posição. Cada atleta pode ocupar apenas uma posição.
        </p>
      )}

      <form className="escalacao-form" onSubmit={submeterEscalacao}>
        <div className="escalacao-cabecalho-secao">
          <h2>Titulares de linha (obrigatório: {preenchidasLinha}/6)</h2>
          <span className="elenco-contagem">
            Elenco ativo: {painel.jogadoresAtivos.length} jogadores
          </span>
        </div>

        <div className="grade-posicoes">
          {posicoesLinha.map((pos) => {
            const valor = selecao[pos.codigo] ?? ''
            const duplicado = valor !== '' && jogadoresDuplicados.has(valor)
            return (
              <label
                key={pos.codigo}
                className={`card-posicao ${duplicado ? 'card-duplicado' : ''} ${valor ? 'card-preenchido' : ''}`}
              >
                <span className="posicao-titulo">
                  {pos.rotulo} <abbr title="Obrigatório">*</abbr>
                </span>
                <select
                  value={valor}
                  disabled={bloqueado || enviando}
                  onChange={(e) => alterarPosicao(pos.codigo, e.target.value)}
                >
                  <option value="">Selecione um jogador…</option>
                  {painel.jogadoresAtivos.map((j) => (
                    <option key={j.id} value={String(j.id)}>
                      #{j.numeroCamisa} {j.nome} ({POSICAO[j.posicao] ?? j.posicao})
                    </option>
                  ))}
                </select>
                {duplicado && <small className="texto-erro">Jogador selecionado em outra posição</small>}
              </label>
            )
          })}
        </div>

        {posicaoLibero && (
          <div className="secao-libero">
            <h2>Líbero (opcional)</h2>
            <label
              className={`card-posicao card-libero ${
                selecao[posicaoLibero.codigo] && jogadoresDuplicados.has(selecao[posicaoLibero.codigo])
                  ? 'card-duplicado'
                  : ''
              } ${selecao[posicaoLibero.codigo] ? 'card-preenchido' : ''}`}
            >
              <span className="posicao-titulo">{posicaoLibero.rotulo}</span>
              <select
                value={selecao[posicaoLibero.codigo] ?? ''}
                disabled={bloqueado || enviando}
                onChange={(e) => alterarPosicao(posicaoLibero.codigo, e.target.value)}
              >
                <option value="">Sem líbero definido</option>
                {painel.jogadoresAtivos.map((j) => (
                  <option key={j.id} value={String(j.id)}>
                    #{j.numeroCamisa} {j.nome} ({POSICAO[j.posicao] ?? j.posicao})
                  </option>
                ))}
              </select>
              {selecao[posicaoLibero.codigo] && jogadoresDuplicados.has(selecao[posicaoLibero.codigo]) && (
                <small className="texto-erro">Jogador selecionado em outra posição</small>
              )}
            </label>
          </div>
        )}

        <div className="escalacao-acoes">
          <button type="submit" disabled={bloqueado || enviando}>
            {enviando ? 'Salvando…' : 'Salvar escalação'}
          </button>
          <Link to={`/partidas/${idEvento}/sets`} className="link-secundario">
            Ir para Sets (TR.10)
          </Link>
        </div>
      </form>
    </section>
  )
}
