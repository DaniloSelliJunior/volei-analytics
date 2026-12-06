import { NavLink, Route, Routes } from 'react-router-dom'
import SeletorUsuario from './components/SeletorUsuario'
import InicioView from './views/InicioView'
import PartidaView from './views/tr10/PartidaView'
import EstatisticaView from './views/tr03/EstatisticaView'
import EscalacaoView from './views/tr07/EscalacaoView'
import DashboardView from './views/tr09/DashboardView'

// Rotas do sistema. Cada user story adiciona a sua rota aqui (uma linha) e a pasta em src/views/<us>/.
export default function App() {
  return (
    <>
      <header className="topo">
        <NavLink to="/" className="marca">Vôlei Analytics</NavLink>
        <SeletorUsuario />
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
          {/* J.01 - Felipe | TR.01 - Enzo: adicionar abaixo */}
          <Route path="/dashboard" element={<DashboardView />} /> {/* TR.09 - Eduardo */}

        </Routes>
      </main>
    </>
  )
}
