package br.ufscar.voleianalytics.model;

import java.time.LocalDate;
import java.util.Locale;

/**
 * TR.09 - Filtros de busca do dashboard de desempenho (dono: Eduardo).
 * Não é entidade (não é salva no banco): guarda os critérios escolhidos pelo Treinador
 * e decide quais eventos atendem à busca. Todos os critérios são opcionais (nulo = sem filtro).
 */
public class FiltrosDashboard {

    private final LocalDate dataInicio;
    private final LocalDate dataFim;
    private final String nomeAdversario;
    private final TipoEvento tipoEvento;

    public FiltrosDashboard(LocalDate dataInicio, LocalDate dataFim, String nomeAdversario, TipoEvento tipoEvento) {
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.nomeAdversario = (nomeAdversario == null || nomeAdversario.isBlank()) ? null : nomeAdversario.trim();
        this.tipoEvento = tipoEvento;
    }

    /** TR.09 RN-1: a Data Fim não pode ser anterior à Data Início. */
    public void validarPeriodo() {
        if (dataInicio != null && dataFim != null && dataFim.isBefore(dataInicio)) {
            throw new RegraNegocioException("A Data Fim não pode ser anterior à Data Início.");
        }
    }

    /**
     * TR.09 RN-1: o evento atende a todos os filtros informados?
     * Período: sobre a data do evento, com Data Início e Data Fim inclusivas.
     * Adversário: o nome cadastrado contém o texto informado, ignorando maiúsculas.
     * Treinos não têm adversário, então ficam de fora quando há filtro de adversário.
     */
    public boolean aceita(EventoEsportivo evento) {
        LocalDate data = evento.getDataHora().toLocalDate();
        if (dataInicio != null && data.isBefore(dataInicio)) {
            return false;
        }
        if (dataFim != null && data.isAfter(dataFim)) {
            return false;
        }
        if (tipoEvento != null && evento.getTipo() != tipoEvento) {
            return false;
        }
        if (nomeAdversario != null) {
            String adversario = evento.getAdversario();
            return adversario != null
                    && adversario.toLowerCase(Locale.ROOT).contains(nomeAdversario.toLowerCase(Locale.ROOT));
        }
        return true;
    }

    public LocalDate getDataInicio() { return dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
    public String getNomeAdversario() { return nomeAdversario; }
    public TipoEvento getTipoEvento() { return tipoEvento; }
}
