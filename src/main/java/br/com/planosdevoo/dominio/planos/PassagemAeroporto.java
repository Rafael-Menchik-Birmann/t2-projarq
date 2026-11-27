package br.com.planosdevoo.dominio.planos;

import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

import java.time.Duration;

/** O que ocorre ao chegar ao aeroporto de destino de um trecho: sobrevoo ou pouso. */
@Entity
@Table(name = "passagem_aeroporto")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo", discriminatorType = DiscriminatorType.STRING, length = 20)
public abstract class PassagemAeroporto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    protected PassagemAeroporto() {
    }

    /** Verdadeiro se a aeronave é reabastecida antes de prosseguir (reinicia o controle de autonomia). */
    public abstract boolean reabastece();

    /** Tempo em solo antes de entrar na próxima aerovia. */
    public abstract Duration tempoEmSolo();

    /** SOBREVOO ou POUSO. */
    public abstract String tipo();

    public Long getId() {
        return id;
    }
}
