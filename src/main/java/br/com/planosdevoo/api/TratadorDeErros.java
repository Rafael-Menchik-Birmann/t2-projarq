package br.com.planosdevoo.api;

import br.com.planosdevoo.aplicacao.ConflitoDeReservaException;
import br.com.planosdevoo.aplicacao.PlanoInvalidoException;
import br.com.planosdevoo.aplicacao.RecursoDuplicadoException;
import br.com.planosdevoo.aplicacao.RecursoNaoEncontradoException;
import br.com.planosdevoo.dominio.comum.OperacaoNaoPermitidaException;
import br.com.planosdevoo.dominio.comum.RegraDeNegocioException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Traduz exceções em respostas RFC 7807 (application/problem+json).
 * <ul>
 *   <li>400 — requisição malformada (JSON, tipos, campos obrigatórios)</li>
 *   <li>404 — recurso inexistente</li>
 *   <li>409 — operação incompatível com a situação (ex.: alterar plano aprovado, cancelar voo executado),
 *       identificador duplicado ou conflito de reserva concorrente</li>
 *   <li>422 — regra de negócio violada (inclui aprovação recusada, com a lista de violações)</li>
 * </ul>
 */
@RestControllerAdvice
public class TratadorDeErros {

    private static final Logger LOG = LoggerFactory.getLogger(TratadorDeErros.class);

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ProblemDetail naoEncontrado(RecursoNaoEncontradoException e) {
        return problema(HttpStatus.NOT_FOUND, "Recurso não encontrado", e.getMessage());
    }

    @ExceptionHandler(RecursoDuplicadoException.class)
    public ProblemDetail duplicado(RecursoDuplicadoException e) {
        return problema(HttpStatus.CONFLICT, "Identificador já cadastrado", e.getMessage());
    }

    @ExceptionHandler(OperacaoNaoPermitidaException.class)
    public ProblemDetail operacaoNaoPermitida(OperacaoNaoPermitidaException e) {
        return problema(HttpStatus.CONFLICT, "Operação não permitida na situação atual", e.getMessage());
    }

    @ExceptionHandler(PlanoInvalidoException.class)
    public ProblemDetail planoInvalido(PlanoInvalidoException e) {
        ProblemDetail p = problema(HttpStatus.UNPROCESSABLE_ENTITY, "Plano não aprovado", e.getMessage());
        p.setProperty("validacao", e.getValidacao());
        return p;
    }

    @ExceptionHandler(ConflitoDeReservaException.class)
    public ProblemDetail conflitoDeReserva(ConflitoDeReservaException e) {
        return problema(HttpStatus.CONFLICT, "Conflito de reserva", e.getMessage());
    }

    @ExceptionHandler(RegraDeNegocioException.class)
    public ProblemDetail regraDeNegocio(RegraDeNegocioException e) {
        return problema(HttpStatus.UNPROCESSABLE_ENTITY, "Regra de negócio violada", e.getMessage());
    }

    @ExceptionHandler({OptimisticLockingFailureException.class, PessimisticLockingFailureException.class})
    public ProblemDetail concorrencia(RuntimeException e) {
        return problema(HttpStatus.CONFLICT, "Alteração concorrente",
                "O recurso foi alterado por outra operação ao mesmo tempo. Consulte-o novamente e repita a operação.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail integridade(DataIntegrityViolationException e) {
        LOG.warn("Violação de integridade", e);
        return problema(HttpStatus.CONFLICT, "Violação de integridade dos dados",
                "A operação viola uma restrição do banco de dados (ex.: recurso já reservado ou registro imutável).");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail dadosInvalidos(MethodArgumentNotValidException e) {
        Map<String, String> campos = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(f -> campos.put(f.getField(), f.getDefaultMessage()));
        ProblemDetail p = problema(HttpStatus.BAD_REQUEST, "Dados inválidos", "Corrija os campos indicados.");
        p.setProperty("campos", campos);
        return p;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail corpoIlegivel(HttpMessageNotReadableException e) {
        return problema(HttpStatus.BAD_REQUEST, "Corpo da requisição inválido",
                "JSON malformado ou com valores de tipo inesperado (datas em ISO-8601, ex.: 2027-01-15T10:40:00; "
                        + "enumerações em maiúsculas, ex.: POUSO).");
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    public ProblemDetail parametroInvalido(Exception e) {
        return problema(HttpStatus.BAD_REQUEST, "Parâmetro inválido", e.getMessage());
    }

    private static ProblemDetail problema(HttpStatus status, String titulo, String detalhe) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(status, detalhe);
        p.setTitle(titulo);
        return p;
    }
}
