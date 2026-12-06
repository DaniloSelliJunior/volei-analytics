import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import Mensagem from '../components/Mensagem'
import { api } from '../services/api'
import { dataHora, FORMATO, STATUS_EVENTO, TIPO_EVENTO } from '../services/formatos'

// Tela inicial: lista os eventos com atalhos para as telas de cada user story.
export default function InicioView() {
  const [eventos, setEventos] = useState([])
  const [mensagem, setMensagem] = useState(null)

  useEffect(() => {
    api.get('/eventos')
      .then((lista) => setEventos([...lista].sort((a, b) => b.dataHora.localeCompare(a.dataHora))))
      .catch((e) => setMensagem({ tipo: 'erro', texto: e.message }))
  }, [])

  return (
    <section>
      <h1>Eventos esportivos</h1>
      <p><Link to="/dashboard">Desempenho da equipe (TR.09)</Link></p>
      <Mensagem mensagem={mensagem} />
      <table className="tabela">
        <thead>
          <tr>
            <th>Data</th>
            <th>Tipo</th>
            <th>Adversário</th>
            <th>Formato</th>
            <th>Status</th>
            <th>Ações</th>
          </tr>
        </thead>
        <tbody>
          {eventos.map((e) => (
            <tr key={e.id}>
              <td>{dataHora(e.dataHora)}</td>
              <td>{TIPO_EVENTO[e.tipo]}</td>
              <td>{e.adversario ?? '—'}</td>
              <td>{FORMATO[e.formato] ?? '—'}</td>
              <td><span className={`etiqueta etiqueta-${e.status.toLowerCase()}`}>{STATUS_EVENTO[e.status]}</span></td>
              <td>
                {e.tipo === 'PARTIDA' && <Link to={`/partidas/${e.id}/escalacao`}>Escalação (TR.07)</Link>}
                {e.tipo === 'PARTIDA' && ' · '}
                {e.tipo === 'PARTIDA' && <Link to={`/partidas/${e.id}/sets`}>Sets (TR.10)</Link>}
                {e.tipo === 'PARTIDA' && ' · '}
                <Link to={`/eventos/${e.id}/estatisticas`}>Estatísticas (TR.03)</Link>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}
