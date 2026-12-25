package cl.empresa.gestion.validacion;

import cl.empresa.gestion.excepciones.DatoInvalidoException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

/** Analiza fechas reales y centraliza las reglas temporales del colaborador. */
public final class ValidadorFecha {
    private static final DateTimeFormatter FORMATO = DateTimeFormatter
            .ofPattern("dd-MM-uuuu", Locale.ROOT)
            .withResolverStyle(ResolverStyle.STRICT);

    private ValidadorFecha() {
    }

    public static LocalDate parsear(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new DatoInvalidoException("La fecha es obligatoria.");
        }
        try {
            return LocalDate.parse(texto.trim(), FORMATO);
        } catch (DateTimeParseException excepcion) {
            throw new DatoInvalidoException(
                    "Fecha inválida. Utilice DD-MM-YYYY y una fecha del calendario real.",
                    excepcion
            );
        }
    }

    /** Rechaza una fecha de nacimiento posterior a la fecha de referencia. */
    public static void validarFechaNacimiento(LocalDate fechaNacimiento, LocalDate fechaReferencia) {
        if (fechaNacimiento == null) {
            throw new DatoInvalidoException("La fecha de nacimiento es obligatoria.");
        }
        if (fechaReferencia == null) {
            throw new IllegalArgumentException("La fecha de referencia es obligatoria.");
        }
        if (fechaNacimiento.isAfter(fechaReferencia)) {
            throw new DatoInvalidoException("La fecha de nacimiento no puede estar en el futuro.");
        }
    }

    /**
     * Rechaza fechas de ingreso futuras o anteriores al nacimiento.
     * La misma regla es utilizada por la interfaz y el modelo.
     */
    public static void validarFechaIngreso(
            LocalDate fechaIngreso,
            LocalDate fechaNacimiento,
            LocalDate fechaReferencia
    ) {
        if (fechaIngreso == null) {
            throw new DatoInvalidoException("La fecha de ingreso es obligatoria.");
        }
        if (fechaNacimiento == null) {
            throw new DatoInvalidoException("La fecha de nacimiento es obligatoria.");
        }
        if (fechaReferencia == null) {
            throw new IllegalArgumentException("La fecha de referencia es obligatoria.");
        }
        if (fechaIngreso.isAfter(fechaReferencia)) {
            throw new DatoInvalidoException("La fecha de ingreso no puede estar en el futuro.");
        }
        if (fechaIngreso.isBefore(fechaNacimiento)) {
            throw new DatoInvalidoException(
                    "La fecha de ingreso no puede ser anterior a la fecha de nacimiento."
            );
        }
    }
}