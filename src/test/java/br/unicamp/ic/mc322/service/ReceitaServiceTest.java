package br.unicamp.ic.mc322.service;

import br.unicamp.ic.mc322.TesteComDados;
import br.unicamp.ic.mc322.exception.AgendamentoException;
import br.unicamp.ic.mc322.model.Agendamento;
import br.unicamp.ic.mc322.model.HorarioDisponivel;
import br.unicamp.ic.mc322.model.Medicamento;
import br.unicamp.ic.mc322.model.Medico;
import br.unicamp.ic.mc322.model.Paciente;
import br.unicamp.ic.mc322.model.Receita;
import br.unicamp.ic.mc322.model.enums.StatusAgendamento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReceitaServiceTest extends TesteComDados {

    private final AuthService authService = new AuthService();
    private final AgendamentoService agendamentoService = new AgendamentoService();
    private final ReceitaService receitaService = new ReceitaService();

    private Paciente paciente;
    private Medico medico;

    @BeforeEach
    void prepararUsuarios() {
        String id = UUID.randomUUID().toString();

        authService.cadastrarPaciente(new Paciente(null, "Paciente " + id, "pac-" + id + "@teste.com", "senha", null, null, LocalDate.of(1990, 1, 1), "cpf-" + id));
        authService.cadastrarMedico(new Medico(null, "Medico " + id, "med-" + id + "@teste.com", "senha", null, null, "CRM-" + id, null));

        paciente = authService.autenticarPaciente("pac-" + id + "@teste.com", "senha");
        medico = authService.autenticarMedico("CRM-" + id, "senha");

        new AgendaService().adicionarHorarioDisponivel(medico, new HorarioDisponivel(null, amanha(10).getDayOfWeek(), LocalTime.of(8, 0), LocalTime.of(12, 0), true));
    }

    @Test
    void concluirGravaAReceitaDoAtendimento() {
        Agendamento agendamento = confirmado(10);

        agendamentoService.registrarRealizacao(agendamento.getId(), List.of(new Medicamento("Dipirona", "1 comprimido a cada 6 horas", true)));

        Receita receita = receitaService.buscarPorAgendamento(agendamento.getId());
        assertNotNull(receita);
        assertEquals(LocalDate.now(), receita.getDataEmissao());
        assertEquals(1, receita.getMedicamentos().size());
        assertEquals("Dipirona", receita.getMedicamentos().get(0).getNome());
        assertEquals("1 comprimido a cada 6 horas", receita.getMedicamentos().get(0).getInstrucoes());
        assertTrue(receita.getMedicamentos().get(0).estaDisponivelNoSus());
    }

    @Test
    void concluirSemMedicamentosNaoGravaReceita() {
        Agendamento agendamento = confirmado(10);

        agendamentoService.registrarRealizacao(agendamento.getId(), List.of());

        assertNull(receitaService.buscarPorAgendamento(agendamento.getId()));
        assertEquals(StatusAgendamento.REALIZADO, new PacienteService().listarHistorico(paciente).get(0).getStatus());
    }

    @Test
    void medicamentoSemNomeNaoConcluiOAtendimento() {
        Agendamento agendamento = confirmado(10);

        assertThrows(AgendamentoException.class, () -> agendamentoService.registrarRealizacao(agendamento.getId(),List.of(new Medicamento(" ", null, false))));

        assertTrue(agendamentoService.listarConfirmados(medico).stream().anyMatch(a -> a.getId().equals(agendamento.getId())));
    }

    @Test
    void relatorioOrdenaPorQuantidadeDeReceitas() {
        String raro = "Raro-" + UUID.randomUUID();
        String comum = "Comum-" + UUID.randomUUID();
        Agendamento primeiro = confirmado(10);
        Agendamento segundo = confirmado(11);

        agendamentoService.registrarRealizacao(primeiro.getId(), List.of( new Medicamento(raro, null, false), new Medicamento(comum, null, true)));
        agendamentoService.registrarRealizacao(segundo.getId(), List.of( new Medicamento(comum.toUpperCase(), null, true)));

        List<MedicamentoRecomendado> relatorio = receitaService.relatorioMedicamentos();
        int posicaoComum = posicao(relatorio, comum);
        int posicaoRaro = posicao(relatorio, raro);

        assertTrue(posicaoComum < posicaoRaro);
        assertEquals(2, relatorio.get(posicaoComum).quantidadeReceitas());
        assertTrue(relatorio.get(posicaoComum).disponivelSus());
        assertEquals(1, relatorio.get(posicaoRaro).quantidadeReceitas());
        assertFalse(relatorio.get(posicaoRaro).disponivelSus());
    }

    private Agendamento confirmado(int hora) {
        Agendamento agendamento = agendamentoService.solicitarConsulta(paciente, medico, amanha(hora));
        agendamentoService.confirmarAgendamento(agendamento.getId());
        return agendamento;
    }

    private static int posicao(List<MedicamentoRecomendado> relatorio, String nome) {
        for (int i = 0; i < relatorio.size(); i++) {
            if (relatorio.get(i).nome().equalsIgnoreCase(nome)) {
                return i;
            }
        }
        throw new AssertionError("Medicamento fora do relatório: " + nome);
    }

    private static LocalDateTime amanha(int hora) {
        return LocalDateTime.now().plusDays(1).withHour(hora).withMinute(0).withSecond(0).withNano(0);
    }
}