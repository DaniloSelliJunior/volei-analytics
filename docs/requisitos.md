# Requisitos do volei-analytics

Cópia em texto do documento da equipe ([Sprint 3 + Correções](https://docs.google.com/document/d/1F9Bnv3TZfa98NDKF02KNM08PJerde7VBkY-bD3yDG5Y/edit)), para que qualquer IA leia as regras sem precisar abrir o Google Docs.
Inclui contexto, regras globais (RNG), todas as user stories com pré-condições e RNs, requisitos não-funcionais (RNF) e especificações de casos de uso (UC).
Não inclui priorização nem os diagramas (os da Sprint 4 ficam em `docs/diagramas/<us>/`).

Se este arquivo e o Google Docs divergirem, vale o Google Docs: avise o dono da user story e atualize este arquivo no mesmo PR.

## Contexto
“A iniciativa tem como objetivo desenvolver um sistema para aprimorar o trabalho de treinadores de vôlei. Através de uma plataforma web, os treinadores terão à disposição um conjunto de ferramentas para monitorar o desempenho e as estatísticas de cada jogador de suas equipes. O sistema proporcionará uma visão completa das métricas essenciais para o treinamento e desenvolvimento dos atletas, permitindo identificar padrões de desempenho, áreas de melhoria e potencializar as habilidades individuais e coletivas.
O acesso a essas tecnologias no campo esportivo muitas vezes é restrito a times de alto investimento. Ao oferecer esta solução com um modelo de acesso gratuito, o objetivo é democratizar a análise de dados no vôlei, garantindo que diferentes equipes — desde estudantes e amadores até profissionais — possam igualmente se beneficiar de uma abordagem baseada em dados para a otimização de treinos e maximização do potencial dos atletas.” 
## Sistema e Regras de Negócio Globais
O Sistema tem como objetivo automatizar e centralizar o fluxo de coleta, armazenamento e visualização de estatísticas do voleibol. O núcleo do sistema é orientado aos "Eventos Esportivos" (Treinos e Jogos/Partidas), que atuam como a fonte geradora primária de dados. A partir da consolidação desses eventos, o sistema alimenta um Módulo de Estatísticas que gera visualizações gráficas de desempenho para acompanhamento tático.
|  |  |
| :- | :- |
| **Regras de Negócio Globais** |  |
| **ID** | **Descrição** |
| **RNG-1** | O sistema deve possuir diferentes tipos de perfis de usuário, definindo uma arquitetura hierárquica com telas específicas para cada perfil e controle de acesso restrito. Os perfis são:    - **Visitante (V):** não precisa de login, consegue visualizar páginas públicas da plataforma e resultados gerais/não sensíveis de equipes que optarem por deixar seus dados abertos.    - **Administrador (AD):** precisa de login (nome de usuário e senha), atua no Cadastro do Sistema, gerencia o "Controle de Permissão" concedendo ou restringindo privilégios operacionais, e gerencia o cadastro de Instituições.    - **Treinador (TR):** precisa de login (nome de usuário e senha), consegue cadastrar jogadores na Instituição, criar Eventos Esportivos (Treinos e Partidas), inserir dados estatísticos no módulo CRUD durante os eventos e ter acesso total às visualizações gráficas de desempenho da sua equipe.    - **Jogador (J):** precisa de login (nome de usuário e senha), é vinculado a uma Instituição pelo treinador. Possui privilégios de leitura (Visualização Gráfica) para acompanhar suas próprias estatísticas individuais e as médias consolidadas da equipe, sem permissão para alterar os dados dos eventos esportivos.    - **Auxiliar Técnico (AT):** precisa de login (nome de usuário e senha), é vinculado a uma Instituição pelo Administrador ou Treinador. Possui permissão estrita para utilizar o módulo CRUD de estatísticas em eventos já abertos pelo treinador, mas não possui privilégios para criar eventos, encerrar partidas ou gerenciar o elenco de jogadores. |
| **RNG-2** | O sistema deve tratar todos os erros possíveis (cadastro duplicado de jogadores, problemas técnicos de conexão, tentativa de acesso a dashboards sem permissão de leitura, evitar a remoção de eventos esportivos que já possuem estatísticas vinculadas, etc.) exibindo uma página de erro amigável ao usuário e registrando o erro no log de segurança |
| **RNG-3** | O sistema deve iniciar com dados de exemplo no Banco de Dados (BD) (como uma equipe fictícia, jogadores modelo e um histórico de jogos simulados) para cada estória implementada, permitindo a demonstração imediata do Módulo de Estatísticas e Visualização Gráfica. |
| **RNG-4** | Para um Evento Esportivo (Jogo, Partida ou Treino) já encerrado e consolidado pelo Treinador, o sistema deve bloquear novas inserções. A partir do encerramento, deve-se permitir apenas o acesso de leitura às informações estatísticas daquele evento, sem opções para inserir, atualizar ou excluir dados primários para preservar a integridade histórica. |

## Visitante (V)
### V.01 - COMO Visitante, EU QUERO visualizar o calendário e os resultados das partidas, PARA acompanhar o desempenho público das equipes de vôlei.
|  |  |
| :- | :- |
| **Pré-Condições** |  |
| **PC-1** | A equipe ou instituição acessada deve ter configurado a visibilidade de seus eventos esportivos como "pública" no sistema. |
| **Regras de Negócio** |  |
| **RN-1** | A visualização pública da equipe deve conter as seguintes informações:    - Nome da Instituição/Equipe    - Calendário de jogos futuros (Data, Horário e Local)    - Resultados de partidas finalizadas (Nome do adversário e Placar final) |
| **RN-2** | O sistema deve bloquear a exibição do detalhamento do "Módulo de Estatísticas" (TR.05 e J.01) nesta visão, garantindo o sigilo tático da equipe. |
| **RN-3** | A lista de partidas deve ser ordenada pela data do evento de maneira decrescente (do evento mais recente para o mais antigo). |
| **RN-4** | Todo usuário que acessar a plataforma sem estar autenticado (sem realizar login) será automaticamente classificado pelo Controle de Permissão como um visitante. |

## Usuários com Login (U)
### U.01 - COMO Administrador ou Treinador ou Jogador ou Auxiliar Técnico, EU QUERO realizar o login, PARA ter acesso às funcionalidades únicas do meu perfil no sistema.
|  |  |
| :- | :- |
| **Pré-Condições** |  |
| **PC-1** | Acessar a página de login do sistema sem estar autenticado. |
| **Regras de Negócio** |  |
| **RN-1** | O login acontece por meio do nome do usuário e senha. |
| **RN-2** | Em caso de falha na autenticação (senha incorreta) ou problemas técnicos de conexão, o sistema deve exibir uma página de erro e registrar a tentativa falha no log de segurança, conforme a regra global. |
| **RN-3** | O login com sucesso deve redirecionar o usuário para a interface correspondente ao seu perfil, respeitando a arquitetura hierárquica do Controle de Permissão |
| **RN-4** | Para facilitar testes da estória, o banco de dados deve iniciar com usuários de exemplo configurados para cada um dos perfis. |

### U.02 - COMO Usuário logado (qualquer perfil), EU QUERO editar minhas credenciais e dados básicos, PARA manter minha conta atualizada.
|  |  |
| :- | :- |
| **Pré-Condições** |  |
| **PC-1** | Estar autenticado no sistema. |
| **Regras de Negócio** |  |
| **RN-1** | Apenas nome completo e senha podem ser alterados; o e-mail de acesso é imutável. |

## Administrador (AD)
### AD.01 - COMO Administrador, EU QUERO gerenciar o cadastro de usuários e suas permissões individuais, PARA conceder ou restringir o acesso de cada pessoa às funcionalidades do sistema.
|  |  |
| :- | :- |
| **Pré-Condições** |  |
| **PC-1** | Estar logado com perfil de Administrador. |
| **Regras de Negócio** |  |
| **RN-1** | O Administrador gerencia todos os perfis (Visitante, Jogador, Treinador, Administrador), mas o sistema deve impedir a remoção do seu próprio acesso. |

### AD.02 - COMO Administrador, EU QUERO gerenciar o cadastro de Instituições, PARA estruturar as equipes que utilizarão a plataforma.
|  |  |
| :- | :- |
| **Pré-Condições** |  |
| **PC-1** | Estar logado com perfil de Administrador. |
| **Regras de Negócio** |  |
| **RN-1** | O cadastro de uma Instituição deve conter os campos obrigatórios Nome, E-mail, Telefone, Endereço (ou polo de contato mais próximo) e Grau de escolaridade dos integrantes, além dos campos opcionais Sigla, CNPJ e Descrição. |
| **RN-2** | Toda Instituição cadastrada deve estar vinculada a pelo menos um usuário com perfil de Treinador. |
| **RN-3** | O sistema deve validar nomes duplicados. Se a Instituição já existir, uma página de erro amigável deve orientar o Administrador. |

## Treinador (TR)
### TR.01 - COMO Treinador, EU QUERO gerenciar o cadastro dos jogadores na minha Instituição, PARA formar o elenco que participará dos eventos esportivos.
|  |  |
| :- | :- |
| **Pré-Condições** |  |
| **PC-1** | Estar logado como Treinador e vinculado a uma Instituição. |
| **Regras de Negócio** |  |
| **RN-1** | O cadastro exige os campos obrigatórios Nome, Posições, Número da Camisa, E-mail, Senha, Tamanho da Camisa e Data de Nascimento, e possui como opcionais Apelido e Descrição pessoal. |
| **RN-2** | O sistema não deve permitir o cadastro de dois jogadores com o mesmo e-mail na plataforma, nem com o mesmo número de camisa entre jogadores ativos da mesma Instituição, exibindo uma mensagem de erro amigável caso ocorra duplicidade. |
| **RN-3** | É estritamente proibido excluir um jogador que já possua estatísticas vinculadas em jogos passados. O sistema deve bloquear a ação e permitir apenas a desativação do atleta. |

### TR.02 - COMO Treinador, EU QUERO criar Eventos Esportivos (Treinos e Partidas), PARA definir o contexto onde os dados estatísticos serão coletados.
|  |  |
| :- | :- |
| **Pré-Condições** |  |
| **PC-1** | Estar logado como Treinador. |
| **Regras de Negócio** |  |
| **RN-1** | Ao criar o evento, o Treinador deve selecionar obrigatoriamente o Tipo de Evento (Treino ou Partida), além de informar os dados básicos (Data, Hora e Local). |
| **RN-2** | Todo o evento criado recebe automaticamente o status "Aberto" (dentre os estados possíveis: Aberto, Encerrado e Cancelado), o que permite a inserção de dados estatísticos (conforme a TR.03). |
| **RN-3** | Ao criar uma Partida, o Treinador deve obrigatoriamente selecionar o formato de disputa: Set Único (ex: treino coletivo), Melhor de 3 Sets ou Melhor de 5 Sets. |
| **RN-4** | O sistema já deve conter um histórico de eventos simulados populados no banco de dados para demonstrar a listagem. |

### TR.03 - COMO Treinador, EU QUERO registrar e atualizar as estatísticas dos jogadores durante um evento esportivo, PARA acompanhar e armazenar os dados da equipe em tempo real.
|  |  |
| :- | :- |
| **Pré-Condições** |  |
| **PC-1** | Estar logado como Treinador ou Auxiliar Técnico e vinculado a uma Instituição. |
| **PC-2** | O Evento Esportivo selecionado deve ter sido criado pelo Treinador e estar com o status "Aberto". |
| **Regras de Negócio** |  |
| **RN-1** | Para cada jogador listado no evento, o Treinador pode incrementar (+) ou decrementar (-) contadores (mínimo 0) para os seguintes fundamentos e classificações:    Defesa: Defesa (Def) e Erro de Defesa (Err_def);    Passe (Pas): A, B, C e D;    Saque (Saq): Flutuante (Flu), ACE, Viagem (Via), Por Cima (Cima) e Fora;    Ataque (Ataq): Dentro e Fora;    Bloqueio (Bloq): Convertido e Errado;    Levantamento (Lev): Pipe, Ponta, Centro, Oposto e Errou. |
| **RN-2** | Os fundamentos exibidos e permitidos variam conforme a posição do jogador:    Líbero: apenas Defesa (Def e Err_def) e Passe;    Levantador: Levantamento, Passe, Saque, Ataque e Bloqueio (não possui Defesa / Erro de Defesa);    Demais posições (ex.: Ponta, Central, Oposto): Defesa, Passe, Saque, Ataque e Bloqueio (não possuem Levantamento). |
| **RN-3** | O sistema deve bloquear terminantemente qualquer tentativa de inserção, atualização ou exclusão de dados estatísticos se o evento estiver com o status "Encerrado" ou "Cancelado", exibindo uma mensagem informando que o evento está disponível apenas para leitura. |
| **RN-4** | Toda inserção ou alteração de dados estatísticos deve ser registrada no log do sistema vinculada ao usuário responsável (Treinador ou Auxiliar Técnico), garantindo a rastreabilidade das ações. |

### TR.04 - COMO Treinador, EU QUERO encerrar um Evento Esportivo, PARA consolidar o resultado e preservar a integridade histórica dos dados.
|  |  |
| :- | :- |
| **Pré-Condições** |  |
| **PC-1** | Estar logado como Treinador. |
| **PC-2** | O Evento Esportivo deve estar com o status "Aberto". |
| **Regras de Negócio** |  |
| **RN-1** | Para que uma Partida seja finalizada com status "Encerrado", é obrigatório que o formato de disputa definido na TR.02 tenha sido concluído (1 set no Set Único, 2 sets vencidos por uma equipe no Melhor de 3 ou 3 sets vencidos no Melhor de 5). Eventos do tipo Treino podem ser encerrados a qualquer momento, desde que possuam ao menos um registro estatístico. |
| **RN-2** | Caso o Treinador tente finalizar uma Partida sem atingir o critério mínimo de sets (ou um Treino sem registros), o sistema deve exibir um alerta e solicitar confirmação para finalizar o evento com o status "Cancelado". Eventos cancelados não são contabilizados nas estatísticas históricas consolidadas da equipe. |
| **RN-3** | Após a mudança de status para "Encerrado" ou "Cancelado", o sistema permite apenas o acesso de leitura às informações estatísticas daquele evento, bloqueando qualquer edição para todos os perfis. |
| **RN-4** | O sistema deve impedir a exclusão de eventos esportivos já encerrados, garantindo a integridade do histórico da equipe. |

### TR.05 - COMO Treinador, EU QUERO acessar as visualizações gráficas de desempenho da minha equipe, PARA analisar estatísticas e identificar áreas de melhoria.
|  |  |
| :- | :- |
| **Pré-Condições** |  |
| **PC-1** | Estar logado como Treinador. |
| **Regras de Negócio** |  |
| **RN-1** | O sistema deve exibir ao Treinador os gráficos de pizza consolidados da equipe (com valores absolutos e percentuais ao interagir com cada fatia), organizados por fundamento:    Passes: Líbero, Outras Posições e Total Passes Time (Passe A, Passe B, Passe C e Passe D);    Defesas: Total de Defesas (Acerto e Erro);    Saques: Erros e acertos (Dentro e Fora) e Tipos de saques usados (Ace, Viagem, Flutuante e Por cima), segmentados em Levantadores, Outros jogadores e Total da equipe;    Ataques: Erros e acertos (Acerto e Erro);    Bloqueios: Erros e acertos (Acerto e Erro);    Levantamentos: Erros e acertos (Acertou e Errou) e Tipos acertados (Centro, Oposto, Pipe e Ponta). |
| **RN-2** | A tela já deve carregar exibindo os gráficos gerados a partir dos eventos encerrados da equipe (incluindo a equipe fictícia e o histórico de jogos simulados populados no banco de dados de exemplo). |

### TR.06 - COMO Treinador, EU QUERO vincular equipes adversárias aos meus eventos esportivos, PARA refletir partidas internas, partidas contra outras instituições da plataforma ou confrontos externos.
|  |  |
| :- | :- |
| **Pré-Condições** |  |
| **PC-1** | Estar logado como Treinador. |
| **PC-2** | Estar no fluxo de criação de um Evento Esportivo (conectado à estória TR.02) |
| **Regras de Negócio** |  |
| **RN-1** | Ao definir o adversário para um evento, o sistema deve oferecer três modalidades de vínculo: **Equipe Interna**, **Instituição da Plataforma** ou **Adversário Manual**. |
| **RN-2** | **Cenário Equipe Interna:** O sistema deve listar sub-equipes ou divisões da *mesma Instituição* do treinador (ex: Time A vs Time B). Neste caso, as estatísticas geradas no jogo podem ser vinculadas a jogadores de ambos os lados, já que todos pertencem ao mesmo elenco/instituição. |
| **RN-3** | **Cenário Instituição da Plataforma:** O Treinador pode buscar pelo nome de outra Instituição já cadastrada no sistema. O sistema deve permitir criar o vínculo da partida, mas as estatísticas coletadas pelo treinador pertencerão apenas à sua própria equipe (respeitando o sigilo dos dados do adversário). |
| **RN-4** | **Cenário Adversário Manual:** Caso a equipe adversária não utilize o sistema ou seja um jogo casual, o Treinador deve poder digitar o nome do adversário em um campo de texto livre, sem gerar vínculos relacionais no banco de dados. |

### TR.07 - COMO Treinador, EU QUERO definir a escalação titular (6 jogadores) e o líbero antes de iniciar uma Partida, PARA registrar qual formação estava em quadra.
|  |  |
| :- | :- |
| **Pré-Condições** |  |
| **PC-1** | Estar logado como Treinador. |
| **PC-2** | Ter cadastrado pelo menos 6 jogadores ativos na Instituição. |
| **Regras de Negócio** |  |
| **RN-1** | O Treinador deve preencher obrigatoriamente as 6 posições de linha da escalação (Levantador, Oposto, Ponta 1, Ponta 2, Central 1 e Central 2) e, opcionalmente, a posição de Líbero. |
| **RN-2** | Um mesmo jogador não pode ser selecionado para ocupar mais de uma posição na escalação da mesma partida (ex.: atuar simultaneamente como Líbero e Oposto, ou em duas posições de linha), devendo o sistema bloquear a seleção duplicada e exibir um alerta. |
| **RN-3** | O sistema deve permitir salvar a escalação e vinculá-la ao Evento Esportivo correspondente. |

### TR.08 - COMO Treinador, EU QUERO exportar os relatórios de estatísticas de uma partida (em PDF ou CSV), PARA compartilhar com a comissão técnica offline ou realizar impressões.
|  |  |
| :- | :- |
| **Pré-Condições** |  |
| **PC-1** | Estar logado como Treinador. |
| **PC-2** | O Evento Esportivo selecionado deve estar com o status "Encerrado". |
| **Regras de Negócio** |  |
| **RN-1** | O sistema deve oferecer um botão de exportação, disponibilizando o download nos formatos PDF ou CSV. |
| **RN-2** | O arquivo gerado deve conter, obrigatoriamente, o nome da Instituição, data do evento, adversário, placar e a tabela consolidada de cada jogador (respeitando sua posição) com os totais dos fundamentos definidos na TR.03: Defesa (Def, Err_def), Passe (A, B, C, D), Saque (Flu, ACE, Via, Cima, Fora), Ataque (Dentro, Fora), Bloqueio (Convertido, Errado) e Levantamento (Pipe, Ponta, Centro, Oposto, Errou). |

### TR.09 - COMO Treinador, EU QUERO aplicar filtros de busca (por data, por adversário ou tipo de evento) no dashboard de desempenho, PARA realizar análises táticas de cenários específicos.
|  |  |
| :- | :- |
| **Pré-Condições** |  |
| **PC-1** | Estar logado como Treinador. |
| **PC-2** | Possuir pelo menos um Evento Esportivo com dados estatísticos cadastrados. |
| **Regras de Negócio** |  |
| **RN-1** | O painel deve disponibilizar filtros para Período (Data Início/Fim) — aplicado sobre a data do evento registrada na TR.02 —, Nome do Adversário (conforme TR.06) e Tipo de Evento (Treino ou Partida). Caso a Data Fim informada seja anterior à Data Início, o sistema deve exibir um alerta de validação. |
| **RN-2** | Ao aplicar um filtro, todos os gráficos da visualização devem ser recalculados dinamicamente para refletir apenas a parcela de dados que atende à busca. |
| **RN-3** | Se a combinação de filtros não retornar resultados, o sistema deve apresentar uma mensagem clara informando que "Não há dados para os filtros selecionados", mantendo a estrutura da interface intacta. |

### TR.10 - COMO Treinador, EU QUERO gerenciar o andamento dos sets (iniciar e encerrar parciais) dentro de uma Partida, PARA segmentar a coleta de estatísticas.
|  |  |
| :- | :- |
| **Pré-Condições** |  |
| **PC-1** | Estar logado como Treinador. |
| **PC-2** | A partida deve estar com o status "Aberto". |
| **Regras de Negócio** |  |
| **RN-1** | O sistema deve permitir ao Treinador iniciar o 1º set e, ao finalizá-lo, registrar o placar daquela parcial e iniciar o set seguinte. |
| **RN-2** | O módulo CRUD de estatísticas (TR.03) deve vincular automaticamente cada ação registrada (saque, ataque, erro) ao set que estiver com o status "Em andamento" naquele momento. |
| **RN-3** | O sistema deve bloquear a criação de novos sets caso o formato de disputa já tenha sido atingido (ex: não permitir um 4º set em um jogo configurado como "Melhor de 3"). |

### TR.11 - COMO Treinador, EU QUERO visualizar os gráficos de desempenho individual de cada jogador do meu elenco, PARA avaliar a evolução e os pontos de melhoria de cada atleta.
|  |  |
| :- | :- |
| **Pré-Condições** |  |
| **PC-1** | Estar logado como Treinador e vinculado a uma Instituição. |
| **PC-2** | O jogador selecionado deve pertencer à Instituição do Treinador e possuir estatísticas registradas em eventos encerrados. |
| **Regras de Negócio** |  |
| **RN-1** | A tela deve exibir o cabeçalho com o Nome e o Número da Camisa do atleta, seguido pelos gráficos de pizza (com valores absolutos e percentuais) referentes aos fundamentos da sua posição:    Passes: Passe A, Passe B, Passe C e Passe D;    Defesas: Acerto e Erro;    Saques: Erros e acertos (Dentro e Fora) e Tipos de saques usados (Ace, Viagem, Flutuante e Por cima);    Ataques: Erros e acertos (Acerto e Erro);    Bloqueios: Erros e acertos (Acerto e Erro);    Levantamentos (exclusivo para Levantadores): Erros e acertos (Acertou e Errou) e Tipos acertados (Centro, Oposto, Pipe e Ponta). |
| **RN-2** | Os gráficos exibidos devem respeitar os fundamentos permitidos para a posição do jogador (conforme definido na TR.03). |

## Jogador (J)
### J.01 - COMO Jogador, EU QUERO visualizar o painel de estatísticas individuais e médias da equipe, PARA acompanhar meu desenvolvimento técnico.
|  |  |
| :- | :- |
| **Pré-Condições** |  |
| **PC-1** | Estar logado com perfil de Jogador e vinculado a uma Instituição. |
| **Regras de Negócio** |  |
| **RN-1** | O painel deve exibir, a partir dos eventos com status "Encerrado", dois conjuntos de visualizações gráficas (gráficos de pizza com valores absolutos e percentuais):    Estatísticas individuais: os gráficos referentes exclusivamente ao próprio atleta, exibindo apenas os fundamentos permitidos para a sua posição (conforme TR.03 e TR.11: Passes, Defesas, Saques, Ataques, Bloqueios e/ou Levantamentos);    Médias consolidadas da equipe: os gráficos coletivos da sua Instituição (conforme TR.05), sem expor os dados individuais de outros jogadores. |
| **RN-2** | O Jogador possui apenas privilégio de leitura sobre essas visualizações, sem permissão para inserir, editar ou excluir quaisquer dados esportivos. |
| **RN-3** | O sistema deve bloquear tentativas de acesso a dashboards individuais de outros jogadores, redirecionando para uma página de erro amigável e registrando a ocorrência no log de segurança. |

### J.02 - COMO Jogador, EU QUERO visualizar a lista de partidas passadas, PARA acompanhar os resultados da minha Instituição.
|  |  |
| :- | :- |
| **Pré-Condições** |  |
| **PC-1** | Estar logado com perfil de Jogador e vinculado a uma Instituição. |
| **Regras de Negócio** |  |
| **RN-1** | O sistema deve listar apenas as partidas da Instituição do Jogador com status "Encerrado", ordenadas de forma decrescente por data (da mais recente para a mais antiga), com permissão estritamente de leitura. |
| **RN-2** | Para cada partida listada, o sistema deve exibir: Data e Horário, Local, Nome do Adversário, Formato de disputa (conforme TR.02), Placar final e Placar parcial de cada set (conforme TR.10). |
| **RN-3** | A listagem deve contemplar o histórico de jogos simulados populados no banco de dados inicial, além das novas partidas encerradas. |

### J.03 - COMO Jogador, EU QUERO comparar minhas médias de acerto de fundamentos com as médias da minha posição, PARA balizar meu desempenho.
|  |  |
| :- | :- |
| **Pré-Condições** |  |
| **PC-1** | Estar logado com perfil de Jogador e vinculado a uma Instituição. |
| **Regras de Negócio** |  |
| **RN-1** | O sistema deve calcular dinamicamente, com base nos eventos com status "Encerrado", a média de aproveitamento dos fundamentos permitidos para a posição do atleta (conforme TR.03: Defesa, Passe, Saque, Ataque, Bloqueio e/ou Levantamento) considerando todos os jogadores ativos que atuam na mesma posição dentro da mesma Instituição. |
| **RN-2** | O comparativo deve ser exibido de forma agregada, sem expor  individualmente o desempenho dos outros colegas de equipe, mantendo a harmonia do elenco (ex: exibir "Sua Média: 60% | Média dos Centrais: 55%"). |
| **RN-3** | Caso não existam outros jogadores ativos cadastrados na mesma posição na Instituição (ex.: apenas um Líbero no elenco), o sistema deve exibir apenas a média individual do atleta com um aviso de que não há base comparativa disponível. |

## Requisitos Não-Funcionais
|  |  |
| :- | :- |
| **ID** | **Descrição** |
| **RNF-1** | O sistema deve estar disponível na forma de uma aplicação Web. |
| **RNF-2** | O sistema deve estar minimamente disponível em horário comercial, de segunda a sexta, das 8:00 às 17:30. |
| **RNF-3** | O sistema deve usar mecanismos de segurança com HTTPS. |
| **RNF-4** | O sistema deve ser responsivo para diferentes tipos de tela. |
| **RNF-5** | O sistema deve implementar diretrizes de acessibilidade da WCAG. |
| **RNF-6** | O sistema deve ser internacionalizado em pelo menos dois idiomas: português e inglês. |
| **RNF-7** | Qualquer tentativa de injetar dados maliciosos no formulário deve ser interceptada, gerando uma tela de erro amigável e salvando a ocorrência no log de segurança. |
| **RNF-8** | O sistema deve tratar tentativas de acesso direto a esta rota por usuários não autorizados (ex: Treinadores), bloqueando a ação, exibindo erro amigável e registrando no log de segurança. |
| **RNF-9** | O sistema deve iniciar com jogadores modelo pré-cadastrados (ex: PLAYER_A, PLAYER_B…) para garantir que as telas do elenco já possuam massa de dados visualizável na entrega da sprint. |
| **RNF-10** | O sistema deve possuir resiliência de conexão. Se a internet cair em quadra, erros técnicos de conexão devem ser tratados com alertas amigáveis sem perda dos dados locais. |

## Especificações de Casos de Uso
### 1. Especificação UC-01
**Caso de Uso:** UC-01 - Realizar Login
**Ator:** Usuário Logado (Administrador, Treinador, Auxiliar Técnico, Jogador)
**Resumo:** O usuário fornece as suas credenciais para se autenticar e acessar as funcionalidades específicas do seu perfil no sistema.
**Pré-condições:** O usuário deve acessar a página de login sem estar autenticado.
**Pós-condições: **O usuário é autenticado e redirecionado para o painel (dashboard) do seu perfil.
**Fluxo Principal:**
1.  O usuário acessa a página de login.
2.  O sistema exibe os campos de "Nome de usuário" e "Senha".
3.  O usuário preenche os campos "Nome de usuário" e "Senha". 
4.  O usuário clica em "Entrar". 
5.  O sistema valida as credenciais na base de dados.
6.  O sistema identifica o perfil do usuário. 
7.  O sistema redireciona o usuário para a interface correspondente ao seu perfil.
**Fluxos Alternativos:**
**5a. Credenciais inválidas:** O sistema exibe a mensagem "Nome de usuário ou senha incorretos", registra a falha no log de segurança e mantém o usuário na página de login. Retorna ao passo 3 do Fluxo Principal.
**Pontos de Inclusão / Extensão:** Não se aplica.
**Referências Cruzadas:** RNG-1 (Perfis de Acesso), RNG-2 (Tratamento de erros), RNF-3 (HTTPS).
### 2. Especificação UC-02
**Caso de Uso:** UC-02 - Gerenciar Cadastro de Instituições
**Ator:** Administrador
**Resumo:** Permitir ao administrador criar, editar ou listar as instituições (clubes/equipes) que utilizarão a plataforma.
**Pré-condições:** O Administrador deve estar autenticado no sistema.
**Pós-condições:** Uma nova instituição é guardada na base de dados ou os seus dados são atualizados.
**Fluxo Principal:**
1.  O Administrador acessa o menu de "Instituições".
2.  O sistema exibe a lista de instituições cadastradas e o botão "Nova Instituição".
3.  O Administrador clica em "Nova Instituição".
4.  O sistema exibe o formulário de registro.
5.  O Administrador preenche o nome e os dados da instituição.
6.  O Administrador clica em "Salvar".
7.  O sistema valida os dados informados. 
8.  O sistema salva a instituição na base de dados. 
9.  O sistema exibe uma mensagem de sucesso.
10. O sistema atualiza a lista de instituições. 
**Fluxos Alternativos:**
7a. Nome duplicado: O sistema detecta que a instituição já existe, exibe uma mensagem de erro amigável e pede a correção do nome. Retorna ao passo 5 do Fluxo Principal.
**Pontos de Inclusão / Extensão:** Não se aplica.
**Referências Cruzadas:** RNG-2 (Tratamento de erros duplicados).
### 3. Especificação UC-03
**Caso de Uso:** UC-03 - Cadastrar Jogadores na Instituição
**Ator:** Treinador
**Resumo:** O Treinador adiciona novos atletas ao elenco da sua instituição, informando os dados táticos básicos.
**Pré-condições:** O Treinador deve estar autenticado e vinculado a uma Instituição.
**Pós-condições:** O jogador é adicionado ao elenco e fica disponível para ser escalado em eventos desportivos.
**Fluxo Principal:**
1.  O Treinador acessa a área de "Gestão de Elenco".
2.  O sistema exibe os jogadores atuais e a opção "Adicionar Jogador".
3.  O Treinador insere o Nome, Posição (ex: Central, Líbero) e Número da camisa.
4.  O Treinador clica em "Salvar".
5.  O sistema valida se o número da camisa está disponível na equipe.
6.  O sistema registra o jogador.
7.  O sistema exibe mensagem de sucesso.
**Fluxos Alternativos:**
5a. Número duplicado: O sistema avisa que o número da camisa já pertence a outro jogador ativo e impede o registro. Retorna ao passo 3 do Fluxo Principal.
5b. E-mail duplicado: O sistema detecta que o e-mail informado já está cadastrado na plataforma, exibe uma mensagem de erro amigável e impede o registro. Retorna ao passo 3 do Fluxo Principal. 
**Pontos de Inclusão / Extensão:** Não se aplica.
**Referências Cruzadas:** RNG-2.
### 4. Especificação UC-04
**Caso de Uso:** UC-04 - Criar Eventos Esportivos (Treinos e Partidas)
**Ator:** Treinador
**Resumo: **Iniciar o contexto de um jogo ou treino, definindo regras como o formato de sets e abrindo o evento para a recolha de estatísticas.
**Pré-condições:** O Treinador deve estar autenticado no sistema.
**Pós-condições:** O evento desportivo é criado com o status "Aberto".
**Fluxo Principal:**
1.  O Treinador clica em "Novo Evento".
2.  O sistema solicita o Tipo do Evento (Treino ou Partida).
3.  O Treinador seleciona a opção “Partida”.
4.  O sistema solicita o formato de disputa (Ex: Melhor de 3 ou Melhor de 5 sets).
5.  O Treinador seleciona o formato de disputa. 
6.  O Treinador preenche os dados gerais.
7.  O sistema invoca o UC-06 para vincular o adversário.
8.  O sistema invoca o UC-05 para definir a escalação titular.
9.  O Treinador confirma a criação.
10. O sistema guarda o evento com o status "Aberto".
**Fluxos Alternativos:** 
 
 3a. Evento do tipo "Treino": O Treinador seleciona a opção "Treino". O sistema omite a seleção de formato de disputa e a definição de escalação titular (UC-05). Segue para o passo 6 do Fluxo Principal (pulando os passos 4, 5 e 8). 
6a. Campos obrigatórios não informados: Caso Data, Hora ou Local não sejam preenchidos, o sistema exibe um alerta solicitando os dados obrigatórios. Retorna ao passo 6 do Fluxo Principal. 
9a. Cancelamento da criação: O Treinador cancela a operação antes de confirmar. O sistema descarta os dados preenchidos e o caso de uso é encerrado. 
**Pontos de Inclusão / Extensão:**
<<include>> UC-06 (Gerenciar e vincular equipes adversárias).
<<include>> UC-05 (Definir escalação titular).
**Referências Cruzadas: **RNG-4.
### 5. Especificação UC-05
**Caso de Uso:** UC-05 - Definir Escalação Titular e Líbero
**Ator:** Treinador
**Resumo:** Selecionar os 6 jogadores de linha e, opcionalmente, o líbero que iniciarão a partida, vinculando-os ao evento. 
**Pré-condições:** O evento desportivo deve ser criado ou estar aberto; a instituição deve ter no mínimo 6 jogadores cadastrados.
**Pós-condições:** A formação inicial fica registrada no evento.
**Fluxo Principal:**
1.  O sistema apresenta a lista de jogadores ativos do elenco e as posições disponíveis. 
2.  O Treinador seleciona os 6 jogadores titulares preenchendo as posições obrigatórias de linha (Levantador, Oposto, Ponta 1, Ponta 2, Central 1 e Central 2). 
3.  O Treinador seleciona, opcionalmente, 1 jogador para a função de líbero.
4.  O Treinador submete a formação.
5.  O sistema valida que as 6 posições obrigatórias de linha foram preenchidas. 
6.  O sistema valida que nenhum jogador ocupa mais de uma posição simultaneamente. 
7.  O sistema salva a escalação.
 
**Fluxos Alternativos:**
** **
** **5a. Posições obrigatórias incompletas: Caso menos de 6 posições de linha tenham sido preenchidas, o sistema emite um alerta solicitando o preenchimento de todas as posições obrigatórias. Retorna ao passo 2 do Fluxo Principal. 
6a. Jogador em dose dupla: O sistema emite um alerta se o mesmo jogador for selecionado como titular de linha e líbero em simultâneo. Retorna ao passo 2 do Fluxo Principal.
**Pontos de Inclusão / Extensão:** É incluído (<<include>>) pelo UC-04.
**Referências Cruzadas: **TR.07 (Definir Escalação Titular e Líbero). .
### 6. Especificação UC-06
**Caso de Uso:** UC-06 - Gerenciar e Vincular Equipes Adversárias
**Ator:** Treinador
**Resumo:** Definir contra quem a equipe irá jogar (equipe interna, instituição da plataforma ou adversário manual).
**Pré-condições:** Estar no fluxo de criação de um Evento Esportivo.
**Pós-condições:** O adversário é associado à partida.
**Fluxo Principal:**
1.  O sistema pergunta qual é o tipo de adversário.
2.  O Treinador seleciona "Adversário Manual" (exemplo de fluxo).
3.  O Treinador digita o nome do adversário num campo de texto livre.
4.  O Treinador clica em "Confirmar Adversário".
5.  O sistema registra o nome associado à partida sem criar relações na base de dados.
**Fluxos Alternativos:**
2a. Equipe da Plataforma: O Treinador pesquisa por uma instituição existente no sistema. O sistema cria o vínculo respeitando o sigilo de dados do adversário. Segue para o passo 4 do Fluxo Principal.
**Pontos de Inclusão / Extensão:** É incluído (<<include>>) pelo UC-04.
**Referências Cruzadas: **N/A.
### 7. Especificação UC-07
**Caso de Uso: **UC-07 - Utilizar Módulo CRUD de Estatísticas no Evento
**Atores:** Treinador, Auxiliar Técnico
**Resumo:** Registrar e atualizar ações reais (saques, passes, levantamentos, ataques, bloqueios e defesas) associadas aos jogadores durante a partida. 
**Pré-condições:** O evento desportivo deve estar "Aberto".
**Pós-condições:** A estatística é guardada com a assinatura de quem a registrou (rastreabilidade).
**Fluxo Principal:**
1.  O usuário acessa o painel da partida em andamento.
2.  O sistema exibe a lista de jogadores participantes do evento. 
3.  O usuário seleciona um jogador da lista. 
4.  O sistema exibe os fundamentos permitidos conforme a posição do jogador e suas respectivas classificações definidas na TR.03: Defesa (Defesa [Def] e Erro de Defesa [Err_def]), Passe (A [passe perfeito], B, C e D [erro de passe]), Saque (Flutuante [Flu], ACE, Viagem [Via], Por Cima [Cima] e Fora), Ataque (Dentro e Fora), Bloqueio (Convertido e Errado) e Levantamento (Pipe, Ponta, Centro, Oposto e Errou). 
5.  O usuário seleciona a classificação do fundamento realizado. 
6.  O usuário clica no botão de incrementar (+) ou decrementar (-) o contador (ex.: "Passe A" → "+1 passe"). 
7.  O sistema invoca a verificação do set atual (UC-08). 
8.  O sistema salva a ação na base de dados vinculada ao jogador, ao set e ao evento. 
9.  O usuário repete os passos 3 a 8 enquanto a partida estiver em andamento. 
**Fluxos Alternativos:**
8a. Queda de Conexão: O sistema não consegue se comunicar com o servidor. A ação é guardada em cache local no navegador do usuário com um alerta amigável de que será sincronizada assim que a internet voltar. Retorna ao passo 3 do Fluxo Principal para continuar o registro durante o evento. 
**Pontos de Inclusão / Extensão:**
<<include>> UC-08 (Gerenciar andamento dos sets).
**Referências Cruzadas: **RNG-2 (Resiliência de rede).
### 8. Especificação UC-08
**Caso de Uso:** UC-08 - Gerenciar Andamento dos Sets
**Atores:** Treinador, Auxiliar Técnico
**Resumo:** Iniciar e encerrar as parciais (sets) do jogo para que as estatísticas sejam segmentadas corretamente.
**Pré-condições:** O Evento deve estar "Aberto".
**Pós-condições:** O status de um set é alterado (iniciado ou encerrado) e o placar é registrado.
**Fluxo Principal:**
1.  O usuário clica em "Iniciar 1º Set".
2.  O sistema altera o status do Set 1 para "Em andamento".
3.  O módulo de estatísticas (UC-07) começa a registrar dados neste set.
4.  No fim da parcial, o usuário clica em "Encerrar Set".
5.  O sistema pede a confirmação do placar final do set.
6.  O usuário insere o placar final do set
7.  O usuário confirma o encerramento do set.
8.  O sistema arquiva o set com o placar informado.
9.  O sistema habilita a abertura do próximo set.
**Fluxos Alternativos:**
1a. Limite de Sets Atingido: Se o jogo for "Melhor de 3" e já tiverem ocorrido 3 sets, o sistema desabilita o botão de iniciar novo set. O caso de uso é encerrado.
**Pontos de Inclusão / Extensão:** É incluído (<<include>>) pelo UC-07.
**Referências Cruzadas:** N/A.
### 9. Especificação UC-09
**Caso de Uso:** UC-09 - Encerrar Evento Esportivo
**Ator:** Treinador
**Resumo:** Finalizar a partida, consolidar o resultado final e bloquear novas edições no histórico.
**Pré-condições:** O evento deve estar previamente com status "Aberto".
**Pós-condições: **O evento muda para "Encerrado", tornando todos os seus dados estritamente de leitura para todos os perfis.
**Fluxo Principal:**
1.  O Treinador acessa o menu de opções do evento aberto.
2.  O Treinador clica em "Encerrar Evento".
3.  O sistema exibe um aviso informando que a ação é irreversível.
4.  O Treinador confirma o encerramento.
5.  O sistema atualiza o status do evento no banco de dados para "Encerrado".
6.  O sistema remove as permissões de edição/escrita vinculadas àquela partida.
**Fluxos Alternativos:**
6a. Ação Opcional: O sistema apresenta a opção de exportar o relatório do jogo, ativando o UC-12. Após a conclusão do UC-12 (ou caso o Treinador não deseje exportar), o caso de uso é encerrado. 
**Pontos de Inclusão / Extensão:**
<<extend>> UC-12 (Exportar relatórios da partida).
**Referências Cruzadas:** RNG-4 (Preservação de integridade histórica).
### 10. Especificação UC-10
**Caso de Uso: **UC-10 - Acessar Visualizações Gráficas de Desempenho
**Ator:** Treinador
**Resumo:** Exibir um painel completo (dashboard) contendo os dados estatísticos consolidados e os índices de eficiência/aproveitamento de todos os fundamentos para todo o elenco.
**Pré-condições:** Estar autenticado como Treinador.
**Pós-condições:** O sistema gera os gráficos na tela.
**Fluxo Principal:**
1.  O Treinador acessa a aba "Desempenho da Equipe".
2.  O sistema compila os dados primários de todos os eventos encerrados.
3.  O sistema gera os gráficos de pizza(ex: eficácia de ataque, porcentagem de utilização de tipos de passe).
4.  O sistema exibe os gráficos na tela do usuário.
**Fluxos Alternativos:**
2a. Ausência de Dados: Se a equipe não tiver nenhum evento registrado, o sistema carrega o painel vazio ou com os dados simulados da base de exemplos. Segue para o passo 3 do Fluxo Principal. 
**Pontos de Inclusão / Extensão:** "É estendido (<<extend>>) pela aplicação de filtros de busca no dashboard (TR.09)". 
**Referências Cruzadas:** RNG-3 (Dados de exemplo).
### 11. Especificação UC-11
**Caso de Uso:** UC-11 - Visualizar Painel de Estatísticas Individuais e Médias da Equipe
**Ator:** Jogador
**Resumo:** O jogador acessa o seu dashboard para visualizar suas próprias estatísticas de desempenho por fundamento e as médias consolidadas da equipe. 
**Pré-condições:** Estar autenticado com o perfil de Jogador e vinculado a uma Instituição. 
**Pós-condições: **O sistema exibe os gráficos de métricas individuais do jogador e as médias coletivas da equipe em modo apenas leitura. 
**Fluxo Principal:**
1.  O Jogador acessa a seção "Meu Desempenho".
2.  O sistema recupera, em modo apenas leitura, as estatísticas dos eventos com status "Encerrado" vinculadas ao ID do jogador e à sua Instituição. 
3.  O sistema exibe os gráficos de pizza de desempenho individual, contendo apenas os fundamentos permitidos para a posição do jogador.
4.  O sistema exibe os gráficos de pizza com as médias consolidadas da equipe.  
**Fluxos Alternativos:**
2a. Tentativa de Acesso Indevido: Se o jogador tentar forçar o URL para ver o painel de outro jogador (alterando o ID na barra de endereços), o sistema bloqueia a ação, redireciona para uma página de erro amigável e registra a violação no log. O caso de uso é encerrado.
**Pontos de Inclusão / Extensão:** É estendido (<<extend>>) pela comparação de médias por posição (J.03). 
**Referências Cruzadas: **J.01 (Visualizar Painel de Estatísticas Individuais e Médias da Equipe), RNG-1 (Perfil Jogador), RNG-2 (Log de acesso indevido), RNG-3 (Dados de exemplo), RNG-4 (Eventos encerrados), RNF-8 (Proteção de rotas). .
### 12. Especificação UC-12
**Caso de Uso:** UC-12 - Exportar Relatórios da Partida (PDF/CSV)
**Ator:** Treinador
**Resumo:** Gerar um arquivo consolidado das estatísticas após o encerramento do jogo para consumo offline.
**Pré-condições:** O Evento Esportivo selecionado deve estar "Encerrado".
**Pós-condições:** O arquivo é baixado para a máquina local do usuário.
**Fluxo Principal:**
1.  O Treinador visualiza um evento encerrado.
2.  O Treinador clica no botão "Exportar Relatório".
3.  O sistema pergunta o formato desejado (PDF ou CSV).
4.  O Treinador seleciona o formato.
5.  O sistema processa os dados da tabela consolidada de fundamentos.
6.  O sistema inicia o download do arquivo no navegador do usuário.
**Fluxos Alternativos:** 
4a. Cancelamento da exportação: O Treinador fecha a seleção sem escolher um formato. O caso de uso é encerrado. 
5a. Falha na geração ou download do arquivo (RNG-2): Caso ocorra erro técnico ao gerar ou baixar o relatório, o sistema exibe uma página de erro amigável, registra a falha no log de segurança e o caso de uso é encerrado. 
**Pontos de Inclusão / Extensão:** Estende o UC-09 (Encerrar Evento Esportivo).
**Referências Cruzadas:** N/A.
