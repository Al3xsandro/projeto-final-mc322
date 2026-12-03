package br.unicamp.ic.mc322.service;

import br.unicamp.ic.mc322.TesteComDados;
import br.unicamp.ic.mc322.exception.UsuarioNaoEncontradoException;
import br.unicamp.ic.mc322.model.Agendamento;
import br.unicamp.ic.mc322.model.HorarioDisponivel;
import br.unicamp.ic.mc322.model.Medicamento;
import br.unicamp.ic.mc322.model.Medico;
import br.unicamp.ic.mc322.model.Paciente;
import br.unicamp.ic.mc322.model.enums.OrdemMedicos;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GerenciamentoServiceTest extends TesteComDados {

    private final AuthService authService = new AuthService();
    private final AgendamentoService agendamentoService = new AgendamentoService();
    private final ReceitaService receitaService = new ReceitaService();
    private final GerenciamentoService gerenciamento = new GerenciamentoService();

    private String sufixo;
    private Paciente paciente;
    private Medico medico;

    @BeforeEach
    void prepararUsuarios() {
        sufixo = UUID.randomUUID().toString();
        paciente = novoPaciente("Paciente");
        medico = novoMedico("Medico");
    }

    @Test
    void excluirMedicoApagaAgendamentosEReceitas() {
        Agendamento agendamento = concluirComReceita(paciente, medico, 10);

        gerenciamento.excluirMedico(medico.getId());

        assertFalse(gerenciamento.listarMedicos(OrdemMedicos.NOME).stream()
                .anyMatch(r -> r.medico().getId().equals(medico.getId())));
        assertTrue(new PacienteService().listarHistorico(paciente).isEmpty());
        assertNull(receitaService.buscarPorAgendamento(agendamento.getId()));
    }

    @Test
    void excluirPacienteApagaAgendamentosEReceitas() {
        Agendamento agendamento = concluirComReceita(paciente, medico, 10);

        gerenciamento.excluirPaciente(paciente.getId());

        assertFalse(gerenciamento.listarPacientes().stream().anyMatch(p -> p.getId().equals(paciente.getId())));
        assertTrue(new AgendaService().listarHistoricoAtendimentos(medico).isEmpty());
        assertNull(receitaService.buscarPorAgendamento(agendamento.getId()));
    }

    @Test
    void excluirPreservaOsOutrosAgendamentos() {
        Paciente outro = novoPaciente("Outro");
        Agendamento doOutro = concluirComReceita(outro, medico, 11);
        concluirComReceita(paciente, medico, 10);

        gerenciamento.excluirPaciente(paciente.getId());

        assertEquals(1, new AgendaService().listarHistoricoAtendimentos(medico).size());
        assertEquals(doOutro.getId(), new AgendaService().listarHistoricoAtendimentos(medico).get(0).getId());
        assertEquals("Dipirona", receitaService.buscarPorAgendamento(doOutro.getId()).getMedicamentos().get(0).getNome());
    }

    @Test
    void excluirMedicoInexistenteLancaExcecao() {
        assertThrows(UsuarioNaoEncontradoException.class, () -> gerenciamento.excluirMedico("nao-existe"));
        assertThrows(UsuarioNaoEncontradoException.class, () -> gerenciamento.excluirPaciente("nao-existe"));
    }

    @Test
    void ordenaMedicosPorNomeEPorAtendimentosRealizados() {
        Medico ana = novoMedico("Ana");
        Medico caio = novoMedico("Caio");
        concluirComReceita(paciente, caio, 10);

        List<MedicoResumo> porNome = gerenciamento.listarMedicos(OrdemMedicos.NOME);
        List<MedicoResumo> porAtendimentos = gerenciamento.listarMedicos(OrdemMedicos.MAIS_ATENDIMENTOS);

        assertTrue(indice(porNome, ana) < indice(porNome, caio));
        assertTrue(indice(porAtendimentos, caio) < indice(porAtendimentos, ana));
        assertEquals(1, porAtendimentos.get(indice(porAtendimentos, caio)).atendimentosRealizados());
        assertEquals(0, porAtendimentos.get(indice(porAtendimentos, ana)).atendimentosRealizados());
    }

    @Test
    void listaPacientesEmOrdemAlfabetica() {
        Paciente ana = novoPaciente("Ana");
        Paciente zeca = novoPaciente("Zeca");

        List<Paciente> pacientes = gerenciamento.listarPacientes();

        assertTrue(pacientes.stream().map(Paciente::getId).toList().indexOf(ana.getId()) < pacientes.stream().map(Paciente::getId).toList().indexOf(zeca.getId()));
    }

    private Paciente novoPaciente(String nome) {
        String id = UUID.randomUUID().toString();
        authService.cadastrarPaciente(new Paciente(null, nome + " " + sufixo, "pac-" + id + "@teste.com", "senha", null, null, LocalDate.of(1990, 1, 1), "cpf-" + id));
        return authService.autenticarPaciente("pac-" + id + "@teste.com", "senha");
    }

    private Medico novoMedico(String nome) {
        String id = UUID.randomUUID().toString();
        authService.cadastrarMedico(new Medico(null, nome + " " + sufixo, "med-" + id + "@teste.com", "senha", null, null, "CRM-" + id, null));
        Medico cadastrado = authService.autenticarMedico("CRM-" + id, "senha");
        LocalDateTime amanha = LocalDateTime.now().plusDays(1);
        new AgendaService().adicionarHorarioDisponivel(cadastrado, new HorarioDisponivel(null, amanha.getDayOfWeek(), LocalTime.of(8, 0), LocalTime.of(12, 0), true));
        return cadastrado;
    }

    private Agendamento concluirComReceita(Paciente doPaciente, Medico doMedico, int hora) {
        LocalDateTime quando = LocalDateTime.now().plusDays(1).withHour(hora).withMinute(0).withSecond(0).withNano(0);
        Agendamento agendamento = agendamentoService.solicitarConsulta(doPaciente, doMedico, quando);
        agendamentoService.confirmarAgendamento(agendamento.getId());
        agendamentoService.registrarRealizacao(agendamento.getId(), List.of(new Medicamento("Dipirona", null, true)));
        return agendamento;
    }

    private static int indice(List<MedicoResumo> lista, Medico medico) {
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).medico().getId().equals(medico.getId())) {
                return i;
            }
        }
        throw new AssertionError("Médico fora da lista");
    }
}