import { NavLink, Route, Routes } from 'react-router-dom'
import SeletorUsuario from './components/SeletorUsuario'
import InicioView from './views/InicioView'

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
          {/* Cada user story adiciona sua rota abaixo: TR.10 - Danilo | TR.03 - Hugo | TR.07 - André | J.01 - Felipe | TR.01 - Enzo */}
        </Routes>
      </main>
    </>
  )
}
