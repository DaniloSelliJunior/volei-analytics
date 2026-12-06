# volei-analytics

Sistema de análise de desempenho para equipes de vôlei: cadastro de jogadores, eventos e registro de estatísticas em tempo real. Spring Boot + React, arquitetura MVC. Projeto da disciplina Engenharia de Software 1 (UFSCar), Equipe 9.

## Como rodar

Pré-requisitos: Java 17+, Maven 3.9+ (ou uma IDE como IntelliJ), Node 20.19+.

```bash
# Backend (http://localhost:8080)
cd backend
mvn spring-boot:run

# Frontend (http://localhost:5173), em outro terminal
cd frontend
npm install
npm run dev
```

No topo da página, escolha o usuário em **"Entrar como"** (o protótipo não tem login). Para as telas do Treinador, use *Treinador Carlos*.

O banco é um SQLite em arquivo (`backend/volei.db`), criado e populado com dados de exemplo na primeira execução. Para recomeçar do zero, pare o backend e apague esse arquivo.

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
| J.01 Painel de estatísticas do jogador | Felipe | a definir |
| TR.01 Cadastro de jogadores | Enzo | a definir |
| TR.09 Filtros no dashboard de desempenho | Eduardo | `/dashboard` |
