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
      exibirMensagem('sucesso', dados.formatoConcluido
        ? `Set ${numero} encerrado. Formato de disputa concluído: a partida já pode ser encerrada.`
        : `Set ${numero} encerrado.`)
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

  return (
    <section className="partida">
      <p><Link to="/">← Eventos</Link></p>
      <h1>{nomeEquipe} × {evento.adversario}</h1>
      <p className="partida-info">
        {dataHora(evento.dataHora)} · {evento.local} · {FORMATO[evento.formato]} ·{' '}
        <span className={`etiqueta etiqueta-${evento.status.toLowerCase()}`}>{STATUS_EVENTO[evento.status]}</span>
      </p>

      <div className="placar-geral" aria-label="Sets vencidos">
        <div><span className="placar-numero">{painel.setsVencidosEquipe}</span><span>{nomeEquipe}</span></div>
        <span className="placar-x">×</span>
        <div><span className="placar-numero">{painel.setsVencidosAdversario}</span><span>{evento.adversario}</span></div>
      </div>

      <Mensagem mensagem={mensagem} />

      <ol className="lista-sets">
        {sets.length === 0 && <li className="set-vazio">Nenhum set iniciado.</li>}
        {sets.map((s) => (
          <li key={s.numero} className={s.status === 'EM_ANDAMENTO' ? 'set set-andamento' : 'set'}>
            <span className="set-nome">Set {s.numero}</span>
            {s.status === 'EM_ANDAMENTO'
              ? <span className="set-status">Em andamento</span>
              : (
                <span className="set-placar">
                  {s.pontosEquipe} × {s.pontosAdversario}
                  <small>{s.vencedor === 'EQUIPE' ? nomeEquipe : evento.adversario} venceu</small>
                </span>
              )}
          </li>
        ))}
      </ol>

      {painel.setEmAndamento ? (
        <form className="form-encerrar" onSubmit={clicarEncerrarSet}>
          <h2>Encerrar set {painel.setEmAndamento}</h2>
          <label>
            {nomeEquipe}
            <input type="number" min="0" required value={placar.pontosEquipe}
              onChange={(e) => setPlacar({ ...placar, pontosEquipe: e.target.value })} />
          </label>
          <label>
            {evento.adversario}
            <input type="number" min="0" required value={placar.pontosAdversario}
              onChange={(e) => setPlacar({ ...placar, pontosAdversario: e.target.value })} />
          </label>
          <button type="submit" disabled={enviando}>Encerrar set</button>
        </form>
      ) : !painel.formatoConcluido && (
        <button className="botao-iniciar" onClick={clicarIniciarSet} disabled={enviando || !painel.podeIniciarSet}>
          Iniciar set {sets.length + 1}
        </button>
      )}

      {painel.formatoConcluido && (
        <p className="aviso">Formato de disputa concluído. Não é possível iniciar novos sets (TR.10 RN-3).</p>
      )}
    </section>
  )
}
