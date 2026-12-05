package br.ufscar.voleianalytics.model;

/** Recurso inexistente. O controller converte em HTTP 404 com {"erro": mensagem}. */
public class RecursoNaoEncontradoException extends RuntimeException {
    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
