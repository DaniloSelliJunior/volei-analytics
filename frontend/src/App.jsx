import { NavLink, Route, Routes } from 'react-router-dom'
import SeletorUsuario from './components/SeletorUsuario'
import InicioView from './views/InicioView'
import PartidaView from './views/tr10/PartidaView'
import EstatisticaView from './views/tr03/EstatisticaView'
import EscalacaoView from './views/tr07/EscalacaoView'
import DashboardView from './views/tr09/DashboardView'
import JogadorView from './views/tr01/JogadorView'
import PainelJogadorView from './views/j01/PainelJogadorView'

// Rotas do sistema. Cada user story adiciona a sua rota aqui (uma linha) e a pasta em src/views/<us>/.
export default function App() {
  return (
    <>
      <header className="topo">
        <div className="topo-interno">
          <div className="topo-linha">
            <NavLink to="/" className="marca">
              <svg viewBox="0 0 40 40" aria-hidden="true">
                <circle cx="20" cy="20" r="18" fill="var(--bola)" />
                <path d="M20 2c-4 6-4 14 0 18s12 6 18 2M20 20c-6 2-12 8-12 16M20 20c4 6 4 12 1 18" fill="none" stroke="var(--marinho)" strokeWidth="2.4" strokeLinecap="round" />
              </svg>
              <span>
                <span className="marca-nome">Vôlei Analytics</span>
                <span className="marca-equipe eyebrow">Vôlei UFSCar</span>
              </span>
            </NavLink>
            <SeletorUsuario />
          </div>
          <nav className="menu" aria-label="Principal">
            <NavLink to="/" end>Início</NavLink>
            <NavLink to="/dashboard">Desempenho da equipe</NavLink>
            <NavLink to="/jogadores/eu/painel">Meu desempenho</NavLink>
            <NavLink to="/elenco">Jogadores</NavLink>
          </nav>
        </div>
      </header>
      <main className="conteudo">
        <Routes>
          <Route path="/" element={<InicioView />} />
          {/* TR.10 - Danilo */}
          <Route path="/partidas/:idEvento/sets" element={<PartidaView />} />
          {/* TR.03 - Hugo */}
          <Route path="/eventos/:idEvento/estatisticas" element={<EstatisticaView />} />
          {/* TR.07 - André */}
          <Route path="/partidas/:idEvento/escalacao" element={<EscalacaoView />} />
          {/* J.01 - Felipe */}
          <Route path="/jogadores/:idJogador/painel" element={<PainelJogadorView />} />
          <Route path="/dashboard" element={<DashboardView />} /> {/* TR.09 - Eduardo */}
          <Route path="/elenco" element={<JogadorView />} /> {/* TR.01 - Enzo */}

        </Routes>
      </main>
    </>
  )
}
