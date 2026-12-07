import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import Mensagem from '../components/Mensagem'
import { api } from '../services/api'
import { data, diaEMes, FORMATO, STATUS_EVENTO, TIPO_EVENTO } from '../services/formatos'
import './InicioView.css'

// Tela inicial: partida ao vivo em destaque, atalho para o desempenho da equipe e a lista de eventos.
export default function InicioView() {
  const [eventos, setEventos] = useState([])
  const [paineis, setPaineis] = useState({})
  const [mensagem, setMensagem] = useState(null)

  useEffect(() => {
    api.get('/eventos')
      .then(async (lista) => {
        const ordenada = [...lista].sort((a, b) => b.dataHora.localeCompare(a.dataHora))
        setEventos(ordenada)
        // Placar de sets de cada partida (rota pública da TR.10), para o destaque e os cartões.
        const partidas = ordenada.filter((e) => e.tipo === 'PARTIDA')
        const resultados = await Promise.all(
          partidas.map((e) => api.get(`/eventos/${e.id}/sets`).catch(() => null)),
        )
        const mapa = {}
        partidas.forEach((e, i) => { if (resultados[i]) mapa[e.id] = resultados[i] })
        setPaineis(mapa)
      })
      .catch((e) => setMensagem({ tipo: 'erro', texto: e.message }))
  }, [])

  const aoVivo = eventos.find((e) => e.status === 'ABERTO' && paineis[e.id]?.setEmAndamento)

  return (
    <section>
      <div className={aoVivo ? 'inicio-destaques' : 'inicio-destaques sem-ao-vivo'}>
        {aoVivo && <AoVivo evento={aoVivo} painel={paineis[aoVivo.id]} />}
        <Link to="/dashboard" className="atalho-desempenho">
          <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 20V4M4 20h16M8 16v-5M12 16V7M16 16v-3" fill="none" stroke="currentColor" strokeWidth="2.2" strokeLinecap="round" /></svg>
          <span>
            <span className="eyebrow">Painel</span>
            <span className="atalho-titulo">Desempenho da equipe</span>
            <span className="atalho-texto">Ver gráficos dos eventos encerrados →</span>
          </span>
        </Link>
      </div>

      <p className="eyebrow sobretitulo">Vôlei UFSCar</p>
      <h1>Eventos</h1>
      <p className="suave">Partidas e treinos da equipe. Abra um evento para acompanhar o jogo ou rever os números.</p>
      <p><Link to="/elenco">Elenco de jogadores (TR.01)</Link></p>
      <Mensagem mensagem={mensagem} />

      <ul className="lista-eventos">
        {eventos.map((e) => <LinhaEvento key={e.id} evento={e} painel={paineis[e.id]} />)}
      </ul>
    </section>
  )
}

function AoVivo({ evento, painel }) {
  return (
    <section className="ao-vivo painel-escuro" aria-label="Partida em andamento">
      <div className="ao-vivo-topo">
        <span className="etiqueta etiqueta-andamento">Em andamento</span>
        <span className="eyebrow ao-vivo-info">{FORMATO[evento.formato]} · {painel.setEmAndamento}º set em andamento</span>
      </div>
      <div className="ao-vivo-placar">
        <span className="ao-vivo-time">{evento.instituicaoNome}</span>
        <span className="digitos ao-vivo-numeros">
          <span className="nosso">{painel.setsVencidosEquipe}</span>
          <span className="vezes">×</span>
          <span>{painel.setsVencidosAdversario}</span>
        </span>
        <span className="ao-vivo-time">{evento.adversario}</span>
      </div>
      <div className="ao-vivo-acoes">
        <Link to={`/partidas/${evento.id}/sets`} className="botao-link botao-destaque botao-grande">Acompanhar sets</Link>
        <Link to={`/eventos/${evento.id}/estatisticas`} className="botao-link botao-principal botao-grande">Registrar estatísticas</Link>
      </div>
    </section>
  )
}

function LinhaEvento({ evento, painel }) {
  const { dia, mes } = diaEMes(evento.dataHora)
  const partida = evento.tipo === 'PARTIDA'
  const detalhes = [data(evento.dataHora), partida ? FORMATO[evento.formato] : 'Sem adversário']
  if (painel && painel.sets.length > 0) detalhes.push(`Sets ${painel.setsVencidosEquipe} × ${painel.setsVencidosAdversario}`)
  if (painel?.setEmAndamento) detalhes.push(`${painel.setEmAndamento}º set em andamento`)

  return (
    <li className="evento cartao">
      <div className="evento-data" title={data(evento.dataHora)}>
        <span className="digitos">{dia}</span>
        <span className="eyebrow">{mes}</span>
      </div>
      <div className="evento-corpo">
        <div className="evento-etiquetas">
          <span className="eyebrow evento-tipo">{TIPO_EVENTO[evento.tipo]}</span>
          <span className={`etiqueta etiqueta-${evento.status.toLowerCase()}`}>{STATUS_EVENTO[evento.status]}</span>
          {painel?.setEmAndamento && <span className="etiqueta etiqueta-andamento">Em andamento</span>}
        </div>
        <p className="evento-titulo">{partida ? `vs ${evento.adversario}` : 'Treino'}</p>
        <p className="suave evento-detalhes">{detalhes.join(' · ')}</p>
      </div>
      <div className="evento-acoes">
        {partida && <Link className="botao-link" to={`/partidas/${evento.id}/escalacao`}>Escalação</Link>}
        {partida && <Link className="botao-link" to={`/partidas/${evento.id}/sets`}>Sets</Link>}
        <Link className="botao-link botao-principal" to={`/eventos/${evento.id}/estatisticas`}>Estatísticas</Link>
      </div>
    </li>
  )
}
