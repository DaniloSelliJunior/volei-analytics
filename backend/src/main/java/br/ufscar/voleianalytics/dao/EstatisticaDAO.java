package br.ufscar.voleianalytics.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.ufscar.voleianalytics.model.Estatistica;
import br.ufscar.voleianalytics.model.EventoEsportivo;
import br.ufscar.voleianalytics.model.Fundamento;
import br.ufscar.voleianalytics.model.Jogador;
import br.ufscar.voleianalytics.model.SetPartida;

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
}