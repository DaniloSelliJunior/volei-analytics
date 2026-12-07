# Identidade visual do Vôlei Analytics

Referência para todas as telas. As cores, fontes e componentes abaixo já estão em `frontend/src/index.css` e em `frontend/src/components/`; cada view só precisa usá-los.
A proposta veio de um protótipo no Lovable e foi adaptada ao nosso projeto (sem Tailwind, sem TypeScript).

Guia de estilo de referência (imagens):

| | |
| --- | --- |
| ![Cores](identidade-visual/guia-1-cores.png) | ![Fontes](identidade-visual/guia-2-fontes.png) |
| ![Botões e campos](identidade-visual/guia-3-botoes-campos.png) | ![Mensagens, contadores e gráficos](identidade-visual/guia-4-mensagens-contadores-graficos.png) |

As telas que aparecem no guia e ainda não existem (Painel do jogador, Jogadores, Guia de estilo) são só referência; ninguém precisa criá-las por causa disso.

## Ideia

Placar de ginásio: azul noite com textura de rede no topo e nos painéis de placar, amarelo da bola nos destaques e nas ações de jogo, números grandes em fonte condensada para ler de longe à beira da quadra.

## Cores (variáveis do `index.css`)

| Variável | Cor | Uso |
| --- | --- | --- |
| `--destaque` | #1447E6 azul quadra | botão principal, links, foco |
| `--marinho` | #0A1A3F azul noite | topo, placar, texto |
| `--marinho-2` | #13295C azul ginásio | painéis dentro do placar |
| `--bola` | #FFC629 amarelo bola | destaques, "em andamento", ação de jogo |
| `--fundo` | #F3F5FA | fundo das telas |
| `--superficie` | #FFFFFF | cartões, campos, tabelas |
| `--destaque-fundo` | #E1E8F8 azul claro | botão secundário, realces |
| `--muted` | #EAEEF6 neutro | áreas de apoio |
| `--borda` | #D3DAEA | linhas e contornos |
| `--texto-suave` | #4E5B78 | legendas e rótulos |
| `--sucesso` / `--sucesso-fundo` | #0F7A55 / #DBF2E7 | aberto, ativo, confirmações |
| `--erro` / `--erro-fundo` | #D12C20 / #FCE6E3 | erros, excluir, cancelado |
| `--aviso` / `--aviso-fundo` | #8A5A00 / #FFF1C2 | avisos |
| `--info-fundo` | #E0E9FF | fundo de informação |
| `--quadra-piso`, `--quadra-zona` | #F0803A, #1E4FA8 | desenho da quadra (TR.07) |
| `--grafico-1` … `--grafico-5` | #1447E6, #FFC629, #F0803A, #0E9F8A, #8493B8 | séries dos gráficos, nessa ordem; erros em `--erro` |

Não use cor fixa no CSS da view quando existir variável.

## Fontes

- **Barlow Condensed 700, caixa alta**: títulos (`h1`, `h2`, `h3` já vêm assim) e números (classe `digitos`).
- **Barlow**: textos e campos.
- Tamanhos do guia: placar 96 px (160 px no placar de sets), indicador 48 px, contador 30 px, título de página 48 px (36 px no celular), título de seção 30 px, subtítulo 24 px, título de cartão 18 px (Barlow 600), texto 16 px, apoio 14 px, rótulo 12 px.

## Classes prontas (`index.css`)

| Classe | O que faz |
| --- | --- |
| `cartao` | fundo branco, borda fina, cantos de 12 px |
| `painel-escuro` | azul noite com textura de rede (placar, indicador) |
| `eyebrow` | rótulo pequeno em caixa alta, azul (ex.: "MELHOR DE 5") |
| `digitos` | números em fonte condensada |
| `suave` | texto de apoio |
| `titulo-secao` | título de seção com linha amarela embaixo |
| `cabecalho-pagina`, `voltar` | cabeçalho da tela e link "‹ Eventos" |
| botão sem classe | principal (azul), 44 px de altura mínima |
| `botao-secundario` | azul claro (ex.: "Limpar filtros") |
| `botao-destaque` | amarelo, para ação de jogo (ex.: "Iniciar set") |
| `botao-perigo` | vermelho (excluir, cancelar) |
| `botao-grande` | 56 px, para ações de jogo |
| `pequeno` | botão menor |
| `botao-link` | link com cara de botão (+ `botao-principal` ou `botao-destaque`) |
| `etiqueta` + `etiqueta-aberto`/`encerrado`/`cancelado`/`andamento`/`ativo`/`inativo` | selos de status |
| `tabela` | tabela com cabeçalho em caixa alta |
| `campo-erro`, `campo-erro-texto` | campo com erro e a mensagem embaixo |

## Componentes compartilhados

- `Mensagem`: `{ tipo: 'erro' | 'sucesso' | 'aviso' | 'info', texto, titulo? }`. Mostra ícone; o título é opcional. Quem já usa `{ tipo, texto }` não precisa mudar nada.
- `AbasPartida`: `<AbasPartida idEvento={id} />` mostra as abas Sets · Estatísticas · Escalação de uma partida. Use no topo das telas da TR.10, TR.03 e TR.07 para navegar entre elas.
- `formatos.js`: além dos textos dos enums, `PERFIL`, `SETS_MAXIMOS`, `SETS_PARA_VENCER`, `data(iso)` e `diaEMes(iso)`.

## Para cada dono adaptar a sua tela

Nada quebra: as variáveis antigas continuam existindo e as telas já pegam as cores e fontes novas. Para ficar igual ao guia, cada um ajusta **só o CSS e o JSX da própria pasta**:

- **TR.03 (Hugo):** `AbasPartida` no topo; contadores como no guia (menos à esquerda, número no meio, mais à direita; mais azul para acerto, vermelho para erro, azul noite para classificações neutras).
- **TR.07 (André):** `AbasPartida` no topo; quadra com `--quadra-piso` e `--quadra-zona`; seção "Titulares" com `titulo-secao`.
- **TR.09 (Eduardo):** pizzas em rosca com o total no centro e legenda com quantidade e percentual, cores `--grafico-1…5`; filtros em `cartao`; "Limpar filtros" com `botao-secundario`; data fim antes da data início com `Mensagem` tipo `aviso`.
- **J.01 (Felipe) e TR.01 (Enzo):** já começar usando as classes acima; selos `etiqueta-ativo`/`etiqueta-inativo` para jogador.

No Recharts, use os hex da tabela (o `fill` dos gráficos nem sempre aceita `var(--...)`).
