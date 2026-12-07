import { useCallback, useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import Mensagem from '../../components/Mensagem'
import { api } from '../../services/api'
import { dataHora, FORMATO, STATUS_EVENTO } from '../../services/formatos'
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
      exibirMensagem('sucesso', `Set ${dados.setEmAndamento} iniciado.`)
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
      exibirMensagem('sucesso', `Set ${numero} encerrado.`)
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

  return (
    <section className="partida">
      <Link to="/" className="partida-voltar">Voltar para eventos</Link>
      <h1>{nomeEquipe} × {evento.adversario}</h1>
      <ul className="partida-info">
        <li>{dataHora(evento.dataHora)}</li>
        <li>{evento.local}</li>
        <li>{FORMATO[evento.formato]}</li>
        <li><span className={`etiqueta etiqueta-${evento.status.toLowerCase()}`}>{STATUS_EVENTO[evento.status]}</span></li>
      </ul>

      <div className="placar" aria-label="Placar da partida">
        <div className="placar-sets">
          <div className="placar-lado">
            <span className="placar-numero">{painel.setsVencidosEquipe}</span>
            <span className="placar-time">{nomeEquipe}</span>
          </div>
          <span className="placar-legenda">sets</span>
          <div className="placar-lado">
            <span className="placar-numero">{painel.setsVencidosAdversario}</span>
            <span className="placar-time">{evento.adversario}</span>
          </div>
        </div>

        <ol className="lista-sets">
          {sets.length === 0 && <li className="set-vazio">Nenhum set iniciado ainda.</li>}
          {sets.map((s) => (
            <li key={s.numero} className={s.status === 'EM_ANDAMENTO' ? 'set set-andamento' : 'set'}>
              <span className="set-nome">Set {s.numero}</span>
              {s.status === 'EM_ANDAMENTO'
                ? <span className="set-status">Em andamento</span>
                : (
                  <span className="set-placar">
                    <b className={s.vencedor === 'EQUIPE' ? 'venceu' : ''}>{s.pontosEquipe}</b>
                    <span aria-hidden="true">–</span>
                    <b className={s.vencedor === 'ADVERSARIO' ? 'venceu' : ''}>{s.pontosAdversario}</b>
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
          <form className="form-encerrar" onSubmit={clicarEncerrarSet}>
            <h2>Placar final do set {painel.setEmAndamento}</h2>
            <div className="form-campos">
              <label>
                {nomeEquipe}
                <input type="number" min="0" inputMode="numeric" required value={placar.pontosEquipe}
                  onChange={(e) => setPlacar({ ...placar, pontosEquipe: e.target.value })} />
              </label>
              <span className="form-x" aria-hidden="true">×</span>
              <label>
                {evento.adversario}
                <input type="number" min="0" inputMode="numeric" required value={placar.pontosAdversario}
                  onChange={(e) => setPlacar({ ...placar, pontosAdversario: e.target.value })} />
              </label>
              <button type="submit" disabled={enviando}>Encerrar set {painel.setEmAndamento}</button>
            </div>
          </form>
        ) : !painel.formatoConcluido && (
          <div className="iniciar">
            <p>{sets.length === 0 ? 'A partida ainda não começou.' : `Set ${sets.length} encerrado. Quando a equipe voltar para a quadra, inicie o próximo.`}</p>
            <button className="botao-iniciar" onClick={clicarIniciarSet} disabled={enviando || !painel.podeIniciarSet}>
              Iniciar set {proximoSet}
            </button>
          </div>
        )}

        {painel.formatoConcluido && (
          <p className="aviso">
            {painel.setsVencidosEquipe > painel.setsVencidosAdversario ? nomeEquipe : evento.adversario} venceu
            por {Math.max(painel.setsVencidosEquipe, painel.setsVencidosAdversario)} a {Math.min(painel.setsVencidosEquipe, painel.setsVencidosAdversario)}.
            O formato de disputa foi atingido, então não dá para iniciar outro set.
          </p>
        )}
      </div>
    </section>
  )
}
