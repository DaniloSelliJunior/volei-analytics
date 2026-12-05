package br.ufscar.voleianalytics.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import br.ufscar.voleianalytics.controller.dto.ErroDTO;
import br.ufscar.voleianalytics.model.PermissaoNegadaException;
import br.ufscar.voleianalytics.model.RecursoNaoEncontradoException;
import br.ufscar.voleianalytics.model.RegraNegocioException;

/** Converte as exceções em respostas {"erro": "..."} (RNG-2). Não criar outro tratador: estender este. */
@RestControllerAdvice
public class TratadorDeErros {

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroDTO> regraNegocio(RegraNegocioException e) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(new ErroDTO(e.getMessage()));
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroDTO> naoEncontrado(RecursoNaoEncontradoException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErroDTO(e.getMessage()));
    }

    @ExceptionHandler(PermissaoNegadaException.class)
    public ResponseEntity<ErroDTO> permissao(PermissaoNegadaException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErroDTO(e.getMessage()));
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ErroDTO> semUsuario(MissingRequestHeaderException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ErroDTO("Selecione um usuário em \"Entrar como\" antes de continuar."));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroDTO> validacao(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .findFirst().orElse("Dados inválidos.");
        return ResponseEntity.badRequest().body(new ErroDTO(msg));
    }
}
