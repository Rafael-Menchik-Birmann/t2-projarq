package br.com.planosdevoo.registro.infra.adapters.in.mensageria;

/** Nomes da topologia RabbitMQ (contrato em docs/contratos/mensagem-plano-aprovado.md). */
public final class TopologiaDoRegistro {

    public static final String EXCHANGE = "planos.aprovacoes";
    public static final String ROUTING_KEY = "plano.aprovado.v1";
    public static final String FILA = "registro.aprovacoes";
    public static final String DLX = "planos.aprovacoes.dlx";
    public static final String DLQ = "registro.aprovacoes.dlq";

    private TopologiaDoRegistro() {
    }
}
