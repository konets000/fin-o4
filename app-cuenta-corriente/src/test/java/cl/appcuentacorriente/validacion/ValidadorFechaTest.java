package cl.appcuentacorriente.validacion;

import cl.appcuentacorriente.excepciones.FechaInvalidaException;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ValidadorFechaTest {

    @Test
    void aceptaUnaFechaValida() {
        assertEquals(LocalDate.of(2026, 12, 13), ValidadorFecha.parsearFecha("13/12/2026"));
    }

    @Test
    void aceptaElDiaBisiestoDeUnAnioBisiesto() {
        assertEquals(LocalDate.of(2024, 2, 29), ValidadorFecha.parsearFecha("29/02/2024"));
    }

    @Test
    void rechazaFechasInexistentesYFormatosIncorrectos() {
        assertThrows(FechaInvalidaException.class, () -> ValidadorFecha.parsearFecha("31/04/2026"));
        assertThrows(FechaInvalidaException.class, () -> ValidadorFecha.parsearFecha("29/02/2025"));
        assertThrows(FechaInvalidaException.class, () -> ValidadorFecha.parsearFecha("13-12-2026"));
    }

    @Test
    void rechazaEntradasNulasOVacias() {
        assertThrows(FechaInvalidaException.class, () -> ValidadorFecha.parsearFecha(null));
        assertThrows(FechaInvalidaException.class, () -> ValidadorFecha.parsearFecha("  "));
    }
}
