package br.com.planosdevoo.gestao.domain.ports.in.usecases.frota;

import br.com.planosdevoo.gestao.domain.model.frota.Aeronave;
import br.com.planosdevoo.gestao.domain.model.frota.AeronaveCarga;
import br.com.planosdevoo.gestao.domain.model.frota.AeronaveParticular;
import br.com.planosdevoo.gestao.domain.model.frota.AeronavePassageiros;

/**
 * Dados para cadastrar uma aeronave; cada categoria é um tipo de comando que sabe criar a
 * aeronave correspondente (Factory Method). Nova categoria = novo tipo aqui + nova subclasse.
 */
public sealed interface CadastrarAeronaveCommand {

    Aeronave criar();

    record Particular(String prefixo, double velocidadeCruzeiroKmh, double autonomiaKm, String empresaManutencao)
            implements CadastrarAeronaveCommand {
        @Override
        public Aeronave criar() {
            return new AeronaveParticular(prefixo, velocidadeCruzeiroKmh, autonomiaKm, empresaManutencao);
        }
    }

    record Passageiros(String prefixo, double velocidadeCruzeiroKmh, double autonomiaKm, String companhiaAerea,
                       int capacidadePassageiros) implements CadastrarAeronaveCommand {
        @Override
        public Aeronave criar() {
            return new AeronavePassageiros(prefixo, velocidadeCruzeiroKmh, autonomiaKm, companhiaAerea, capacidadePassageiros);
        }
    }

    record Carga(String prefixo, double velocidadeCruzeiroKmh, double autonomiaKm, String companhiaAerea,
                 double capacidadeCargaToneladas) implements CadastrarAeronaveCommand {
        @Override
        public Aeronave criar() {
            return new AeronaveCarga(prefixo, velocidadeCruzeiroKmh, autonomiaKm, companhiaAerea, capacidadeCargaToneladas);
        }
    }
}
