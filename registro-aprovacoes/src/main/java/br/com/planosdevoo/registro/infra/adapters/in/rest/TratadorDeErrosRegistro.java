package br.com.planosdevoo.registro.infra.adapters.in.rest;

import br.com.planosdevoo.registro.domain.model.RegistroNaoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice(basePackages = "br.com.planosdevoo.registro")
public class TratadorDeErrosRegistro {

    @ExceptionHandler(RegistroNaoEncontradoException.class)
    public ProblemDetail naoEncontrado(RegistroNaoEncontradoException e) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
        p.setTitle("Registro não encontrado");
        return p;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail parametroInvalido(MethodArgumentTypeMismatchException e) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Identificador de plano inválido.");
        p.setTitle("Requisição inválida");
        return p;
    }
}
