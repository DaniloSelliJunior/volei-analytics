import { useCallback, useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import Mensagem from '../../components/Mensagem'
import AbasPartida from '../../components/AbasPartida'
import { api } from '../../services/api'
import { data, dataHora, FUNDAMENTO, POSICAO, STATUS_EVENTO, TIPO_EVENTO } from '../../services/formatos'
import './EstatisticaView.css'

/**
 * TR.03 - Registrar e atualizar estatísticas dos jogadores durante um evento esportivo (dono: Hugo).
 * «view» EstatisticaView do diagrama de classes de projeto:
 * clicarContador, atualizarContadorTela e exibirMensagem.
 */
export default function EstatisticaView() {
  const { idEvento } = useParams()
  const [painel, setPainel] = useState(null)
  const [idJogadorSelecionado, setIdJogadorSelecionado] = useState(null)
  const [mensagem, setMensagem] = useState(null)
  const [enviandoChave, setEnviandoChave] = useState(null)

  function exibirMensagem(tipo, texto) {
    setMensagem({ tipo, texto })
  }

  const atualizarContadorTela = useCallback((idJogador, fundamento, classificacao, novoValor) => {
    setPainel((anterior) => {
      if (!anterior) return anterior
      return {
        ...anterior,
        jogadores: anterior.jogadores.map((j) => {
          if (j.id !== idJogador) return j
          return {
            ...j,
            contadores: {
              ...j.contadores,
              [fundamento]: {
                ...j.contadores[fundamento],
                [classificacao]: novoValor,
              },
            },
          }
        }),
      }
    })
  }, [])

  useEffect(() => {
    setMensagem(null)
    api.get(`/eventos/${idEvento}/estatisticas`)
      .then((dados) => {
        setPainel(dados)
        if (dados.jogadores.length > 0) {
          setIdJogadorSelecionado(dados.jogadores[0].id)
        }
        if (dados.somenteLeitura) {
          exibirMensagem('erro', 'Evento disponível apenas para leitura.')
        }
      })
      .catch((e) => exibirMensagem('erro', e.message))
  }, [idEvento])

  async function clicarContador(idJogador, fundamento, classificacao, delta) {
    const chave = `${idJogador}-${fundamento}-${classificacao}`
    setEnviandoChave(chave)
    setMensagem(null)
    try {
      const resposta = await api.post(`/eventos/${idEvento}/estatisticas/acoes`, {
        idJogador,
        fundamento,
        classificacao,
        delta,
      })
      atualizarContadorTela(resposta.idJogador, resposta.fundamento, resposta.classificacao, resposta.novoValor)
    } catch (e) {
      exibirMensagem('erro', e.message)
    } finally {
      setEnviandoChave(null)
    }
  }

  if (!painel) {
    return (
      <section>
        <Link to="/" className="voltar">‹ Eventos</Link>
        <Mensagem mensagem={mensagem} />
        {!mensagem && <p>Carregando painel de estatísticas…</p>}
      </section>
    )
  }

  const jogadorAtual = painel.jogadores.find((j) => j.id === idJogadorSelecionado) ?? painel.jogadores[0]
  const partidaSemSet = painel.tipo === 'PARTIDA' && !painel.numeroSetEmAndamento && !painel.somenteLeitura
  const bloqueado = painel.somenteLeitura || partidaSemSet

  return (
    <section className="estatisticas">
      <Link to="/" className="voltar">‹ Eventos</Link>
      <div className="cabecalho-pagina">
        <div>
          <p className="eyebrow sobretitulo">
            {TIPO_EVENTO[painel.tipo]} · {data(painel.dataHora)}{painel.local ? ` · ${painel.local}` : ''}
          </p>
          <h1>{painel.adversario ? `${painel.instituicaoNome} vs ${painel.adversario}` : TIPO_EVENTO[painel.tipo]}</h1>
        </div>
        <div className="cabecalho-etiquetas">
          {painel.numeroSetEmAndamento && (
            <span className="etiqueta etiqueta-andamento">{painel.numeroSetEmAndamento}º set em andamento</span>
          )}
          <span className={`etiqueta etiqueta-${painel.status.toLowerCase()}`}>
            {STATUS_EVENTO[painel.status]}
          </span>
        </div>
      </div>
      <AbasPartida idEvento={idEvento} ehPartida={painel.tipo === 'PARTIDA'} />

      <Mensagem mensagem={mensagem} />

      {partidaSemSet && (
        <p className="aviso-set">
          Não há set em andamento nesta partida.{' '}
          <Link to={`/partidas/${idEvento}/sets`}>Iniciar um set (TR.10)</Link> para registrar estatísticas.
        </p>
      )}

      <div className="estatisticas-layout">
        <aside className="lista-jogadores" aria-label="Elenco">
          <h2>Jogadores</h2>
          <ul>
            {painel.jogadores.map((j) => (
              <li key={j.id}>
                <button
                  type="button"
                  className={j.id === jogadorAtual?.id ? 'jogador-btn ativo' : 'jogador-btn'}
                  onClick={() => setIdJogadorSelecionado(j.id)}
                >
                  <span className="camisa">#{j.numeroCamisa}</span>
                  <span className="jogador-nome">
                    <strong>{j.nome}</strong>
                    <small>{POSICAO[j.posicao]}</small>
                  </span>
                </button>
              </li>
            ))}
          </ul>
        </aside>

        {jogadorAtual && (
          <div className="painel-fundamentos">
            <header className="jogador-cabecalho">
              <h2>#{jogadorAtual.numeroCamisa} {jogadorAtual.nome}</h2>
              <span className="etiqueta">{POSICAO[jogadorAtual.posicao]}</span>
            </header>

            <div className="grade-fundamentos">
              {jogadorAtual.fundamentosPermitidos.map((fundamento) => {
                const classificacoes = painel.classificacoesPorFundamento[fundamento] ?? []
                const valores = jogadorAtual.contadores[fundamento] ?? {}
                return (
                  <article key={fundamento} className="card-fundamento">
                    <h3>{FUNDAMENTO[fundamento] ?? fundamento}</h3>
                    <ul className="lista-classificacoes">
                      {classificacoes.map((classificacao) => {
                        const valor = valores[classificacao] ?? 0
                        const chave = `${jogadorAtual.id}-${fundamento}-${classificacao}`
                        const ocupado = enviandoChave === chave
                        return (
                          <li key={classificacao} className="linha-contador">
                            <span className="classificacao-nome">{classificacao}</span>
                            <div className="controles-contador">
                              <button
                                type="button"
                                className="btn-delta"
                                aria-label={`Decrementar ${fundamento} ${classificacao}`}
                                disabled={bloqueado || ocupado || valor <= 0}
                                onClick={() => clicarContador(jogadorAtual.id, fundamento, classificacao, -1)}
                              >
                                −
                              </button>
                              <span className="valor-contador">{valor}</span>
                              <button
                                type="button"
                                className="btn-delta btn-mais"
                                aria-label={`Incrementar ${fundamento} ${classificacao}`}
                                disabled={bloqueado || ocupado}
                                onClick={() => clicarContador(jogadorAtual.id, fundamento, classificacao, 1)}
                              >
                                +
                              </button>
                            </div>
                          </li>
                        )
                      })}
                    </ul>
                  </article>
                )
              })}
            </div>
          </div>
        )}
      </div>
    </section>
  )
}