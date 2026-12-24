package cl.empresa.gestion.validacion;

import cl.empresa.gestion.excepciones.DatoInvalidoException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ValidadorRutTest {
    @Test
    void formateaElRutAutomaticamente() {
        assertEquals("12.345.678-5", ValidadorRut.formatear("123456785"));
        assertEquals("12.345.678-5", ValidadorRut.formatear("12.345.678-5"));
    }

    @Test
    void aceptaDigitoVerificadorK() {
        assertEquals("1.000.005-K", ValidadorRut.formatear("1000005K"));
    }

    @Test
    void rechazaRutConDigitoVerificadorIncorrecto() {
        assertThrows(DatoInvalidoException.class, () -> ValidadorRut.normalizar("123456786"));
    }

    @Test
    void rechazaRutIncompleto() {
        assertThrows(DatoInvalidoException.class, () -> ValidadorRut.normalizar("12345"));
    }
}
