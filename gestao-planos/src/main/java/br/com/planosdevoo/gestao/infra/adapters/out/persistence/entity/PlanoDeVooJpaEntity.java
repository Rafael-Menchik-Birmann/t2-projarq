package br.com.planosdevoo.gestao.infra.adapters.out.persistence.entity;

import br.com.planosdevoo.gestao.domain.model.planos.SituacaoPlano;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "plano_de_voo")
public class PlanoDeVooJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "criador", nullable = false, length = 50)
    private String criador;

    @ManyToOne(optional = false)
    @JoinColumn(name = "piloto_id", nullable = false)
    private PilotoJpaEntity piloto;

    @ManyToOne(optional = false)
    @JoinColumn(name = "aeronave_prefixo", nullable = false)
    private AeronaveJpaEntity aeronave;

    @Column(name = "origem_codigo", nullable = false, length = 10)
    private String origem;

    @Column(name = "destino_codigo", nullable = false, length = 10)
    private String destino;

    @Column(name = "partida_prevista", nullable = false)
    private LocalDateTime partidaPrevista;

    @Enumerated(EnumType.STRING)
    @Column(name = "situacao", nullable = false, length = 20)
    private SituacaoPlano situacao;

    @Column(name = "aprovado_em")
    private Instant aprovadoEm;

    @Version
    @Column(name = "versao", nullable = false)
    private long versao;

    @OneToMany(mappedBy = "plano", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordem")
    private List<TrechoJpaEntity> trechos = new ArrayList<>();

    public PlanoDeVooJpaEntity() {
    }

    public void definir(String criador, PilotoJpaEntity piloto, AeronaveJpaEntity aeronave, String origem, String destino,
                        LocalDateTime partidaPrevista, SituacaoPlano situacao, Instant aprovadoEm) {
        this.criador = criador;
        this.piloto = piloto;
        this.aeronave = aeronave;
        this.origem = origem;
        this.destino = destino;
        this.partidaPrevista = partidaPrevista;
        this.situacao = situacao;
        this.aprovadoEm = aprovadoEm;
    }

    /** Substitui o percurso persistido (os trechos antigos são removidos por orphanRemoval). */
    public void substituirTrechos(List<TrechoJpaEntity> novos) {
        trechos.clear();
        for (TrechoJpaEntity trecho : novos) {
            trecho.pertencerA(this);
            trechos.add(trecho);
        }
    }

    public Long getId() {
        return id;
    }

    public String getCriador() {
        return criador;
    }

    public PilotoJpaEntity getPiloto() {
        return piloto;
    }

    public AeronaveJpaEntity getAeronave() {
        return aeronave;
    }

    public String getOrigem() {
        return origem;
    }

    public String getDestino() {
        return destino;
    }

    public LocalDateTime getPartidaPrevista() {
        return partidaPrevista;
    }

    public SituacaoPlano getSituacao() {
        return situacao;
    }

    public Instant getAprovadoEm() {
        return aprovadoEm;
    }

    public List<TrechoJpaEntity> getTrechos() {
        return trechos;
    }
}
