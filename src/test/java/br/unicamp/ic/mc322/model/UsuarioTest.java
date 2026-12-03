package br.unicamp.ic.mc322.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UsuarioTest {

    @Test
    void medicoAutenticaPeloCrm() {
        Usuario medico = new Medico(null, "Ana", "ana@x.com", "123", null, null, "CRM-1", null);

        assertTrue(medico.autenticar("crm-1", "123"));
        assertFalse(medico.autenticar("ana@x.com", "123"));
    }

    @Test
    void pacienteAutenticaPeloEmail() {
        Usuario paciente = new Paciente(null, "Bia", "bia@x.com", "123", null, null, null, "000");

        assertTrue(paciente.autenticar("BIA@x.com", "123"));
        assertFalse(paciente.autenticar("bia@x.com", "errada"));
    }
}