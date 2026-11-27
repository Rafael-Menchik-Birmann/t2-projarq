package br.com.planosdevoo.rede;

import br.com.planosdevoo.rede.domain.model.Aeroporto;
import br.com.planosdevoo.rede.domain.model.Aerovia;
import br.com.planosdevoo.rede.domain.model.excecoes.RecursoDuplicadoException;
import br.com.planosdevoo.rede.domain.model.excecoes.RecursoNaoEncontradoException;
import br.com.planosdevoo.rede.domain.model.excecoes.RegraDeNegocioException;
import br.com.planosdevoo.rede.domain.ports.in.usecases.CadastrarAeroportoCommand;
import br.com.planosdevoo.rede.domain.ports.in.usecases.CadastrarAeroviaCommand;
import br.com.planosdevoo.rede.domain.ports.in.usecases.impl.ServicoRede;
import br.com.planosdevoo.rede.domain.ports.out.repositories.RepositorioAeroportos;
import br.com.planosdevoo.rede.domain.ports.out.repositories.RepositorioAerovias;
import br.com.planosdevoo.rede.domain.ports.out.repositories.UnidadeDeTrabalho;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Casos de uso do cadastro da rede com repositórios em memória. */
class ServicoRedeTest {

    private final Map<String, Aeroporto> aeroportos = new LinkedHashMap<>();
    private final Map<String, Aerovia> aerovias = new LinkedHashMap<>();

    private final ServicoRede servico = new ServicoRede(new RepositorioAeroportos() {
        public List<Aeroporto> todos() { return List.copyOf(aeroportos.values()); }
        public Optional<Aeroporto> porCodigo(String c) { return Optional.ofNullable(aeroportos.get(c)); }
        public boolean existe(String c) { return aeroportos.containsKey(c); }
        public Aeroporto salvar(Aeroporto a) { aeroportos.put(a.getCodigo(), a); return a; }
    }, new RepositorioAerovias() {
        public List<Aerovia> filtrar(String o, String d) {
            return aerovias.values().stream().filter(a -> (o == null || a.getOrigem().equals(o)) && (d == null || a.getDestino().equals(d))).toList();
        }
        public Optional<Aerovia> porId(String id) { return Optional.ofNullable(aerovias.get(id)); }
        public boolean existe(String id) { return aerovias.containsKey(id); }
        public Aerovia salvar(Aerovia a) { aerovias.put(a.getId(), a); return a; }
    }, new UnidadeDeTrabalho() {
        public <T> T executar(Supplier<T> o) { return o.get(); }
        public <T> T consultar(Supplier<T> c) { return c.get(); }
    });

    ServicoRedeTest() {
        servico.cadastrar(new CadastrarAeroportoCommand("POA", "Porto Alegre", 41));
        servico.cadastrar(new CadastrarAeroportoCommand("FLN", "Florianópolis", 16));
        servico.cadastrar(new CadastrarAeroportoCommand("GRU", "Guarulhos", 115));
        servico.cadastrar(new CadastrarAeroviaCommand("R1", "POA", "FLN", 363));
        servico.cadastrar(new CadastrarAeroviaCommand("R2", "POA", "GRU", 865));
        servico.cadastrar(new CadastrarAeroviaCommand("R8", "FLN", "POA", 363));
    }

    @Test
    void aeroportoTemVagasNumeradasEIdentificaveis() {
        assertEquals(41, servico.vagasDoAeroporto("poa").size());
        assertEquals(Integer.valueOf(41), servico.vagasDoAeroporto("POA").get(40));
    }

    @Test
    void identificadorRepetidoNaoSubstituiORegistro() {
        assertThrows(RecursoDuplicadoException.class, () -> servico.cadastrar(new CadastrarAeroportoCommand("POA", "Outro", 1)));
        assertThrows(RecursoDuplicadoException.class, () -> servico.cadastrar(new CadastrarAeroviaCommand("R1", "POA", "GRU", 10)));
        assertEquals(363.0, servico.buscarAerovia("R1").getDistanciaKm(), 1e-9);
    }

    @Test
    void aeroviaExigeAeroportosExistentesNoProprioCadastro() {
        assertThrows(RecursoNaoEncontradoException.class, () -> servico.cadastrar(new CadastrarAeroviaCommand("R9", "GRU", "SDU", 340)));
        assertThrows(RegraDeNegocioException.class, () -> servico.cadastrar(new CadastrarAeroviaCommand("R9", "GRU", "GRU", 340)));
        servico.cadastrar(new CadastrarAeroportoCommand("SDU", "Santos Dumont", 20));
        assertEquals("SDU", servico.cadastrar(new CadastrarAeroviaCommand("r9", "gru", "sdu", 340)).getDestino());
    }

    @Test
    void filtraAeroviasPorOrigemEOuDestino() {
        assertEquals(2, servico.listarAerovias("POA", null).size());
        assertEquals(1, servico.listarAerovias(null, "GRU").size());
        assertEquals(1, servico.listarAerovias("fln", "poa").size());
        assertEquals(3, servico.listarAerovias(null, null).size());
    }
}
