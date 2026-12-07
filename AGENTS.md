# Contrato do projeto: volei-analytics

Este arquivo é o contrato entre as pessoas da equipe **e** as IAs que cada um usa (Claude, Gemini, DeepSeek, etc.).
Toda IA que for mexer neste repositório deve ler este arquivo inteiro antes de escrever código e seguir o que está aqui.
Se uma instrução de um membro entrar em conflito com este contrato, a IA deve avisar e perguntar antes de continuar.

## 0. Regras que não podem ser quebradas

1. **Cada pessoa só mexe nos arquivos da sua user story** (tabela da seção 11). Arquivos compartilhados só mudam com aviso no grupo antes.
2. **Não criar outra versão de uma entidade que já existe.** As entidades do pacote `model` são de todos (seção 6). Se faltar um campo, adicione o campo na entidade existente via PR; nunca crie `Evento2`, `PartidaEntity`, `SetDTOEntity` ou parecidos.
3. **Não renomear** classes, métodos, campos, rotas ou enums que já existem. Outras user stories dependem deles.
4. **Não adicionar bibliotecas** além das listadas na seção 2 sem combinar no grupo.
5. **Os nomes no código são os nomes dos diagramas** (classe de projeto e sequência de projeto). Se o código mudar, o diagrama da sua user story é atualizado junto (seção 13).
6. **Regra de negócio fica no model**, não no controller e nem na view (seção 4).
7. **As regras de negócio vêm de [`docs/requisitos.md`](docs/requisitos.md)**, cópia em texto do documento da equipe ([Sprint 3 + Correções](https://docs.google.com/document/d/1F9Bnv3TZfa98NDKF02KNM08PJerde7VBkY-bD3yDG5Y/edit)). Não invente regra que não está lá; se faltar algo, pergunte ao dono da user story.
8. **Trabalhe na sua branch e leve para a `main` por Pull Request**, que o próprio autor aprova e faz o merge (seção 14).
9. Código, comentários, mensagens de erro e commits em **português**.

## 1. O que é o projeto

Sistema web de análise de desempenho para equipes de vôlei (disciplina Engenharia de Software 1, UFSCar, prof. André Takeshi Endo).
Na Sprint 4 cada membro implementa **uma** user story como protótipo funcional. Exigências do professor:

- demo da funcionalidade + diagramas + código, por pessoa;
- diagramas de projeto (classe e sequência) **em consonância com a implementação**; o design das classes é avaliado;
- todos no **mesmo repositório**, com a **mesma stack**, seguindo **MVC**;
- persistência em banco de dados.

## 2. Stack e versões (fixas)

| Camada | Tecnologia |
| --- | --- |
| Backend | Java 17 ou superior, Spring Boot 3.3.5 (Maven), Spring Web, Spring Data JPA, Bean Validation |
| Banco | SQLite em arquivo (`backend/volei.db`), via `sqlite-jdbc` + `hibernate-community-dialects`; tabelas criadas automaticamente pelo JPA |
| Frontend | React 19 + Vite, `react-router-dom`, **JavaScript** (sem TypeScript) |
| Node | 20.19 ou superior |

**Gráficos:** `recharts` (é a biblioteca combinada do grupo; quem fizer o primeiro gráfico adiciona ao `package.json`).

**Não usar:** Lombok, Spring Security, MapStruct, camada `service`, TypeScript, axios, Redux/Zustand, Tailwind/MUI/Bootstrap ou outra biblioteca de UI, outra biblioteca de gráficos além do `recharts`.

## 3. Como rodar

```bash
# Backend (porta 8080)
cd backend
mvn spring-boot:run          # ou rodar VoleiAnalyticsApplication pela IDE

# Frontend (porta 5173), em outro terminal
cd frontend
npm install
npm run dev
```

Abrir http://localhost:5173. Escolher o usuário em **"Entrar como"** no topo (seção 7).
Para ver o banco: abrir `backend/volei.db` no [DB Browser for SQLite](https://sqlitebrowser.org/) (ou na aba Database do IntelliJ) com o backend parado.
Para recriar os dados de exemplo: parar o backend, apagar o arquivo `backend/volei.db` e subir de novo.

Testes do backend: `cd backend && mvn test`.

Com SQLite, o Hibernate pode mostrar avisos `GenerationTarget encountered exception` sobre `alter table ... add constraint` ao subir: o SQLite não aceita esse comando e as tabelas são criadas mesmo assim. Não é erro e não precisa ser "corrigido".

## 4. Arquitetura MVC

| Papel | Onde | Responsabilidade |
| --- | --- | --- |
| **Model** | `backend/.../model` | Entidades JPA **com as regras de negócio em métodos** (ex.: `EventoEsportivo.criarProximoSet()`, `SetPartida.encerrar(...)`). Violação de regra = `throw new RegraNegocioException("mensagem")`. |
| **DAO** | `backend/.../dao` | Interfaces Spring Data chamadas `XxxDAO`. Métodos com o nome usado nos diagramas entram como `default` (ex.: `buscarPorId`, `inserir`, `atualizar`). |
| **Controller** | `backend/.../controller` | `@RestController`. Orquestra: verifica permissão, busca pelo DAO, chama métodos do model, salva pelo DAO e devolve um DTO. Não contém regra de negócio. |
| **View** | `frontend/src/views` | Componentes React. Só exibem dados e chamam o backend por `src/services/api.js`. |

Não existe camada `service`: o controller fala direto com o model e com o DAO, como nos diagramas de sequência.
Métodos de controller que alteram dados usam `@Transactional`.

## 5. Estrutura de pastas

```
volei-analytics/
├── AGENTS.md                ← este contrato
├── CLAUDE.md, GEMINI.md     ← apontam para este arquivo
├── docs/requisitos.md       ← RNGs, user stories, RNs, RNFs e casos de uso (leia antes de codar)
├── docs/identidade-visual.md ← cores, fontes, classes e componentes das telas
├── docs/diagramas/<us>/     ← .drawio e .png de cada user story
├── backend/
│   ├── pom.xml
│   └── src/main/java/br/ufscar/voleianalytics/
│       ├── model/           ← entidades, enums e exceções de domínio
│       ├── dao/             ← interfaces XxxDAO
│       ├── controller/      ← XxxController, TratadorDeErros, ControleDePermissao
│       │   └── dto/         ← records de entrada e saída da API
│       └── config/          ← DadosIniciais (seed) e WebConfig (CORS)
└── frontend/
    └── src/
        ├── App.jsx          ← rotas (cada US acrescenta a sua)
        ├── services/        ← api.js, usuarioLogado.js, formatos.js
        ├── components/      ← componentes compartilhados (Mensagem, SeletorUsuario, AbasPartida)
        └── views/
            ├── InicioView.jsx
            └── <us>/        ← ex.: tr10/PartidaView.jsx + PartidaView.css
```

Pastas de view por user story em minúsculas e sem ponto: `tr01`, `tr03`, `tr07`, `tr09`, `tr10`, `j01`.

## 6. Modelo compartilhado

Estas classes já existem e são de todos. **Pode adicionar** campo ou método novo via PR (avisando no grupo). **Não pode** renomear, remover ou mudar o tipo do que existe.

| Classe | Campos principais | Métodos de domínio já prontos |
| --- | --- | --- |
| `Instituicao` | nome, email, telefone, endereco, eventosPublicos | — |
| `Usuario` | nome, email, senha, perfil (`Perfil`), instituicao | — |
| `EventoEsportivo` | tipo (`TipoEvento`), dataHora, local, adversario, status (`StatusEvento`), formato (`FormatoDisputa`), instituicao, criadoPor, sets | `estaAberto()`, `ehPartida()`, `obterSetEmAndamento()`, `contarSetsVencidos(lado)`, `formatoConcluido()`, `criarProximoSet()`, `encerrarSetEmAndamento(pe, pa)`, `encerrar()`, `cancelar()` |
| `Jogador` | nome, apelido, posicao (`Posicao`), numeroCamisa, tamanhoCamisa, dataNascimento, ativo, instituicao, usuario; TR.01: descricao, posicoesSecundarias (`List<Posicao>`, a principal continua em `posicao`) | TR.01: `validarDadosObrigatorios(...)` (static), `validarExclusao(possuiEstatisticas, estaEscalado)`, `desativar()`, `pertenceA(instituicao)` |
| `SetPartida` | numero, status (`StatusSet`), pontosEquipe, pontosAdversario, evento | `encerrar(pe, pa)`, `getVencedor()` |
| `Estatistica` | jogador, evento, set, fundamento (`Fundamento`), classificacao, quantidade | (lógica é da TR.03) |
| `LogSistema` | tipo (`TipoLog`: SISTEMA, SEGURANCA), usuario, acao, descricao, dataHora | gravar só com `LogSistemaDAO.registrar(tipo, usuario, acao, descricao)` |

Enums: `Perfil` (ADMINISTRADOR, TREINADOR, JOGADOR, AUXILIAR_TECNICO) · `TipoEvento` (TREINO, PARTIDA) · `StatusEvento` (ABERTO, ENCERRADO, CANCELADO) · `FormatoDisputa` (SET_UNICO, MELHOR_DE_3, MELHOR_DE_5, com `getSetsParaVencer()`) · `StatusSet` (EM_ANDAMENTO, ENCERRADO) · `LadoVencedor` (EQUIPE, ADVERSARIO) · `Posicao` (LEVANTADOR, OPOSTO, PONTEIRO, CENTRAL, LIBERO, com `fundamentosPermitidos()`) · `Fundamento` (DEFESA, PASSE, SAQUE, ATAQUE, BLOQUEIO, LEVANTAMENTO, com `getClassificacoes()` e `aceita(classificacao)`).

`Posicao.fundamentosPermitidos()` e `Fundamento.getClassificacoes()` já implementam a RN-1 e a RN-2 globais (fundamentos por posição). Use-os; não repita essas listas em outro lugar.

Log: o log do sistema (ex.: TR.03 RN-4) e o log de segurança (ex.: J.01 RN-3) são a mesma tabela `LogSistema`, separados pelo `TipoLog`. Não criar outra entidade de log.

Exceções de domínio (em `model`): `RegraNegocioException` → HTTP 422, `RecursoNaoEncontradoException` → HTTP 404, `PermissaoNegadaException` → HTTP 403.

Entidades novas **de uma user story só** (ex.: `Escalacao` da TR.07) são criadas pelo dono, no pacote `model`, com o nome do diagrama dele.

## 7. Usuário logado (protótipo sem login)

Login (U.01) não faz parte desta sprint. Para simular:

- o front tem o seletor **"Entrar como"**; o id escolhido vai em todo request no header **`X-Usuario-Id`** (feito pelo `api.js`);
- no controller, receba `@RequestHeader(ControleDePermissao.HEADER) Long usuarioId` e chame `controleDePermissao.exigirPerfil(usuarioId, Perfil.TREINADOR, ...)` quando a user story exigir um perfil (pré-condição "Estar logado como ...");
- sem header → HTTP 401 com mensagem pedindo para escolher o usuário.

Usuários de exemplo (senha `123456`): `admin@volei.local` (Administrador), `treinador@volei.local` (Treinador Carlos), `auxiliar@volei.local` (Auxiliar Ana), `jogador.a@volei.local` … `jogador.h@volei.local` (PLAYER_A … PLAYER_H, perfil Jogador).

## 8. API REST

- Prefixo `/api`. Recursos no plural e em português: `/api/eventos`, `/api/eventos/{idEvento}/sets`.
- JSON em camelCase, datas em ISO (`2026-12-12T15:00:00`), enums como texto (`"MELHOR_DE_3"`).
- **Nunca devolver entidade JPA**: sempre um `record` em `controller/dto` com um método estático `de(entidade)`.
- Erros sempre no formato `{"erro": "mensagem para o usuário"}`, gerado pelo `TratadorDeErros` a partir das exceções do model. Não criar outro `@RestControllerAdvice`.

| Código | Quando |
| --- | --- |
| 200 / 201 | sucesso (201 ao criar) |
| 400 | corpo inválido (Bean Validation) |
| 401 | sem `X-Usuario-Id` |
| 403 | perfil sem permissão |
| 404 | recurso não existe |
| 422 | regra de negócio violada |

Rotas que já existem:

| Método | Rota | Dono | Descrição |
| --- | --- | --- | --- |
| GET | `/api/usuarios` | base | lista para o "Entrar como" |
| GET | `/api/eventos?instituicaoId=` | base | lista eventos |
| GET | `/api/eventos/{id}` | base | um evento |
| GET | `/api/eventos/{idEvento}/sets` | TR.10 | painel de sets da partida |
| POST | `/api/eventos/{idEvento}/sets` | TR.10 | inicia o próximo set (Treinador) |
| POST | `/api/eventos/{idEvento}/sets/encerrar` | TR.10 | encerra o set em andamento: `{"pontosEquipe": 25, "pontosAdversario": 21}` |
| GET | /api/eventos/{idEvento}/estatisticas | TR.03 | painel de estatísticas do evento (Treinador/Auxiliar) |
| POST | /api/eventos/{idEvento}/estatisticas/acoes | TR.03 | incrementa/decrementa contador de estatística (Treinador/Auxiliar) |
| GET | `/api/eventos/{idEvento}/escalacao` | TR.07 | elenco ativo e escalação da partida (Treinador) |
| PUT | `/api/eventos/{idEvento}/escalacao` | TR.07 | define/atualiza a escalação titular e o líbero (Treinador) |
| GET | `/api/dashboard?dataInicio=&dataFim=&nomeAdversario=&tipoEvento=` | TR.09 | dashboard da equipe com filtros opcionais: totais por fundamento/classificação dos eventos encerrados (Treinador) |
| GET | `/api/jogadores` | TR.01 | elenco da Instituição do Treinador, ativos e desativados (Treinador) |
| POST | `/api/jogadores` | TR.01 | cadastra jogador e a conta de login dele: `{"nome", "apelido", "posicao", "posicoesSecundarias": [], "numeroCamisa", "email", "senha", "tamanhoCamisa", "dataNascimento": "2004-05-10", "descricao"}` (Treinador) |
| PATCH | `/api/jogadores/{idJogador}/desativar` | TR.01 | desativa o atleta e libera o número da camisa (Treinador) |
| DELETE | `/api/jogadores/{idJogador}` | TR.01 | exclui jogador sem estatísticas e sem escalação; com estatísticas responde 422 (RN-3) (Treinador) |
| GET | `/api/jogadores/eu/painel` | J.01 | painel do próprio jogador logado: gráficos individuais (só fundamentos da posição) e médias da equipe, dos eventos encerrados (Jogador) |
| GET | `/api/jogadores/{idJogador}/painel` | J.01 | painel de um jogador; bloqueia o acesso ao painel de outro jogador com 403 e registra no log de segurança (RN-3) (Jogador) |

Ao criar rotas novas, acrescente-as nesta tabela no mesmo PR.

## 9. Frontend

- Cada user story tem sua pasta em `src/views/<us>/` e **uma linha de rota** em `App.jsx`. Não mexer nas rotas dos outros.
- O componente principal tem o nome da classe «view» do seu diagrama (ex.: `PartidaView`), e as funções que respondem ao usuário têm os nomes dos métodos do diagrama (ex.: `clicarIniciarSet`).
- Acesso ao backend **só** por `api.get/post/put/patch/delete` de `src/services/api.js` (já trata header, erro e falta de conexão). Erros chegam como `Error` com a mensagem do backend.
- Mensagens ao usuário com o componente `Mensagem` (`{ tipo: 'erro' | 'sucesso' | 'aviso' | 'info', texto, titulo? }`).
- Telas de uma partida (TR.10, TR.03, TR.07) mostram `<AbasPartida idEvento={id} />` no topo para navegar entre Sets, Estatísticas e Escalação.
- Textos dos enums com `src/services/formatos.js` (acrescente lá o que faltar).
- Estilo: seguir a identidade visual de [`docs/identidade-visual.md`](docs/identidade-visual.md). CSS próprio da view (`MinhaView.css`) usando as variáveis e classes de `index.css` (`--destaque`, `--bola`, `cartao`, `botao-destaque`, etc.); não usar cor fixa quando existir variável. Não alterar `index.css` sem combinar.

## 10. Dados iniciais

`config/DadosIniciais.java` popula o banco vazio (RNG-3, RNF-9). Hoje cria:

- Instituição **Vôlei UFSCar**, os usuários da seção 7 e o elenco PLAYER_A … PLAYER_H (levantador, oposto, 3 ponteiros, 2 centrais, líbero);
- 2 partidas **encerradas** com sets e estatísticas (vs Leões FC e vs Tigres Vôlei) → gráficos, J.01, J.02;
- 1 partida **aberta sem sets** (vs Águias Vôlei, melhor de 3) → demo da TR.10;
- 1 partida **aberta com o 2º set em andamento** (vs Falcões EC, melhor de 5) → demo da TR.03;
- 1 treino aberto.

Cada user story que precisar de mais dados acrescenta um bloco comentado (`// ---------- TR.xx: ... ----------`) no fim do método `run`, sem alterar os blocos existentes. Valores fixos, nada aleatório.

## 11. Divisão do trabalho

| User story | Dono | Backend (arquivos do dono) | Frontend | Depende de |
| --- | --- | --- | --- | --- |
| Base do projeto | Danilo | modelo compartilhado, DAOs, `TratadorDeErros`, `ControleDePermissao`, `EventoController`, `UsuarioController`, `config/` | `App.jsx`, `services/`, `components/`, `InicioView` | — |
| **TR.10** Gerenciar andamento dos sets | Danilo | `SetController`, `PainelSetsDTO`, `SetDTO`, `EncerrarSetRequest` | `views/tr10/` | — |
| **TR.03** Registrar estatísticas | Hugo | `EstatisticaController`, DTOs da TR.03, lógica em `Estatistica` | `views/tr03/` | TR.10 (`obterSetEmAndamento()`) |
| **TR.07** Escalação titular e líbero | André | `Escalacao` (+ o que o diagrama dele tiver), `EscalacaoDAO`, `EscalacaoController` | `views/tr07/` | — |
| **J.01** Painel de estatísticas do jogador | Felipe | `PainelJogadorController` e DTOs da J.01 (somente leitura) | `views/j01/` | `Estatistica` |
| **TR.01** Cadastro de jogadores | Enzo | `JogadorController` e DTOs da TR.01; campos/métodos novos em `Jogador` via PR | `views/tr01/` | — |
| **TR.09** Filtros no dashboard de desempenho | Eduardo | controller, DTOs e classe de filtro da TR.09, com os nomes do diagrama dele; métodos de consulta novos em `EstatisticaDAO`/`EventoDAO` (só acrescentar) | `views/tr09/` | `Estatistica`, `EventoEsportivo` |

Notas de integração:

- **TR.03:** cada `Estatistica` registrada numa Partida recebe `evento.obterSetEmAndamento()` no campo `set` (TR.10 RN-2). Se não houver set em andamento numa Partida, lançar `RegraNegocioException`. Em Treino, `set` fica nulo. Bloquear tudo se `!evento.estaAberto()` (TR.03 RN-3). Fundamentos permitidos: `jogador.getPosicao().fundamentosPermitidos()`.
- **J.01:** considerar só eventos com status `ENCERRADO`; somente leitura; jogador só vê o próprio painel (o jogador logado é `jogador.getUsuario()`).
- **TR.01:** cadastrar um jogador cria também o `Usuario` dele (perfil `JOGADOR`, mesmo e-mail e senha) e liga os dois em `Jogador.usuario`; o e-mail já é único em `Usuario` (TR.01 RN-2). Número da camisa único entre os jogadores **ativos** da mesma Instituição (RN-2). Jogador com `Estatistica` não é excluído, só desativado com `setAtivo(false)` (RN-3); para checar, acrescente `existsByJogadorId` no `EstatisticaDAO`. Os outros donos dependem dos campos atuais de `Jogador`: só acrescente, não renomeie.
- **TR.07:** usa `JogadorDAO.findByInstituicaoIdAndAtivoTrueOrderByNumeroCamisa` para listar o elenco ativo; a escalação é vinculada ao `EventoEsportivo` (TR.07 RN-3).
- **TR.09:** estende o dashboard da TR.05 (UC-10), que ninguém implementa nesta sprint; o Eduardo faz um dashboard simples da equipe (gráficos de pizza por fundamento com `recharts`) só com eventos `ENCERRADO` da instituição do treinador (TR.05 RN-2, RNG-4), e aplica os filtros por período (`dataHora`), adversário (campo `adversario`) e tipo (`TipoEvento`). Validar Data Fim < Data Início e a combinação dos filtros numa classe do `model`, não no controller. Sem resultado: devolver vazio e a tela mostra "Não há dados para os filtros selecionados" (RN-3). Somente leitura. Se precisar de um treino encerrado com estatísticas para a demo, acrescentar um bloco `// ---------- TR.09: ... ----------` no `DadosIniciais`.

## 12. Testes

Regras do model ganham teste JUnit em `backend/src/test/java/.../model` (sem Spring, só instanciando as classes), como `EventoEsportivoTest` e `SetPartidaTest`. Antes do PR: `mvn test` passando e `npm run build` sem erro.

## 13. Diagramas em consonância

- Cada dono guarda os diagramas da sua user story em `docs/diagramas/<us>/` (`.drawio` e `.png`).
- Classe de projeto: as classes «view», «controller», «model» e «DAO» do diagrama existem no código com o mesmo nome, e os métodos do diagrama existem com o mesmo nome.
- Sequência de projeto: a ordem das chamadas no controller segue o diagrama.
- Detalhes do Spring (anotações, DTOs, `JpaRepository`) não precisam aparecer no diagrama.

## 14. Git

- Branch por user story a partir da `main` atualizada: `feat/tr01-jogadores`, `feat/tr10-sets`, `feat/tr03-estatisticas`, `feat/tr07-escalacao`, `feat/j01-painel-jogador`, `feat/tr09-filtros`.
- Commits pequenos, em português, começando pela user story: `TR.10: encerra set e calcula vencedor`.
- Para levar à `main`: `git pull origin main` na sua branch, resolver conflitos, rodar `mvn test` e `npm run build`, abrir o Pull Request e **fazer o merge você mesmo**. Não precisa esperar revisão de ninguém.
- Não commitar `backend/volei.db`, `backend/target/`, `frontend/node_modules/`, `frontend/dist/` (já estão no `.gitignore`).
- Não reformatar nem "organizar" arquivos dos outros.

## 15. Instruções para a IA

Antes de escrever código, a IA deve:

1. Confirmar qual user story está implementando e quem é o dono (seção 11).
2. Ler em `docs/requisitos.md` a user story, as RNs dela, as RNGs, os RNFs e o caso de uso correspondente, e o diagrama dela em `docs/diagramas/<us>/`, se existir.
3. Ler as classes do `model` que vai usar, em vez de supor como elas são.

Durante o trabalho, a IA:

- só cria ou edita arquivos da user story dela; para mudar algo compartilhado, **para e pede autorização** ao usuário, explicando o motivo;
- reutiliza `api.js`, `Mensagem`, `formatos.js`, `ControleDePermissao`, `TratadorDeErros` e as exceções do model;
- não muda versões no `pom.xml` ou no `package.json` e não adiciona dependência;
- ao terminar, lista os arquivos que criou/alterou, as rotas novas e o que precisa ser atualizado no diagrama.
