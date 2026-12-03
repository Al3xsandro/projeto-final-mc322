package br.unicamp.ic.mc322.service;

import br.unicamp.ic.mc322.model.Especialidade;
import br.unicamp.ic.mc322.model.Exame;
import br.unicamp.ic.mc322.model.HorarioDisponivel;
import br.unicamp.ic.mc322.model.Medico;
import br.unicamp.ic.mc322.model.Paciente;
import br.unicamp.ic.mc322.persistence.MedicoRepository;
import br.unicamp.ic.mc322.persistence.PacienteRepository;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Cadastra médicos e um paciente de exemplo quando o sistema ainda não tem nenhum usuário,
 * para que seja possível testá-lo logo na primeira execução. Os dados são fictícios.
 */
public class DadosIniciais {

    public static final String SENHA_MEDICO = "medico123";
    public static final String SENHA_PACIENTE = "paciente123";
    public static final String EMAIL_PACIENTE = "paciente@medagenda.test";

    private final AuthService authService = new AuthService();
    private final AgendaService agendaService = new AgendaService();
    private final MedicoRepository medicoRepository = new MedicoRepository();
    private final PacienteRepository pacienteRepository = new PacienteRepository();

    public DadosIniciais() {
    }

    public void criarSeNecessario() {
        if (!medicoRepository.carregar().isEmpty() || !pacienteRepository.carregar().isEmpty()) {
            return;
        }

        Medico helena = new Medico(null, "Helena Duarte", "helena.duarte@medagenda.test", SENHA_MEDICO,
                "(19) 90000-0001", null, "100001-SP",
                "Cardiologista com 15 anos de experiência em prevenção de doenças cardiovasculares "
                        + "e acompanhamento de pacientes hipertensos.");
        helena.getEspecialidades().add(new Especialidade(null, "Cardiologia", "Coração e sistema circulatório"));
        helena.getExamesOferecidos().add(new Exame(null, "Eletrocardiograma", "Atividade elétrica do coração"));
        helena.getExamesOferecidos().add(new Exame(null, "Ecocardiograma", "Ultrassom do coração"));
        authService.cadastrarMedico(helena);
        adicionarHorario(helena, DayOfWeek.MONDAY, 8, 12);
        adicionarHorario(helena, DayOfWeek.WEDNESDAY, 8, 12);

        Medico rafael = new Medico(null, "Rafael Moreira", "rafael.moreira@medagenda.test", SENHA_MEDICO,
                "(19) 90000-0002", null, "100002-SP",
                "Pediatra dedicado ao acompanhamento do crescimento e do desenvolvimento infantil, "
                        + "da primeira consulta à adolescência.");
        rafael.getEspecialidades().add(new Especialidade(null, "Pediatria", "Saúde de crianças e adolescentes"));
        rafael.getExamesOferecidos().add(new Exame(null, "Hemograma", "Exame de sangue completo"));
        authService.cadastrarMedico(rafael);
        adicionarHorario(rafael, DayOfWeek.TUESDAY, 13, 17);
        adicionarHorario(rafael, DayOfWeek.THURSDAY, 13, 17);

        Medico camila = new Medico(null, "Camila Nogueira", "camila.nogueira@medagenda.test", SENHA_MEDICO,
                "(19) 90000-0003", null, "100003-SP",
                "Dermatologista com atuação no diagnóstico precoce de câncer de pele "
                        + "e no tratamento de doenças crônicas da pele.");
        camila.getEspecialidades().add(new Especialidade(null, "Dermatologia", "Pele, cabelos e unhas"));
        camila.getExamesOferecidos().add(new Exame(null, "Dermatoscopia", "Avaliação de pintas e manchas"));
        authService.cadastrarMedico(camila);
        adicionarHorario(camila, DayOfWeek.MONDAY, 14, 18);
        adicionarHorario(camila, DayOfWeek.FRIDAY, 8, 12);

        authService.cadastrarPaciente(new Paciente(null, "Paciente de Teste", EMAIL_PACIENTE, SENHA_PACIENTE,
                "(19) 90000-0100", null, LocalDate.of(1995, 5, 20), "000.000.000-00"));
    }

    private void adicionarHorario(Medico medico, DayOfWeek dia, int horaInicio, int horaFim) {
        agendaService.adicionarHorarioDisponivel(medico, new HorarioDisponivel(
                null, dia, LocalTime.of(horaInicio, 0), LocalTime.of(horaFim, 0), true));
    }
}
