package br.com.planosdevoo.gestao.infra.adapters.out.mensageria;

/**
 * Nomes da topologia RabbitMQ do contrato "plano aprovado" (documentado em docs/contratos/mensagem-plano-aprovado.md).
 * O produtor (gestão) é dono da EXCHANGE; o consumidor (registro-aprovacoes) é dono da FILA, da ligação e da DLQ.
 */
public final class TopologiaDeMensagens {

    public static final String EXCHANGE = "planos.aprovacoes";
    public static final String ROUTING_KEY = "plano.aprovado.v1";
    public static final String TIPO = "PlanoAprovado";
    public static final int VERSAO_CONTRATO = 1;
    public static final String HEADER_VERSAO = "versao-contrato";
    public static final String HEADER_PLANO = "plano-id";

    private TopologiaDeMensagens() {
    }
}
