package br.unicamp.ic.mc322.service;

import br.unicamp.ic.mc322.model.Agendamento;
import br.unicamp.ic.mc322.model.Medico;
import br.unicamp.ic.mc322.model.Paciente;
import br.unicamp.ic.mc322.model.enums.OrdemMedicos;
import br.unicamp.ic.mc322.model.enums.StatusAgendamento;
import br.unicamp.ic.mc322.persistence.AgendamentoRepository;
import br.unicamp.ic.mc322.persistence.MedicoRepository;
import br.unicamp.ic.mc322.persistence.PacienteRepository;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class GerenciamentoService {

    private static final Collator ALFABETICA = Collator.getInstance(Locale.of("pt", "BR"));

    private final MedicoRepository medicoRepository = new MedicoRepository();
    private final PacienteRepository pacienteRepository = new PacienteRepository();
    private final AgendamentoRepository agendamentoRepository = new AgendamentoRepository();
    private final MedicoService medicoService = new MedicoService();
    private final PacienteService pacienteService = new PacienteService();
    private final ReceitaService receitaService = new ReceitaService();

    public GerenciamentoService() {
    }

    public List<MedicoResumo> listarMedicos(OrdemMedicos ordem) {
        List<Medico> medicos = medicoRepository.carregar();
        List<Paciente> pacientes = pacienteRepository.carregar();

        Map<String, Integer> realizados = new HashMap<>();
        for (Agendamento agendamento : agendamentoRepository.carregar(medicos, pacientes)) {
            if (agendamento.getStatus() == StatusAgendamento.REALIZADO) {
                realizados.merge(agendamento.getMedico().getId(), 1, Integer::sum);
            }
        }

        List<MedicoResumo> resumos = new ArrayList<>();
        for (Medico medico : medicos) {
            resumos.add(new MedicoResumo(medico, realizados.getOrDefault(medico.getId(), 0)));
        }

        Comparator<MedicoResumo> porNome = Comparator.comparing(r -> nome(r.medico().getNome()), ALFABETICA);
        if (ordem == OrdemMedicos.MAIS_ATENDIMENTOS) {
            resumos.sort(Comparator.comparingInt(MedicoResumo::atendimentosRealizados).reversed().thenComparing(porNome));
        } else {
            resumos.sort(porNome);
        }
        return resumos;
    }

    public List<Paciente> listarPacientes() {
        List<Paciente> pacientes = pacienteRepository.carregar();
        pacientes.sort(Comparator.comparing(p -> nome(p.getNome()), ALFABETICA));
        return pacientes;
    }

    public List<MedicamentoRecomendado> relatorioMedicamentos() {
        return receitaService.relatorioMedicamentos();
    }

    public void excluirMedico(String id) {
        medicoService.excluir(id);
    }

    public void excluirPaciente(String id) {
        pacienteService.excluir(id);
    }

    private static String nome(String valor) {
        return valor == null ? "" : valor;
    }
}