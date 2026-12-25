package cl.empresa.gestion.validacion;

import cl.empresa.gestion.excepciones.DatoInvalidoException;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ValidadorFechaTest {
    private static final LocalDate FECHA_REFERENCIA = LocalDate.of(2026, 12, 24);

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

    @Test
    void validaQueElNacimientoNoSeaPosteriorALaFechaDeReferencia() {
        assertDoesNotThrow(() -> ValidadorFecha.validarFechaNacimiento(
                LocalDate.of(1990, 1, 1), FECHA_REFERENCIA
        ));
        assertThrows(DatoInvalidoException.class, () -> ValidadorFecha.validarFechaNacimiento(
                LocalDate.of(2030, 1, 1), FECHA_REFERENCIA
        ));
    }

    @Test
    void validaQueElIngresoNoSeaFuturoNiAnteriorAlNacimiento() {
        LocalDate nacimiento = LocalDate.of(1990, 1, 1);

        assertDoesNotThrow(() -> ValidadorFecha.validarFechaIngreso(
                LocalDate.of(2020, 1, 1), nacimiento, FECHA_REFERENCIA
        ));
        assertThrows(DatoInvalidoException.class, () -> ValidadorFecha.validarFechaIngreso(
                LocalDate.of(2030, 1, 1), nacimiento, FECHA_REFERENCIA
        ));
        assertThrows(DatoInvalidoException.class, () -> ValidadorFecha.validarFechaIngreso(
                LocalDate.of(1980, 1, 1), nacimiento, FECHA_REFERENCIA
        ));
    }
}