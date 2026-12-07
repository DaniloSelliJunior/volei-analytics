import { useCallback, useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import AbasPartida from '../../components/AbasPartida'
import Mensagem from '../../components/Mensagem'
import { api } from '../../services/api'
import { data, FORMATO, SETS_MAXIMOS, SETS_PARA_VENCER, STATUS_EVENTO } from '../../services/formatos'
import './PartidaView.css'

/**
 * TR.10 - Gerenciar o andamento dos sets (dono: Danilo).
 * «view» PartidaView do diagrama de classes de projeto: clicarIniciarSet,
 * clicarEncerrarSet, atualizarPainelSets e exibirMensagem.
 */
export default function PartidaView() {
  const { idEvento } = useParams()
  const [painel, setPainel] = useState(null)
  const [placar, setPlacar] = useState({ pontosEquipe: '', pontosAdversario: '' })
  const [mensagem, setMensagem] = useState(null)
  const [enviando, setEnviando] = useState(false)

  function exibirMensagem(tipo, texto) {
    setMensagem({ tipo, texto })
  }

  const atualizarPainelSets = useCallback((dados) => {
    setPainel(dados)
  }, [])

  useEffect(() => {
    api.get(`/eventos/${idEvento}/sets`)
      .then(atualizarPainelSets)
      .catch((e) => exibirMensagem('erro', e.message))
  }, [idEvento, atualizarPainelSets])

  async function clicarIniciarSet() {
    setEnviando(true)
    try {
      const dados = await api.post(`/eventos/${idEvento}/sets`)
      atualizarPainelSets(dados)
      exibirMensagem('sucesso', `${dados.setEmAndamento}º set iniciado.`)
    } catch (e) {
      exibirMensagem('erro', e.message)
    } finally {
      setEnviando(false)
    }
  }

  async function clicarEncerrarSet(evento) {
    evento.preventDefault()
    const numero = painel.setEmAndamento
    setEnviando(true)
    try {
      const dados = await api.post(`/eventos/${idEvento}/sets/encerrar`, {
        pontosEquipe: Number(placar.pontosEquipe),
        pontosAdversario: Number(placar.pontosAdversario),
      })
      atualizarPainelSets(dados)
      setPlacar({ pontosEquipe: '', pontosAdversario: '' })
      exibirMensagem('sucesso', `${numero}º set encerrado em ${placar.pontosEquipe}–${placar.pontosAdversario}.`)
    } catch (e) {
      exibirMensagem('erro', e.message)
    } finally {
      setEnviando(false)
    }
  }

  if (!painel) {
    return (
      <section>
        <Mensagem mensagem={mensagem} />
        {!mensagem && <p>Carregando…</p>}
      </section>
    )
  }

  const { evento, sets } = painel
  const nomeEquipe = evento.instituicaoNome
  const proximoSet = sets.length + 1
  const totalSets = SETS_MAXIMOS[evento.formato] ?? sets.length
  const vagas = Array.from({ length: Math.max(totalSets, sets.length) }, (_, i) => sets[i] ?? { numero: i + 1, futuro: true })
  const vencedor = painel.setsVencidosEquipe > painel.setsVencidosAdversario ? nomeEquipe : evento.adversario

  return (
    <section className="partida">
      <Link to="/" className="voltar">‹ Eventos</Link>
      <div className="cabecalho-pagina">
        <div>
          <p className="eyebrow sobretitulo">Partida · {data(evento.dataHora)} · {FORMATO[evento.formato]}</p>
          <h1>{nomeEquipe} vs {evento.adversario}</h1>
        </div>
        <span className={`etiqueta etiqueta-${evento.status.toLowerCase()}`}>{STATUS_EVENTO[evento.status]}</span>
      </div>
      <AbasPartida idEvento={idEvento} />

      <div className="placar painel-escuro" aria-label="Placar da partida">
        <p className="eyebrow placar-legenda">
          Sets vencidos · {FORMATO[evento.formato]} · vence quem fizer {SETS_PARA_VENCER[evento.formato]}
        </p>
        <div className="placar-sets">
          <div className="placar-lado placar-nos">
            <span className="eyebrow placar-papel">Nossa equipe</span>
            <span className="placar-time">{nomeEquipe}</span>
          </div>
          <span className="digitos placar-numeros">
            <span className="nosso">{painel.setsVencidosEquipe}</span>
            <span className="vezes">×</span>
            <span>{painel.setsVencidosAdversario}</span>
          </span>
          <div className="placar-lado">
            <span className="eyebrow placar-papel">Adversário</span>
            <span className="placar-time">{evento.adversario}</span>
          </div>
        </div>

        <ol className="lista-sets">
          {vagas.map((s) => (
            <li key={s.numero} className={s.futuro ? 'set set-futuro' : s.status === 'EM_ANDAMENTO' ? 'set set-andamento' : 'set'}>
              <span className="eyebrow set-nome">{s.numero}º set</span>
              {s.futuro && <span className="set-vazio" aria-label="ainda não jogado">—</span>}
              {s.status === 'EM_ANDAMENTO' && <span className="etiqueta etiqueta-andamento">Em andamento</span>}
              {s.status === 'ENCERRADO' && (
                <span className="digitos set-placar">
                  <span className={s.vencedor === 'EQUIPE' ? 'venceu' : ''}>{s.pontosEquipe}</span>
                  <span aria-hidden="true">–</span>
                  <span className={s.vencedor === 'ADVERSARIO' ? 'venceu' : ''}>{s.pontosAdversario}</span>
                  <span className="sr-only">, {s.vencedor === 'EQUIPE' ? nomeEquipe : evento.adversario} venceu</span>
                </span>
              )}
            </li>
          ))}
        </ol>
      </div>

      <div className="partida-acao">
        <Mensagem mensagem={mensagem} />

        {painel.setEmAndamento ? (
          <form className="form-encerrar cartao" onSubmit={clicarEncerrarSet}>
            <h2>Encerrar o {painel.setEmAndamento}º set</h2>
            <p className="suave">Digite o placar final dos dois lados.</p>
            <div className="form-campos">
              <label>
                <span className="eyebrow">{nomeEquipe}</span>
                <input type="number" min="0" inputMode="numeric" required placeholder="0" value={placar.pontosEquipe}
                  onChange={(e) => setPlacar({ ...placar, pontosEquipe: e.target.value })} />
              </label>
              <span className="form-x" aria-hidden="true">×</span>
              <label>
                <span className="eyebrow">{evento.adversario}</span>
                <input type="number" min="0" inputMode="numeric" required placeholder="0" value={placar.pontosAdversario}
                  onChange={(e) => setPlacar({ ...placar, pontosAdversario: e.target.value })} />
              </label>
            </div>
            <button type="submit" className="botao-grande" disabled={enviando}>Encerrar set</button>
          </form>
        ) : !painel.formatoConcluido && evento.status === 'ABERTO' && (
          <div className="iniciar cartao">
            <div>
              <h2>{sets.length === 0 ? 'Partida ainda não começou' : `${sets.length}º set encerrado`}</h2>
              <p className="suave">{sets.length === 0 ? 'Inicie o 1º set quando as equipes entrarem em quadra.' : 'Quando a equipe voltar para a quadra, inicie o próximo set.'}</p>
            </div>
            <button className="botao-iniciar botao-grande botao-destaque" onClick={clicarIniciarSet} disabled={enviando || !painel.podeIniciarSet}>
              Iniciar {proximoSet}º set
            </button>
          </div>
        )}

        {painel.formatoConcluido && (
          <div className="aviso cartao">
            <span className="aviso-trofeu" aria-hidden="true">
              <svg viewBox="0 0 24 24"><path d="M8 21h8M12 17v4M7 4h10v5a5 5 0 0 1-10 0zM17 5h3v2a3 3 0 0 1-3 3M7 5H4v2a3 3 0 0 0 3 3" /></svg>
            </span>
            <div>
              <p className="eyebrow">Partida decidida</p>
              <h2>{vencedor} venceu por {Math.max(painel.setsVencidosEquipe, painel.setsVencidosAdversario)} a {Math.min(painel.setsVencidosEquipe, painel.setsVencidosAdversario)}</h2>
              <p className="suave">O formato {FORMATO[evento.formato]} foi atingido. Não é possível iniciar outro set.</p>
            </div>
          </div>
        )}

        {evento.status !== 'ABERTO' && (
          <Mensagem mensagem={{ tipo: 'info', titulo: `Partida ${STATUS_EVENTO[evento.status].toLowerCase()}`, texto: 'O placar fica disponível só para consulta.' }} />
        )}
      </div>
    </section>
  )
}
