package br.com.planosdevoo.gestao.infra.adapters.out.mensageria;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface OutboxAprovacaoSpringDataRepository extends JpaRepository<OutboxAprovacaoJpaEntity, Long> {

    /** Registra a intenção de envio; se o evento já foi registrado (mesmo id), não faz nada (idempotente). */
    @Modifying
    @Transactional
    @Query(value = """
            INSERT INTO outbox_aprovacao (evento_id, plano_id, versao_contrato, tipo, payload, estado,
                                          tentativas, reenvios, registrada_em, proxima_tentativa_em)
            VALUES (CAST(:eventoId AS uuid), :planoId, :versao, :tipo, :payload, 'PENDENTE', 0, 0, now(), now())
            ON CONFLICT (evento_id) DO NOTHING
            """, nativeQuery = true)
    int registrarSeAusente(@Param("eventoId") String eventoId, @Param("planoId") Long planoId,
                           @Param("versao") int versao, @Param("tipo") String tipo, @Param("payload") String payload);

    /**
     * Volta a linha para PENDENTE (mesmo eventoId). {@code publicada_em} é limpo porque a restrição
     * {@code ck_outbox_publicada} exige que ele só esteja preenchido em PUBLICADA; o retransmissor o preenche
     * de novo quando o broker confirmar o novo envio.
     */
    @Modifying
    @Transactional
    @Query(value = """
            UPDATE outbox_aprovacao SET estado = 'PENDENTE', publicada_em = NULL, proxima_tentativa_em = now(),
                                        reenvios = reenvios + 1
            WHERE evento_id = CAST(:eventoId AS uuid)
            """, nativeQuery = true)
    int solicitarReenvio(@Param("eventoId") String eventoId);

    /**
     * Próximas mensagens a enviar. FOR UPDATE SKIP LOCKED: com mais de uma instância da gestão, cada linha
     * é tratada por uma só instância de cada vez.
     */
    @Query(value = """
            SELECT * FROM outbox_aprovacao
            WHERE estado = 'PENDENTE' AND proxima_tentativa_em <= now()
            ORDER BY id
            LIMIT :limite
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<OutboxAprovacaoJpaEntity> pendentesParaEnvio(@Param("limite") int limite);

    List<OutboxAprovacaoJpaEntity> findAllByOrderByIdAsc();
}
