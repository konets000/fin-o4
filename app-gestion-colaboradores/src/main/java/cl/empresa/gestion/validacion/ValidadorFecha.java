package cl.empresa.gestion.validacion;

import cl.empresa.gestion.excepciones.DatoInvalidoException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

/** Analiza fechas reales en el formato exigido DD-MM-YYYY. */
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
}
