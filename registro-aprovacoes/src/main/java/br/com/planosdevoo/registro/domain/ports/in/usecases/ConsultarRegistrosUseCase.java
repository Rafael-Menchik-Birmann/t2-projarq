package br.com.planosdevoo.registro.domain.ports.in.usecases;

import br.com.planosdevoo.registro.domain.model.RegistroDeAprovacao;

import java.util.List;

public interface ConsultarRegistrosUseCase {

    List<RegistroDeAprovacao> listar();

    RegistroDeAprovacao doPlano(Long planoId);
}
