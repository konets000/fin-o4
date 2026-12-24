package cl.empresa.gestion.validacion;

import cl.empresa.gestion.excepciones.DatoInvalidoException;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ValidadorFechaTest {
    @Test
    void aceptaFechaConFormatoExigido() {
        assertEquals(LocalDate.of(2026, 12, 24), ValidadorFecha.parsear("24-12-2026"));
    }

    @Test
    void aceptaDiaBisiestoReal() {
        assertEquals(LocalDate.of(2024, 2, 29), ValidadorFecha.parsear("29-02-2024"));
    }

    @Test
    void rechazaFechaInexistenteYFormatoDiferente() {
        assertThrows(DatoInvalidoException.class, () -> ValidadorFecha.parsear("31-04-2026"));
        assertThrows(DatoInvalidoException.class, () -> ValidadorFecha.parsear("13/12/2026"));
        assertThrows(DatoInvalidoException.class, () -> ValidadorFecha.parsear("29-02-2025"));
    }
}
