package br.unicamp.ic.mc322.service;

import java.util.ArrayList;
import java.util.List;

import br.unicamp.ic.mc322.model.Medico;
import br.unicamp.ic.mc322.persistence.MedicoRepository;
import br.unicamp.ic.mc322.strategy.BuscaStrategy;

public class BuscaService {

    private final MedicoRepository medicoRepository = new MedicoRepository();

    public BuscaService() {
    }

    public List<Medico> buscar(BuscaStrategy estrategia) {
        List<Medico> resultado = new ArrayList<>();
        for (Medico medico : medicoRepository.carregar()) {
            if (estrategia.corresponde(medico)) {
                resultado.add(medico);
            }
        }
        return resultado;
    }
}