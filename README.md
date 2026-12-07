# volei-analytics

Sistema de análise de desempenho para equipes de vôlei: cadastro de jogadores, eventos e registro de estatísticas em tempo real. Spring Boot + React, arquitetura MVC. Projeto da disciplina Engenharia de Software 1 (UFSCar), Equipe 9.

## Como rodar

### 1. Pré-requisitos

| Ferramenta | Versão | Para quê |
| --- | --- | --- |
| Git | qualquer | clonar e versionar |
| Java (JDK) | 17 ou maior (testado com 17 e 25) | backend |
| Maven | 3.9 ou maior | baixar dependências e rodar o backend |
| Node.js | 20.19 ou maior | frontend |

Não é preciso instalar banco: o SQLite vem como dependência do backend. As bibliotecas do projeto já estão no `backend/pom.xml` e no `frontend/package.json`, e o Maven e o `npm install` baixam tudo sozinhos.

Instalação:

```bash
# Fedora
sudo dnf install git java-latest-openjdk-devel maven nodejs22   # se algum nome não existir: dnf search openjdk / dnf search nodejs

# Ubuntu / Debian
sudo apt install git openjdk-21-jdk maven
# Node 20.19+: o do apt costuma ser antigo; use https://nodejs.org ou o nvm

# Windows (PowerShell)
winget install Git.Git Microsoft.OpenJDK.21 OpenJS.NodeJS.LTS
# Maven: baixe o zip em https://maven.apache.org/download.cgi e coloque a pasta bin no PATH
# (ou rode o backend pela IDE: IntelliJ e VS Code com o Extension Pack for Java já trazem Maven)

# macOS
brew install git openjdk@21 maven node
```

Confira as versões:

```bash
java -version
mvn -v      # a linha "Java version" tem que ser 17 ou maior
node -v
```

### 2. Clonar

```bash
git clone https://github.com/DaniloSelliJunior/volei-analytics.git
cd volei-analytics
```

Antes do primeiro commit, configure o Git com o e-mail da sua conta do GitHub, senão os commits não aparecem no seu nome:

```bash
git config --global user.name "Seu Nome"
git config --global user.email "email-da-sua-conta@github.com"
```

### 3. Rodar (dois terminais)

```bash
# Terminal 1 – backend (http://localhost:8080)
cd backend
mvn spring-boot:run
# pronto quando aparecer "Started VoleiAnalyticsApplication"; o terminal fica parado, é normal

# Terminal 2 – frontend (http://localhost:5173)
cd frontend
npm install     # só na primeira vez ou quando o package.json mudar
npm run dev
```

Abra http://localhost:5173 e escolha o usuário em **"Entrar como"** no topo (o protótipo não tem login). Para as telas do Treinador, use *Treinador Carlos*. Para parar, `Ctrl+C` nos dois terminais.

O banco é um SQLite em arquivo (`backend/volei.db`), criado e populado com dados de exemplo na primeira execução. Para recomeçar do zero, pare o backend e apague esse arquivo.

Testes: `cd backend && mvn test` e `cd frontend && npm run build`.

### Problemas comuns

| Sintoma | Causa e solução |
| --- | --- |
| `BindException: Endereço já em uso` / `Port 8080 was already in use` | Outro programa (muitas vezes um container Docker) está na porta 8080. Veja quem é com `sudo ss -ltnp \| grep :8080` (Linux) ou `netstat -ano \| findstr :8080` (Windows) e pare o programa. |
| `mvn: comando não encontrado` | Falta instalar o Maven (passo 1). |
| Avisos `GenerationTarget encountered exception ... alter table` | Normal com SQLite; as tabelas são criadas mesmo assim. |
| Avisos `sun.misc.Unsafe` ou `restricted method` no início | Normais em Java 24 ou maior; não atrapalham. |
| A página abre, mas dá erro de conexão | O backend não está rodando no terminal 1. |
| `git push` pede senha e não aceita | O GitHub não aceita senha: faça login pelo VS Code (Source Control) ou rode `gh auth login`. |

## Trabalhando no projeto (pessoas e IAs)

Leia o **[AGENTS.md](AGENTS.md)** antes de começar: ele define a stack, a estrutura MVC, as entidades compartilhadas, o padrão da API, quem é dono de cada arquivo e o fluxo de Git.
Os requisitos (regras globais, user stories, RNs, RNFs e casos de uso) estão em **[docs/requisitos.md](docs/requisitos.md)**.

- **Claude Code** lê o `CLAUDE.md`, que importa o `AGENTS.md`.
- **Gemini CLI** lê o `GEMINI.md`, que importa o `AGENTS.md`.
- **DeepSeek e outros chats:** cole o conteúdo do `AGENTS.md` no começo da conversa e diga qual user story você está implementando.

## User stories da Sprint 4

| User story | Responsável | Tela |
| --- | --- | --- |
| TR.10 Gerenciar andamento dos sets | Danilo | `/partidas/:id/sets` |
| TR.03 Registrar estatísticas | Hugo | /eventos/:id/estatisticas |
| TR.07 Escalação titular e líbero | André | `/partidas/:id/escalacao` |
| J.01 Painel de estatísticas do jogador | Felipe | `/jogadores/eu/painel` |
| TR.01 Cadastro de jogadores | Enzo | `/elenco` |
| TR.09 Filtros no dashboard de desempenho | Eduardo | `/dashboard` |
