package cl.empresa.gestion.servicio;

import cl.empresa.gestion.excepciones.ColaboradorDuplicadoException;
import cl.empresa.gestion.excepciones.ColaboradorNoEncontradoException;
import cl.empresa.gestion.modelo.Colaborador;
import cl.empresa.gestion.modelo.Genero;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EmpresaTest {
    private Colaborador crearColaborador() {
        return new Colaborador(
                "123456785", "Ana", "Soto", "Pérez", Genero.FEMENINO,
                LocalDate.of(1990, 1, 1), LocalDate.of(2020, 1, 1),
                "Analista", "Tecnología", 1_000_000
        );
    }

    @Test
    void registrarBuscarYDesactivarConservaElRegistro() {
        Empresa empresa = new Empresa();
        empresa.registrar(crearColaborador());

        assertEquals(1, empresa.getColaboradoresActivos().size());
        empresa.desactivar("12.345.678-5");

        assertTrue(empresa.getColaboradoresActivos().isEmpty());
        assertEquals(1, empresa.getColaboradoresInactivos().size());
        assertFalse(empresa.buscar("123456785").isActivo());
        assertEquals(1, empresa.getCantidadTotal());
    }

    @Test
    void noPermiteRegistrarDosVecesElMismoRut() {
        Empresa empresa = new Empresa();
        empresa.registrar(crearColaborador());
        assertThrows(ColaboradorDuplicadoException.class, () -> empresa.registrar(crearColaborador()));
    }

    @Test
    void buscarRutInexistenteInformaElProblema() {
        Empresa empresa = new Empresa();
        assertThrows(ColaboradorNoEncontradoException.class, () -> empresa.buscar("123456785"));
    }
}
