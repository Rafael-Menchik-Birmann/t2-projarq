package br.com.planosdevoo.gestao.domain.ports.in.usecases.planos;

/** SOBREVOO: sem vaga e sem permanência. POUSO: número da vaga no aeroporto de destino + permanência em minutos. */
public record AoChegarCommand(TipoPassagem tipo, Integer vaga, Integer permanenciaMin) {
}
