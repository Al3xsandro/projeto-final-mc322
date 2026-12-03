package br.unicamp.ic.mc322.persistence;

import br.unicamp.ic.mc322.TesteComDados;
import br.unicamp.ic.mc322.exception.PersistenciaException;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertThrows;

class MedicoRepositoryTest extends TesteComDados {

    @Test
    void arquivoCorrompidoGeraPersistenciaException() throws IOException {
        Path arquivo = Path.of("data", "medicos.xml");
        Files.createDirectories(arquivo.getParent());
        Files.writeString(arquivo, "isto não é XML");

        assertThrows(PersistenciaException.class, () -> new MedicoRepository().carregar());
    }

    @Test
    void diaDaSemanaInvalidoGeraPersistenciaException() throws IOException {
        Path arquivo = Path.of("data", "medicos.xml");
        Files.createDirectories(arquivo.getParent());
        Files.writeString(arquivo, "<medicos><medico><agenda><horarios><horario>"
                + "<diaDaSemana>SEGUNDA</diaDaSemana>"
                + "</horario></horarios></agenda></medico></medicos>");

        assertThrows(PersistenciaException.class, () -> new MedicoRepository().carregar());
    }
}