package br.ufscar.voleianalytics.config;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.ufscar.voleianalytics.dao.EstatisticaDAO;
import br.ufscar.voleianalytics.dao.EventoDAO;
import br.ufscar.voleianalytics.dao.InstituicaoDAO;
import br.ufscar.voleianalytics.dao.JogadorDAO;
import br.ufscar.voleianalytics.dao.UsuarioDAO;
import br.ufscar.voleianalytics.model.Estatistica;
import br.ufscar.voleianalytics.model.EventoEsportivo;
import br.ufscar.voleianalytics.model.FormatoDisputa;
import br.ufscar.voleianalytics.model.Fundamento;
import br.ufscar.voleianalytics.model.Instituicao;
import br.ufscar.voleianalytics.model.Jogador;
import br.ufscar.voleianalytics.model.Perfil;
import br.ufscar.voleianalytics.model.Posicao;
import br.ufscar.voleianalytics.model.SetPartida;
import br.ufscar.voleianalytics.model.TipoEvento;
import br.ufscar.voleianalytics.model.Usuario;

/**
 * Dados de exemplo (RNG-3, RNF-9). Só roda com o banco vazio.
 * Para recriar: pare o backend, apague o arquivo backend/volei.db e suba de novo.
 * Cada user story acrescenta seus dados no método da sua seção, via PR.
 */
@Component
public class DadosIniciais implements CommandLineRunner {

    public static final String SENHA_PADRAO = "123456";

    private final InstituicaoDAO instituicaoDAO;
    private final UsuarioDAO usuarioDAO;
    private final JogadorDAO jogadorDAO;
    private final EventoDAO eventoDAO;
    private final EstatisticaDAO estatisticaDAO;

    public DadosIniciais(InstituicaoDAO instituicaoDAO, UsuarioDAO usuarioDAO, JogadorDAO jogadorDAO,
                         EventoDAO eventoDAO, EstatisticaDAO estatisticaDAO) {
        this.instituicaoDAO = instituicaoDAO;
        this.usuarioDAO = usuarioDAO;
        this.jogadorDAO = jogadorDAO;
        this.eventoDAO = eventoDAO;
        this.estatisticaDAO = estatisticaDAO;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (instituicaoDAO.count() > 0) {
            return;
        }

        // ---------- Base: instituição, usuários e elenco ----------
        Instituicao ufscar = instituicaoDAO.save(new Instituicao("Vôlei UFSCar", "volei@ufscar.br",
                "(16) 3351-0000", "Rod. Washington Luís, km 235 - São Carlos/SP", true));

        usuarioDAO.save(new Usuario("Admin", "admin@volei.local", SENHA_PADRAO, Perfil.ADMINISTRADOR, null));
        Usuario treinador = usuarioDAO.save(new Usuario("Treinador Carlos", "treinador@volei.local",
                SENHA_PADRAO, Perfil.TREINADOR, ufscar));
        usuarioDAO.save(new Usuario("Auxiliar Ana", "auxiliar@volei.local", SENHA_PADRAO,
                Perfil.AUXILIAR_TECNICO, ufscar));

        Object[][] elenco = {
                {"PLAYER_A", Posicao.LEVANTADOR, 1}, {"PLAYER_B", Posicao.OPOSTO, 2},
                {"PLAYER_C", Posicao.PONTEIRO, 3}, {"PLAYER_D", Posicao.PONTEIRO, 4},
                {"PLAYER_E", Posicao.CENTRAL, 5}, {"PLAYER_F", Posicao.CENTRAL, 6},
                {"PLAYER_G", Posicao.LIBERO, 7}, {"PLAYER_H", Posicao.PONTEIRO, 8},
        };
        List<Jogador> jogadores = new ArrayList<>();
        for (Object[] j : elenco) {
            String nome = (String) j[0];
            String email = nome.toLowerCase().replace("player_", "jogador.") + "@volei.local";
            Usuario conta = usuarioDAO.save(new Usuario(nome, email, SENHA_PADRAO, Perfil.JOGADOR, ufscar));
            jogadores.add(jogadorDAO.save(new Jogador(nome, null, (Posicao) j[1], (Integer) j[2], ufscar, conta)));
        }

        // ---------- Histórico: partidas encerradas (usadas por gráficos, J.01, J.02) ----------
        EventoEsportivo jogo1 = partida(LocalDateTime.of(2026, 10, 18, 15, 0), "Ginásio da UFSCar",
                "Leões FC", FormatoDisputa.MELHOR_DE_3, ufscar, treinador, new int[][]{{25, 20}, {25, 22}});
        jogo1.encerrar();
        jogo1 = eventoDAO.save(jogo1);
        estatisticasDeExemplo(jogo1, jogadores, 1);

        EventoEsportivo jogo2 = partida(LocalDateTime.of(2026, 11, 8, 10, 0), "Ginásio Municipal de São Carlos",
                "Tigres Vôlei", FormatoDisputa.MELHOR_DE_5, ufscar, treinador,
                new int[][]{{25, 18}, {22, 25}, {25, 21}, {25, 19}});
        jogo2.encerrar();
        jogo2 = eventoDAO.save(jogo2);
        estatisticasDeExemplo(jogo2, jogadores, 2);

        // ---------- TR.10: partida aberta, sem sets, para a demo de iniciar/encerrar sets ----------
        eventoDAO.save(partida(LocalDateTime.of(2026, 12, 12, 15, 0), "Ginásio da UFSCar",
                "Águias Vôlei", FormatoDisputa.MELHOR_DE_3, ufscar, treinador, new int[][]{}));

        // ---------- TR.03: partida aberta com o 2º set em andamento, para registrar estatísticas ----------
        EventoEsportivo jogo4 = partida(LocalDateTime.of(2026, 12, 13, 16, 0), "Ginásio da UFSCar",
                "Falcões EC", FormatoDisputa.MELHOR_DE_5, ufscar, treinador, new int[][]{{25, 23}});
        jogo4.criarProximoSet();
        eventoDAO.save(jogo4);

        // ---------- Treino aberto ----------
        eventoDAO.save(new EventoEsportivo(TipoEvento.TREINO, LocalDateTime.of(2026, 12, 10, 19, 0),
                "Quadra 2 - UFSCar", null, null, ufscar, treinador));

        // ---------- TR.09: treino encerrado com estatísticas, para o filtro por tipo de evento ----------
        EventoEsportivo treinoEncerrado = new EventoEsportivo(TipoEvento.TREINO, LocalDateTime.of(2026, 11, 29, 9, 0),
                "Quadra 2 - UFSCar", null, null, ufscar, treinador);
        treinoEncerrado.encerrar();
        treinoEncerrado = eventoDAO.save(treinoEncerrado);
        for (Jogador jogador : jogadores) {
            for (Fundamento f : jogador.getPosicao().fundamentosPermitidos()) {
                List<String> classes = f.getClassificacoes();
                for (int i = 0; i < classes.size(); i++) {
                    int qtd = (jogador.getNumeroCamisa() + i * 2) % 4; // valores fixos, sem sorteio
                    if (qtd > 0) {
                        estatisticaDAO.save(new Estatistica(jogador, treinoEncerrado, null, f, classes.get(i), qtd));
                    }
                }
            }
        }

        // ---------- TR.01: jogador desativado, para mostrar que a camisa 9 fica livre (RN-2) ----------
        Usuario contaPlayerI = usuarioDAO.save(new Usuario("PLAYER_I", "jogador.i@volei.local", SENHA_PADRAO,
                Perfil.JOGADOR, ufscar));
        Jogador playerI = new Jogador("PLAYER_I", null, Posicao.OPOSTO, List.of(Posicao.PONTEIRO), 9, "G",
                LocalDate.of(2003, 8, 21), "Atleta desativado do elenco.", ufscar, contaPlayerI);
        playerI.desativar();
        jogadorDAO.save(playerI);
    }

    /** Monta uma partida e encerra os sets com os placares informados. */
    private EventoEsportivo partida(LocalDateTime dataHora, String local, String adversario, FormatoDisputa formato,
                                    Instituicao instituicao, Usuario treinador, int[][] placares) {
        EventoEsportivo e = new EventoEsportivo(TipoEvento.PARTIDA, dataHora, local, adversario,
                formato, instituicao, treinador);
        for (int[] p : placares) {
            e.criarProximoSet().encerrar(p[0], p[1]);
        }
        return e;
    }

    /** Valores fixos (não aleatórios) para os gráficos saírem iguais em todas as máquinas. */
    private void estatisticasDeExemplo(EventoEsportivo evento, List<Jogador> jogadores, int semente) {
        for (SetPartida set : evento.getSets()) {
            for (Jogador jogador : jogadores) {
                for (Fundamento f : jogador.getPosicao().fundamentosPermitidos()) {
                    List<String> classes = f.getClassificacoes();
                    for (int i = 0; i < classes.size(); i++) {
                        int qtd = (jogador.getNumeroCamisa() * 3 + set.getNumero() * 2 + i * 5 + semente) % 6;
                        if (qtd > 0) {
                            estatisticaDAO.save(new Estatistica(jogador, evento, set, f, classes.get(i), qtd));
                        }
                    }
                }
            }
        }
    }
}
