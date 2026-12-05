package br.ufscar.voleianalytics.controller.dto;

import java.time.LocalDateTime;

import br.ufscar.voleianalytics.model.EventoEsportivo;
import br.ufscar.voleianalytics.model.FormatoDisputa;
import br.ufscar.voleianalytics.model.StatusEvento;
import br.ufscar.voleianalytics.model.TipoEvento;

public record EventoResumoDTO(Long id, TipoEvento tipo, LocalDateTime dataHora, String local,
                              String adversario, StatusEvento status, FormatoDisputa formato,
                              Long instituicaoId, String instituicaoNome) {

    public static EventoResumoDTO de(EventoEsportivo e) {
        return new EventoResumoDTO(e.getId(), e.getTipo(), e.getDataHora(), e.getLocal(),
                e.getAdversario(), e.getStatus(), e.getFormato(),
                e.getInstituicao().getId(), e.getInstituicao().getNome());
    }
}
