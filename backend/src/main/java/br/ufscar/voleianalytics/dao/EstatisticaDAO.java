package br.ufscar.voleianalytics.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.ufscar.voleianalytics.model.Estatistica;
import br.ufscar.voleianalytics.model.EventoEsportivo;
import br.ufscar.voleianalytics.model.FiltrosDashboard;
import br.ufscar.voleianalytics.model.Fundamento;
import br.ufscar.voleianalytics.model.Jogador;
import br.ufscar.voleianalytics.model.SetPartida;
import br.ufscar.voleianalytics.model.StatusEvento;

public interface EstatisticaDAO extends JpaRepository<Estatistica, Long> {

    List<Estatistica> findByEventoId(Long eventoId);

    long countByEventoId(Long eventoId);

    List<Estatistica> findByEventoIdAndSetId(Long eventoId, Long setId);

    List<Estatistica> findByEventoIdAndSetIsNull(Long eventoId);

    Optional<Estatistica> findByEventoIdAndSetIdAndJogadorIdAndFundamentoAndClassificacao(
            Long eventoId, Long setId, Long jogadorId, Fundamento fundamento, String classificacao);

    Optional<Estatistica> findByEventoIdAndSetIsNullAndJogadorIdAndFundamentoAndClassificacao(
            Long eventoId, Long jogadorId, Fundamento fundamento, String classificacao);

    /** Nome usado nos diagramas de classe e sequência da TR.03. */
    default Estatistica buscarOuCriar(EventoEsportivo evento, SetPartida set, Jogador jogador,
                                      Fundamento fundamento, String classificacao) {
        Optional<Estatistica> existente = (set != null)
                ? findByEventoIdAndSetIdAndJogadorIdAndFundamentoAndClassificacao(
                        evento.getId(), set.getId(), jogador.getId(), fundamento, classificacao)
                : findByEventoIdAndSetIsNullAndJogadorIdAndFundamentoAndClassificacao(
                        evento.getId(), jogador.getId(), fundamento, classificacao);

        return existente.orElseGet(() -> new Estatistica(jogador, evento, set, fundamento, classificacao, 0));
    }

    // ---------- TR.09: filtros no dashboard de desempenho ----------

    List<Estatistica> findByEventoInstituicaoIdAndEventoStatus(Long instituicaoId, StatusEvento status);

    /**
     * Nome usado nos diagramas da TR.09: estatísticas dos eventos ENCERRADOS da instituição
     * (TR.05 RN-2, RNG-4) cujo evento atende aos filtros (FiltrosDashboard.aceita).
     */
    default List<Estatistica> buscarPorFiltros(Long instituicaoId, FiltrosDashboard filtros) {
        return findByEventoInstituicaoIdAndEventoStatus(instituicaoId, StatusEvento.ENCERRADO).stream()
                .filter(e -> filtros.aceita(e.getEvento()))
                .toList();
    }

    // ---------- J.01: painel de estatísticas do jogador (somente leitura, só eventos encerrados) ----------

    List<Estatistica> findByJogadorIdAndEventoStatus(Long jogadorId, StatusEvento status);

    /** Nome usado no diagrama da J.01 (RN-1): estatísticas do próprio jogador em eventos ENCERRADOS. */
    default List<Estatistica> buscarEstatisticasIndividuais(Long jogadorId) {
        return findByJogadorIdAndEventoStatus(jogadorId, StatusEvento.ENCERRADO);
    }

    /** Nome usado no diagrama da J.01 (RN-1): estatísticas de toda a equipe (Instituição) em eventos ENCERRADOS. */
    default List<Estatistica> buscarEstatisticasDaEquipe(Long instituicaoId) {
        return findByEventoInstituicaoIdAndEventoStatus(instituicaoId, StatusEvento.ENCERRADO);
    }

    // ---------- TR.01: cadastro de jogadores ----------

    boolean existsByJogadorId(Long jogadorId);

    /** Nome usado nos diagramas da TR.01 (RN-3). */
    default boolean possuiEstatisticasVinculadas(Long idJogador) {
        return existsByJogadorId(idJogador);
    }
}
