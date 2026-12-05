package br.ufscar.voleianalytics.controller.dto;

import br.ufscar.voleianalytics.model.LadoVencedor;
import br.ufscar.voleianalytics.model.SetPartida;
import br.ufscar.voleianalytics.model.StatusSet;

public record SetDTO(Long id, int numero, StatusSet status, Integer pontosEquipe,
                     Integer pontosAdversario, LadoVencedor vencedor) {

    public static SetDTO de(SetPartida s) {
        return new SetDTO(s.getId(), s.getNumero(), s.getStatus(), s.getPontosEquipe(),
                s.getPontosAdversario(), s.getVencedor());
    }
}
