package br.com.planosdevoo.dominio.rede;

import java.util.List;
import java.util.Optional;

/**
 * Porta de persistência da rede aérea (aeroportos, vagas e aerovias).
 * Definida no domínio e implementada na camada de persistência.
 */
public interface RepositorioRede {

    List<Aeroporto> aeroportos();

    Optional<Aeroporto> aeroporto(String codigo);

    boolean existeAeroporto(String codigo);

    Aeroporto salvar(Aeroporto aeroporto);

    List<Aerovia> aerovias();

    Optional<Aerovia> aerovia(String id);

    boolean existeAerovia(String id);

    Aerovia salvar(Aerovia aerovia);

    Optional<Vaga> vaga(String codigoAeroporto, int numero);

    List<Vaga> vagasDe(String codigoAeroporto);
}
