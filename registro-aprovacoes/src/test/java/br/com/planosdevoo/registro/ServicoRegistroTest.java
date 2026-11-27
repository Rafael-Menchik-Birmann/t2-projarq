package br.com.planosdevoo.registro;

import br.com.planosdevoo.registro.domain.model.ConteudoInvalidoException;
import br.com.planosdevoo.registro.domain.model.RegistroDeAprovacao;
import br.com.planosdevoo.registro.domain.model.RegistroDuplicadoException;
import br.com.planosdevoo.registro.domain.model.RegistroNaoEncontradoException;
import br.com.planosdevoo.registro.domain.ports.in.usecases.RegistrarAprovacaoCommand;
import br.com.planosdevoo.registro.domain.ports.in.usecases.ResultadoRegistro;
import br.com.planosdevoo.registro.domain.ports.in.usecases.impl.ServicoRegistro;
import br.com.planosdevoo.registro.domain.ports.out.repositories.RepositorioRegistros;
import br.com.planosdevoo.registro.domain.ports.out.repositories.UnidadeDeTrabalho;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Caso de uso de registro com portas em memória (sem Spring, sem banco, sem RabbitMQ). */
class ServicoRegistroTest {

    static class RegistrosEmMemoria implements RepositorioRegistros {
        final List<RegistroDeAprovacao> todos = new ArrayList<>();
        boolean simularConcorrencia;

        @Override
        public boolean existeEvento(UUID eventoId) {
            return !simularConcorrencia && todos.stream().anyMatch(r -> r.eventoId().equals(eventoId));
        }

        @Override
        public boolean existePlano(Long planoId) {
            return !simularConcorrencia && todos.stream().anyMatch(r -> r.planoId().equals(planoId));
        }

        @Override
        public void salvar(RegistroDeAprovacao registro) {
            if (todos.stream().anyMatch(r -> r.eventoId().equals(registro.eventoId()) || r.planoId().equals(registro.planoId()))) {
                throw new RegistroDuplicadoException("duplicado");
            }
            todos.add(registro);
        }

        @Override
        public Optional<RegistroDeAprovacao> doPlano(Long planoId) {
            return todos.stream().filter(r -> r.planoId().equals(planoId)).findFirst();
        }

        @Override
        public List<RegistroDeAprovacao> todos() {
            return List.copyOf(todos);
        }
    }

    static class UnidadeImediata implements UnidadeDeTrabalho {
        @Override
        public <T> T executar(Supplier<T> operacao) {
            return operacao.get();
        }

        @Override
        public <T> T consultar(Supplier<T> consulta) {
            return consulta.get();
        }
    }

    private final RegistrosEmMemoria registros = new RegistrosEmMemoria();
    private final ServicoRegistro servico = new ServicoRegistro(registros, new UnidadeImediata(),
            Clock.fixed(Instant.parse("2026-12-01T15:00:00Z"), ZoneOffset.UTC));

    static RegistrarAprovacaoCommand comando(long planoId, int versao) {
        return new RegistrarAprovacaoCommand(UUID.nameUUIDFromBytes(("plano-aprovado:" + planoId).getBytes()), planoId,
                versao, Instant.parse("2026-12-01T14:59:00Z"), "ana", "Ana Souza", "PR-GOA", "POA", "CWB",
                LocalDateTime.parse("2027-01-15T20:00:00"), LocalDateTime.parse("2027-01-15T20:44:00"), 2, "{\"planoId\":" + planoId + "}");
    }

    @Test
    void mesmaAprovacaoRecebidaVariasVezesGeraUmUnicoRegistro() {
        assertEquals(ResultadoRegistro.REGISTRADO, servico.registrar(comando(1, 1)));
        assertEquals(ResultadoRegistro.JA_REGISTRADO, servico.registrar(comando(1, 1)));
        assertEquals(ResultadoRegistro.JA_REGISTRADO, servico.registrar(comando(1, 1)));
        assertEquals(1, servico.listar().size());
        assertEquals("ana", servico.doPlano(1L).criador());
        assertEquals(Instant.parse("2026-12-01T15:00:00Z"), servico.doPlano(1L).recebidoEm());
    }

    @Test
    void entregaConcorrenteDetectadaPeloBancoTambemEhIdempotente() {
        servico.registrar(comando(2, 1));
        registros.simularConcorrencia = true; // a verificação prévia "não vê" o registro gravado pelo outro consumidor
        assertEquals(ResultadoRegistro.JA_REGISTRADO, servico.registrar(comando(2, 1)));
        assertEquals(1, registros.todos.size());
    }

    @Test
    void conteudoForaDoContratoEhRejeitado() {
        assertThrows(ConteudoInvalidoException.class, () -> servico.registrar(comando(3, 2)));
        RegistrarAprovacaoCommand semOrigem = new RegistrarAprovacaoCommand(UUID.randomUUID(), 4L, 1, Instant.now(), "ana",
                null, null, " ", "CWB", LocalDateTime.now(), null, 1, "{}");
        assertThrows(ConteudoInvalidoException.class, () -> servico.registrar(semOrigem));
        RegistrarAprovacaoCommand semTrechos = new RegistrarAprovacaoCommand(UUID.randomUUID(), 5L, 1, Instant.now(), "ana",
                null, null, "POA", "CWB", LocalDateTime.now(), null, 0, "{}");
        assertThrows(ConteudoInvalidoException.class, () -> servico.registrar(semTrechos));
        assertEquals(0, registros.todos.size());
    }

    @Test
    void planoSemRegistro() {
        assertThrows(RegistroNaoEncontradoException.class, () -> servico.doPlano(99L));
    }
}
