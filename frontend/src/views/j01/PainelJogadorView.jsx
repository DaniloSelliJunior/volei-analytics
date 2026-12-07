import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { Cell, Pie, PieChart, ResponsiveContainer, Tooltip } from 'recharts'
import Mensagem from '../../components/Mensagem'
import { api } from '../../services/api'
import { CLASSIFICACAO, FUNDAMENTO, POSICAO } from '../../services/formatos'
import './PainelJogadorView.css'

const CORES = ['#1447e6', '#ffc629', '#f0803a', '#0e9f8a', '#8493b8']
const MSG_SEM_DADOS = 'Ainda não há estatísticas de eventos encerrados para exibir.'

function percentual(valor, total) {
  return total > 0 ? Math.round((valor / total) * 1000) / 10 : 0
}

/**
 * J.01 - Painel de estatísticas individuais e médias da equipe (dono: Felipe).
 * «view» PainelJogadorView do diagrama de classes de projeto (UC-11):
 * obterPainel, exibirPainel, exibirGraficos, exibirMensagem e exibirErro.
 * Rota /jogadores/:idJogador/painel; com "eu" mostra o painel do próprio jogador logado.
 */
export default function PainelJogadorView() {
  const { idJogador } = useParams()
  const [painel, setPainel] = useState(null)
  const [mensagem, setMensagem] = useState(null)
  const [carregando, setCarregando] = useState(true)

  // obterPainel: a rota já exige perfil de Jogador; o backend bloqueia painel de outro jogador (RN-3).
  useEffect(() => {
    let ativo = true
    setCarregando(true)
    setMensagem(null)
    api.get(`/jogadores/${idJogador}/painel`)
      .then((dados) => { if (ativo) setPainel(dados) })
      .catch((e) => { if (ativo) setMensagem({ tipo: 'erro', texto: e.message }) })
      .finally(() => { if (ativo) setCarregando(false) })
    return () => { ativo = false }
  }, [idJogador])

  if (mensagem) {
    return exibirErro(mensagem.texto)
  }

  if (carregando || !painel) {
    return (
      <section>
        <Link to="/" className="voltar">‹ Início</Link>
        <p>Carregando painel de desempenho…</p>
      </section>
    )
  }

  return exibirPainel(painel)
}

/** Página de erro amigável (RN-3/RNF-8): acesso bloqueado ou jogador sem vínculo. */
function exibirErro(texto) {
  return (
    <section className="pj-erro cartao">
      <p className="eyebrow sobretitulo">Acesso ao painel</p>
      <h1>Não foi possível abrir este painel</h1>
      <Mensagem mensagem={{ tipo: 'erro', texto }} />
      <p className="suave">
        Cada jogador só pode ver as próprias estatísticas. Se você acredita que isso é um engano,
        fale com o treinador da sua equipe.
      </p>
      <p className="pj-erro-acoes">
        <Link to="/" className="botao-link">Voltar ao início</Link>
        <Link to="/jogadores/eu/painel" className="botao-link botao-principal">Ir para o meu desempenho</Link>
      </p>
    </section>
  )
}

function exibirPainel(painel) {
  const { jogador } = painel
  return (
    <section className="painel-jogador">
      <Link to="/" className="voltar">‹ Início</Link>

      <div className="cabecalho-pagina">
        <div>
          <p className="eyebrow sobretitulo">
            Meu desempenho · {POSICAO[jogador.posicao] ?? jogador.posicao} · {jogador.instituicaoNome}
          </p>
          <h1>#{jogador.numeroCamisa} {jogador.nome}</h1>
        </div>
      </div>
      <p className="pj-info">
        Somente leitura. Todos os gráficos consideram apenas os eventos <strong>encerrados</strong> da sua
        instituição.
      </p>

      <section className="pj-secao" aria-labelledby="pj-titulo-individual">
        <h2 id="pj-titulo-individual" className="titulo-secao">Estatísticas individuais</h2>
        <p className="pj-secao-sub">
          Apenas os fundamentos permitidos para a sua posição ({POSICAO[jogador.posicao] ?? jogador.posicao}).
        </p>
        {painel.temDadosIndividuais ? (
          exibirGraficos(painel.individuais)
        ) : (
          <p className="pj-sem-dados" role="status">{MSG_SEM_DADOS}</p>
        )}
      </section>

      <section className="pj-secao" aria-labelledby="pj-titulo-equipe">
        <h2 id="pj-titulo-equipe" className="titulo-secao">Médias consolidadas da equipe</h2>
        <p className="pj-secao-sub">
          Totais de toda a equipe nos eventos encerrados, somados por classificação — sem identificar
          nenhum jogador individualmente.
        </p>
        {painel.temDadosEquipe ? (
          exibirGraficos(painel.equipe)
        ) : (
          <p className="pj-sem-dados" role="status">{MSG_SEM_DADOS}</p>
        )}
      </section>
    </section>
  )
}

function exibirGraficos(graficos) {
  return (
    <div className="pj-grade">
      {graficos.map((grafico) => (
        <GraficoFundamento key={grafico.fundamento} grafico={grafico} />
      ))}
    </div>
  )
}

/** Um gráfico de pizza por fundamento; cada fatia é uma classificação (absoluto + percentual). */
function GraficoFundamento({ grafico }) {
  const { fundamento, total, fatias } = grafico
  const visiveis = fatias.filter((fatia) => fatia.quantidade > 0)
  const rotulo = `Gráfico de ${FUNDAMENTO[fundamento] ?? fundamento}: ${fatias
    .map((f) => `${CLASSIFICACAO[f.classificacao] ?? f.classificacao} ${f.quantidade}`)
    .join(', ')}`

  return (
    <article className="pj-grafico cartao">
      <h3>{FUNDAMENTO[fundamento] ?? fundamento}</h3>
      <p className="pj-grafico-total">{total} {total === 1 ? 'ação' : 'ações'}</p>
      <div className="pj-grafico-pizza" role="img" aria-label={rotulo}>
        {visiveis.length === 0 ? (
          <div className="pj-grafico-vazio">Sem registros</div>
        ) : (
          <ResponsiveContainer width="100%" height={200}>
            <PieChart>
              <Pie data={visiveis} dataKey="quantidade" nameKey="classificacao"
                innerRadius={45} outerRadius={85} paddingAngle={1} isAnimationActive={false}>
                {visiveis.map((fatia) => (
                  <Cell
                    key={fatia.classificacao}
                    fill={CORES[fatias.findIndex((f) => f.classificacao === fatia.classificacao) % CORES.length]}
                  />
                ))}
              </Pie>
              <Tooltip formatter={(valor, nome) => [
                `${valor} (${percentual(valor, total)}%)`, CLASSIFICACAO[nome] ?? nome]} />
            </PieChart>
          </ResponsiveContainer>
        )}
      </div>
      <ul className="pj-legenda">
        {fatias.map((fatia, indice) => (
          <li key={fatia.classificacao}>
            <span className="pj-legenda-cor" style={{ background: CORES[indice % CORES.length] }} aria-hidden="true" />
            <span className="pj-legenda-nome">{CLASSIFICACAO[fatia.classificacao] ?? fatia.classificacao}</span>
            <span className="pj-legenda-valor">{fatia.quantidade} · {percentual(fatia.quantidade, total)}%</span>
          </li>
        ))}
      </ul>
    </article>
  )
}
