package br.com.planosdevoo.aplicacao;

import br.com.planosdevoo.aplicacao.dto.AeronaveDTO;
import br.com.planosdevoo.aplicacao.dto.Conversor;
import br.com.planosdevoo.aplicacao.dto.NovaAeronaveDTO;
import br.com.planosdevoo.aplicacao.dto.NovoPilotoDTO;
import br.com.planosdevoo.aplicacao.dto.PilotoDTO;
import br.com.planosdevoo.dominio.frota.Aeronave;
import br.com.planosdevoo.dominio.frota.Piloto;
import br.com.planosdevoo.dominio.frota.RepositorioFrota;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Casos de uso de frota: consulta e cadastro de pilotos e aeronaves. */
@Service
@Transactional(readOnly = true)
public class ServicoFrota {

    private final RepositorioFrota frota;

    public ServicoFrota(RepositorioFrota frota) {
        this.frota = frota;
    }

    public List<PilotoDTO> listarPilotos() {
        return frota.pilotos().stream().map(Conversor::piloto).toList();
    }

    public PilotoDTO buscarPiloto(Long id) {
        return Conversor.piloto(piloto(id));
    }

    @Transactional
    public PilotoDTO cadastrarPiloto(NovoPilotoDTO dados) {
        return Conversor.piloto(frota.salvar(new Piloto(dados.nome())));
    }

    public List<AeronaveDTO> listarAeronaves() {
        return frota.aeronaves().stream().map(Conversor::aeronave).toList();
    }

    public AeronaveDTO buscarAeronave(String prefixo) {
        return Conversor.aeronave(aeronave(prefixo));
    }

    @Transactional
    public AeronaveDTO cadastrarAeronave(NovaAeronaveDTO dados) {
        Aeronave nova = dados.criar();
        if (frota.existeAeronave(nova.getPrefixo())) {
            throw new RecursoDuplicadoException("Já existe aeronave com o prefixo " + nova.getPrefixo() + ".");
        }
        return Conversor.aeronave(frota.salvar(nova));
    }

    // ---- auxiliares

    private Piloto piloto(Long id) {
        return frota.piloto(id).orElseThrow(() -> new RecursoNaoEncontradoException("Piloto " + id + " não encontrado."));
    }

    private Aeronave aeronave(String prefixo) {
        return frota.aeronave(prefixo)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeronave " + prefixo + " não encontrada."));
    }
}
