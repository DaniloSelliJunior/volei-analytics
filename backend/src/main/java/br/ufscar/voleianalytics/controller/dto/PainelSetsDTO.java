package br.ufscar.voleianalytics.controller.dto;

import java.util.List;

import br.ufscar.voleianalytics.model.EventoEsportivo;
import br.ufscar.voleianalytics.model.LadoVencedor;
import br.ufscar.voleianalytics.model.SetPartida;

/** Resposta da TR.10: tudo o que a PartidaView precisa para desenhar o painel de sets. */
public record PainelSetsDTO(EventoResumoDTO evento, List<SetDTO> sets, Integer setEmAndamento,
                            int setsVencidosEquipe, int setsVencidosAdversario,
                            boolean formatoConcluido, boolean podeIniciarSet) {

    public static PainelSetsDTO de(EventoEsportivo e) {
        SetPartida emAndamento = e.obterSetEmAndamento();
        boolean podeIniciar = e.ehPartida() && e.estaAberto() && emAndamento == null && !e.formatoConcluido();
        return new PainelSetsDTO(
                EventoResumoDTO.de(e),
                e.getSets().stream().map(SetDTO::de).toList(),
                emAndamento == null ? null : emAndamento.getNumero(),
                e.contarSetsVencidos(LadoVencedor.EQUIPE),
                e.contarSetsVencidos(LadoVencedor.ADVERSARIO),
                e.formatoConcluido(),
                podeIniciar);
    }
}
