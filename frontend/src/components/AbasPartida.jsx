import { NavLink } from 'react-router-dom'

// Abas que ligam as telas de uma partida (TR.10 Sets, TR.03 Estatísticas, TR.07 Escalação).
// Uso: <AbasPartida idEvento={id} ehPartida={evento.tipo === 'PARTIDA'} />
export default function AbasPartida({ idEvento, ehPartida = true }) {
  const classe = ({ isActive }) => (isActive ? 'ativa' : undefined)
  return (
    <nav className="abas" aria-label="Telas do evento">
      {ehPartida && <NavLink to={`/partidas/${idEvento}/sets`} className={classe}>Sets</NavLink>}
      <NavLink to={`/eventos/${idEvento}/estatisticas`} className={classe}>Estatísticas</NavLink>
      {ehPartida && <NavLink to={`/partidas/${idEvento}/escalacao`} className={classe}>Escalação</NavLink>}
    </nav>
  )
}
