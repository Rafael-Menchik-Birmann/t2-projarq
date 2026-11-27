package br.com.planosdevoo.gestao.infra.adapters.out.persistence.mapper;

import br.com.planosdevoo.gestao.domain.model.planos.PassagemAeroporto;
import br.com.planosdevoo.gestao.domain.model.planos.PlanoDeVoo;
import br.com.planosdevoo.gestao.domain.model.planos.Pouso;
import br.com.planosdevoo.gestao.domain.model.planos.Sobrevoo;
import br.com.planosdevoo.gestao.domain.model.planos.Trecho;
import br.com.planosdevoo.gestao.domain.model.rede.Altitude;
import br.com.planosdevoo.gestao.domain.model.rede.DadosDaAerovia;
import br.com.planosdevoo.gestao.domain.model.rede.VagaRef;
import br.com.planosdevoo.gestao.infra.adapters.out.persistence.entity.AeronaveJpaEntity;
import br.com.planosdevoo.gestao.infra.adapters.out.persistence.entity.PassagemAeroportoJpaEntity;
import br.com.planosdevoo.gestao.infra.adapters.out.persistence.entity.PilotoJpaEntity;
import br.com.planosdevoo.gestao.infra.adapters.out.persistence.entity.PlanoDeVooJpaEntity;
import br.com.planosdevoo.gestao.infra.adapters.out.persistence.entity.TrechoJpaEntity;

import java.util.List;

/** Domínio (agregado PlanoDeVoo) ↔ entidades JPA (plano_de_voo, trecho, passagem_aeroporto). */
public final class PlanoMapper {

    private PlanoMapper() {
    }

    public static PlanoDeVoo paraDominio(PlanoDeVooJpaEntity e) {
        List<Trecho> trechos = e.getTrechos().stream().map(PlanoMapper::trecho).toList();
        return PlanoDeVoo.reconstituir(e.getId(), e.getCriador(), FrotaMapper.paraDominio(e.getPiloto()),
                FrotaMapper.paraDominio(e.getAeronave()), e.getOrigem(), e.getDestino(), e.getPartidaPrevista(),
                e.getSituacao(), e.getAprovadoEm(), trechos);
    }

    /** Copia o estado do agregado para a entidade (nova ou já gerenciada). */
    public static void copiar(PlanoDeVoo plano, PlanoDeVooJpaEntity e, PilotoJpaEntity piloto, AeronaveJpaEntity aeronave) {
        e.definir(plano.getCriador(), piloto, aeronave, plano.getOrigem(), plano.getDestino(), plano.getPartidaPrevista(),
                plano.getSituacao(), plano.getAprovadoEm());
        e.substituirTrechos(plano.getPercurso().stream().map(PlanoMapper::trecho).toList());
    }

    private static Trecho trecho(TrechoJpaEntity t) {
        DadosDaAerovia aerovia = new DadosDaAerovia(t.getAeroviaId(), t.getAeroviaOrigem(), t.getAeroviaDestino(), t.getDistanciaKm());
        PassagemAeroportoJpaEntity p = t.getPassagem();
        PassagemAeroporto passagem = Pouso.TIPO.equals(p.getTipo())
                ? new Pouso(new VagaRef(p.getVagaAeroporto(), p.getVagaNumero()), p.getPermanenciaMin())
                : new Sobrevoo();
        return new Trecho(aerovia, Altitude.de(t.getAltitudePes()), t.getEntradaPrevista(), passagem);
    }

    private static TrechoJpaEntity trecho(Trecho t) {
        PassagemAeroportoJpaEntity passagem = t.getAoChegar() instanceof Pouso pouso
                ? new PassagemAeroportoJpaEntity(Pouso.TIPO, pouso.permanenciaMin(), pouso.vaga().aeroporto(), pouso.vaga().numero())
                : new PassagemAeroportoJpaEntity(Sobrevoo.TIPO, null, null, null);
        return new TrechoJpaEntity(t.getOrdem(), t.getAerovia().id(), t.getAerovia().origem(), t.getAerovia().destino(),
                t.getAerovia().distanciaKm(), t.getAltitude().pes(), t.getEntradaPrevista(), t.getChegada(), passagem);
    }
}
