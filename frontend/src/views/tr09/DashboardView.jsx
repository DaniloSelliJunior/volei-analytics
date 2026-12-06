import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { Cell, Pie, PieChart, ResponsiveContainer, Tooltip } from 'recharts'
import Mensagem from '../../components/Mensagem'
import { api } from '../../services/api'
import { CLASSIFICACAO, dataHora, FUNDAMENTO, TIPO_EVENTO } from '../../services/formatos'
import './DashboardView.css'

const FILTROS_VAZIOS = { dataInicio: '', dataFim: '', nomeAdversario: '', tipoEvento: '' }
const MSG_PERIODO_INVALIDO = 'A Data Fim não pode ser anterior à Data Início.'
const MSG_SEM_RESULTADOS = 'Não há dados para os filtros selecionados.'
const CORES = ['#0b57d0', '#1e7b34', '#e8a317', '#b3261e', '#7b4fc9']

function percentual(valor, total) {
  return total > 0 ? Math.round((valor / total) * 1000) / 10 : 0
}

// Monta "?dataInicio=...&tipoEvento=..." só com os filtros preenchidos.
function montarConsulta(filtros) {
  const params = new URLSearchParams()
  Object.entries(filtros).forEach(([chave, valor]) => {
    if (valor.trim() !== '') params.append(chave, valor.trim())
  })
  const texto = params.toString()
  return texto ? `?${texto}` : ''
}

/**
 * TR.09 - Filtros de busca no dashboard de desempenho (dono: Eduardo).
 * «view» DashboardView do diagrama de classes de projeto: exibirDashboard, exibirFiltros,
 * informarFiltros, aplicarFiltros, exibirGraficos, exibirAlertaValidacao e exibirMensagemSemResultados.
 */
export default function DashboardView() {
  const [filtros, setFiltros] = useState(FILTROS_VAZIOS)
  const [dashboard, setDashboard] = useState(null)
  const [mensagem, setMensagem] = useState(null)
  const [carregando, setCarregando] = useState(false)

  function exibirAlertaValidacao(texto) {
    setMensagem({ tipo: 'erro', texto })
  }

  // RN-2: cada chamada recalcula todos os gráficos no backend com os filtros atuais.
  // Se o período for inválido, o backend responde 422 e a mensagem dele vira o alerta (RN-1).
  const aplicarFiltros = useCallback(async (criterios) => {
    setCarregando(true)
    try {
      const dados = await api.get(`/dashboard${montarConsulta(criterios)}`)
      setDashboard(dados)
      setMensagem(null)
    } catch (e) {
      setMensagem({ tipo: 'erro', texto: e.message })
    } finally {
      setCarregando(false)
    }
  }, [])

  // exibirDashboard: a tela já abre com os gráficos de todos os eventos encerrados (TR.05 RN-2).
  useEffect(() => {
    aplicarFiltros(FILTROS_VAZIOS)
  }, [aplicarFiltros])

  function informarFiltros(campo, valor) {
    setFiltros((atuais) => ({ ...atuais, [campo]: valor }))
  }

  function clicarAplicarFiltros(evento) {
    evento.preventDefault()
    // RN-1: a tela avisa antes de enviar; o backend valida de novo (FiltrosDashboard.validarPeriodo).
    if (filtros.dataInicio && filtros.dataFim && filtros.dataFim < filtros.dataInicio) {
      exibirAlertaValidacao(MSG_PERIODO_INVALIDO)
      return
    }
    aplicarFiltros(filtros)
  }

  function clicarLimparFiltros() {
    setFiltros(FILTROS_VAZIOS)
    aplicarFiltros(FILTROS_VAZIOS)
  }

  function exibirFiltros() {
    return (
      <form className="dashboard-filtros" onSubmit={clicarAplicarFiltros} aria-label="Filtros do dashboard">
        <label>
          Data início
          <input type="date" value={filtros.dataInicio}
            onChange={(e) => informarFiltros('dataInicio', e.target.value)} />
        </label>
        <label>
          Data fim
          <input type="date" value={filtros.dataFim}
            onChange={(e) => informarFiltros('dataFim', e.target.value)} />
        </label>
        <label>
          Adversário
          <input type="text" placeholder="Ex.: Leões" value={filtros.nomeAdversario}
            onChange={(e) => informarFiltros('nomeAdversario', e.target.value)} />
        </label>
        <label>
          Tipo de evento
          <select value={filtros.tipoEvento} onChange={(e) => informarFiltros('tipoEvento', e.target.value)}>
            <option value="">Todos</option>
            <option value="TREINO">{TIPO_EVENTO.TREINO}</option>
            <option value="PARTIDA">{TIPO_EVENTO.PARTIDA}</option>
          </select>
        </label>
        <div className="dashboard-botoes">
          <button type="submit" disabled={carregando}>Aplicar filtros</button>
          <button type="button" className="botao-secundario" onClick={clicarLimparFiltros} disabled={carregando}>
            Limpar
          </button>
        </div>
      </form>
    )
  }

  function exibirMensagemSemResultados(texto) {
    return <p className="dashboard-sem-dados" role="status">{texto}</p>
  }

  function exibirGraficos(dados) {
    return (
      <div className="dashboard-graficos">
        {dados.graficos.map((g) => {
          const fatias = g.fatias.filter((f) => f.quantidade > 0)
          return (
            <article key={g.fundamento} className="grafico">
              <h2>{FUNDAMENTO[g.fundamento]}</h2>
              <p className="grafico-total">{g.total} {g.total === 1 ? 'ação' : 'ações'}</p>
              <div className="grafico-pizza" role="img"
                aria-label={`Gráfico de ${FUNDAMENTO[g.fundamento]}: ${g.fatias
                  .map((f) => `${CLASSIFICACAO[f.classificacao] ?? f.classificacao} ${f.quantidade}`).join(', ')}`}>
                {fatias.length === 0 ? (
                  <div className="grafico-vazio">Sem registros</div>
                ) : (
                  <ResponsiveContainer width="100%" height={200}>
                    <PieChart>
                      <Pie data={fatias} dataKey="quantidade" nameKey="classificacao"
                        innerRadius={45} outerRadius={85} paddingAngle={1} isAnimationActive={false}>
                        {fatias.map((f) => (
                          <Cell key={f.classificacao}
                            fill={CORES[g.fatias.findIndex((x) => x.classificacao === f.classificacao) % CORES.length]} />
                        ))}
                      </Pie>
                      <Tooltip formatter={(valor, nome) => [
                        `${valor} (${percentual(valor, g.total)}%)`, CLASSIFICACAO[nome] ?? nome]} />
                    </PieChart>
                  </ResponsiveContainer>
                )}
              </div>
              <ul className="grafico-legenda">
                {g.fatias.map((f, i) => (
                  <li key={f.classificacao}>
                    <span className="legenda-cor" style={{ background: CORES[i % CORES.length] }} aria-hidden="true" />
                    <span className="legenda-nome">{CLASSIFICACAO[f.classificacao] ?? f.classificacao}</span>
                    <span className="legenda-valor">{f.quantidade} · {percentual(f.quantidade, g.total)}%</span>
                  </li>
                ))}
              </ul>
            </article>
          )
        })}
      </div>
    )
  }

  return (
    <section className="dashboard">
      <p><Link to="/">← Eventos</Link></p>
      <h1>Desempenho da equipe</h1>
      <p className="dashboard-info">Totais da equipe nos eventos encerrados. Use os filtros para analisar cenários específicos.</p>

      {exibirFiltros()}
      <Mensagem mensagem={mensagem} />

      {dashboard && (
        <>
          {dashboard.semDados ? exibirMensagemSemResultados(MSG_SEM_RESULTADOS) : (
            <div className="dashboard-eventos">
              <strong>{dashboard.totalEventos} {dashboard.totalEventos === 1 ? 'evento considerado' : 'eventos considerados'}:</strong>
              <ul>
                {dashboard.eventos.map((e) => (
                  <li key={e.id}>
                    {dataHora(e.dataHora).slice(0, 10)} · {TIPO_EVENTO[e.tipo]}{e.adversario ? ` vs ${e.adversario}` : ''}
                  </li>
                ))}
              </ul>
            </div>
          )}
          {exibirGraficos(dashboard)}
        </>
      )}
      {!dashboard && !mensagem && <p>Carregando…</p>}
    </section>
  )
}
