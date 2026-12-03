package br.unicamp.ic.mc322.service;

import br.unicamp.ic.mc322.TesteComDados;
import br.unicamp.ic.mc322.model.Medico;
import br.unicamp.ic.mc322.persistence.MedicoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class DadosIniciaisTest extends TesteComDados {

    private final DadosIniciais dadosIniciais = new DadosIniciais();
    private final AuthService authService = new AuthService();

    @BeforeEach
    void apagarDados() throws IOException {
        Files.deleteIfExists(Path.of("data", "medicos.xml"));
        Files.deleteIfExists(Path.of("data", "pacientes.xml"));
        Files.deleteIfExists(Path.of("data", "agendamentos.xml"));
    }

    @Test
    void criaLoginsDeTesteQueFuncionam() {
        dadosIniciais.criarSeNecessario();

        Medico medico = authService.autenticarMedico("100001-SP", DadosIniciais.SENHA_MEDICO);
        assertFalse(medico.getAgenda().getHorariosDisponiveis().isEmpty());
        assertFalse(medico.getEspecialidades().isEmpty());
        assertNotNull(authService.autenticarPaciente(DadosIniciais.EMAIL_PACIENTE, DadosIniciais.SENHA_PACIENTE));
    }

    @Test
    void naoDuplicaSeJaExistemDados() {
        dadosIniciais.criarSeNecessario();
        dadosIniciais.criarSeNecessario();

        assertEquals(3, new MedicoRepository().carregar().size());
    }
}
