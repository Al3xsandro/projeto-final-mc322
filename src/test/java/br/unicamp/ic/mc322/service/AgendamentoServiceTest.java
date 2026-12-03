package br.unicamp.ic.mc322.service;

import br.unicamp.ic.mc322.TesteComDados;
import br.unicamp.ic.mc322.exception.AgendamentoException;
import br.unicamp.ic.mc322.exception.CancelamentoForaDoPrazoException;
import br.unicamp.ic.mc322.exception.HorarioIndisponivelException;
import br.unicamp.ic.mc322.model.Agendamento;
import br.unicamp.ic.mc322.model.HorarioDisponivel;
import br.unicamp.ic.mc322.model.Exame;
import br.unicamp.ic.mc322.model.Medico;
import br.unicamp.ic.mc322.model.Paciente;
import br.unicamp.ic.mc322.model.enums.StatusAgendamento;
import br.unicamp.ic.mc322.model.enums.TipoAgendamento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalTime;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.function.Executable;

class AgendamentoServiceTest extends TesteComDados {

    private final AuthService authService = new AuthService();
    private final AgendamentoService agendamentoService = new AgendamentoService();

    private Paciente paciente;
    private Medico medico;

    @BeforeEach
    void prepararUsuarios() {
        String id = UUID.randomUUID().toString();

        Paciente novoPaciente = new Paciente(null, "Paciente " + id, "pac-" + id + "@teste.com",
                "senha", null, null, LocalDate.of(1990, 1, 1), "cpf-" + id);
        Medico novoMedico = new Medico(null, "Medico " + id, "med-" + id + "@teste.com",
                "senha", null, null, "CRM-" + id, null);

        authService.cadastrarPaciente(novoPaciente);
        authService.cadastrarMedico(novoMedico);

        paciente = authService.autenticarPaciente(novoPaciente.getEmail(), "senha");
        medico = authService.autenticarMedico(novoMedico.getCrm(), "senha");

        // Suponho que o médico precisa atender amanhã, para isso já deixo a agenda disponível
        new AgendaService().adicionarHorarioDisponivel(medico, new HorarioDisponivel(null, amanha().getDayOfWeek(), LocalTime.of(8, 0), LocalTime.of(12,0), true));
    }

    @Test
    void solicitaConsultaEPendenteParaOMedico() {
        Agendamento agendamento = agendamentoService.solicitarConsulta(paciente, medico, amanha());

        assertEquals(StatusAgendamento.SOLICITADO, agendamento.getStatus());
        assertTrue(contem(agendamentoService.listarSolicitacoesPendentes(medico), agendamento));
        assertTrue(contem(agendamentoService.listarProximosAgendamentos(paciente), agendamento));
    }

    @Test
    void confirmaAgendamento() {
        Agendamento agendamento = agendamentoService.solicitarConsulta(paciente, medico, amanha());

        agendamentoService.confirmarAgendamento(agendamento.getId());

        Agendamento confirmado = buscar(agendamentoService.listarProximosAgendamentos(paciente), agendamento);
        assertEquals(StatusAgendamento.CONFIRMADO, confirmado.getStatus());
        assertFalse(contem(agendamentoService.listarSolicitacoesPendentes(medico), agendamento));
    }

    @Test
    void cancelaAgendamentoPeloPaciente() {
        Agendamento agendamento = agendamentoService.solicitarConsulta(paciente, medico, amanha().plusWeeks(1));

        agendamentoService.cancelarPeloPaciente(agendamento.getId());

        assertFalse(contem(agendamentoService.listarProximosAgendamentos(paciente), agendamento));
    }

    @Test
    void solicitaExameComDadosDoExame() {
        Exame exame = new Exame("exame-" + UUID.randomUUID(), "Hemograma", "Exame de sangue");

        Agendamento agendamento = agendamentoService.solicitarExame(paciente, medico, exame, amanha());

        assertEquals(TipoAgendamento.EXAME, agendamento.getTipo());
        Agendamento salvo = buscar(agendamentoService.listarSolicitacoesPendentes(medico), agendamento);
        assertNotNull(salvo.getExame());
        assertEquals("Hemograma", salvo.getExame().getNome());
    }

        @Test
    void rejeitaHorarioJaOcupado() {
        agendamentoService.solicitarConsulta(paciente, medico, amanha());

        Executable marcarDeNovoNoMesmoHorario =
                () -> agendamentoService.solicitarConsulta(paciente, medico, amanha());

        assertThrows(HorarioIndisponivelException.class, marcarDeNovoNoMesmoHorario);
    }

    @Test
    void rejeitaHorarioForaDaAgenda() {
        LocalDateTime noite = amanha().withHour(22);

        Executable marcarAsDezDaNoite =
                () -> agendamentoService.solicitarConsulta(paciente, medico, noite);

        assertThrows(HorarioIndisponivelException.class, marcarAsDezDaNoite);
    }

    @Test
    void naoCancelaPeloPacienteComMenosDe24Horas() {
        LocalDateTime hoje = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0).plusHours(1);
        new AgendaService().adicionarHorarioDisponivel(medico, new HorarioDisponivel(
                null, hoje.getDayOfWeek(), hoje.toLocalTime(), hoje.toLocalTime().plusMinutes(30), true));
        Agendamento agendamento = agendamentoService.solicitarConsulta(paciente, medico, hoje);

        assertThrows(CancelamentoForaDoPrazoException.class,
                () -> agendamentoService.cancelarPeloPaciente(agendamento.getId()));
    }

    @Test
    void registraRealizacaoDeAgendamentoConfirmado() {
        Agendamento agendamento = agendamentoService.solicitarConsulta(paciente, medico, amanha());
        agendamentoService.confirmarAgendamento(agendamento.getId());

        agendamentoService.registrarRealizacao(agendamento.getId());

        assertFalse(contem(agendamentoService.listarAgendamentosConfirmados(medico), agendamento));
        assertFalse(contem(agendamentoService.listarProximosAgendamentos(paciente), agendamento));
    }
    
    @Test
    void rejeitaAgendamentoSemData() {
        assertThrows(AgendamentoException.class,
                () -> agendamentoService.solicitarConsulta(paciente, medico, null));
    }

    private static LocalDateTime amanha() {
        return LocalDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0);
    }

    private static boolean contem(java.util.List<Agendamento> agendamentos, Agendamento alvo) {
        return agendamentos.stream().anyMatch(a -> a.getId().equals(alvo.getId()));
    }

    private static Agendamento buscar(java.util.List<Agendamento> agendamentos, Agendamento alvo) {
        return agendamentos.stream()
                .filter(a -> a.getId().equals(alvo.getId()))
                .findFirst()
                .orElseThrow();
    }
}
