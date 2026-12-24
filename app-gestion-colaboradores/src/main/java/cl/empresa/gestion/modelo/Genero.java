package cl.empresa.gestion.modelo;

import cl.empresa.gestion.excepciones.DatoInvalidoException;
import java.text.Normalizer;
import java.util.Locale;

/** Valores de género permitidos por el enunciado. */
public enum Genero {
    MASCULINO("Masculino"),
    FEMENINO("Femenino"),
    OTRO("Otro");

    private final String etiqueta;

    Genero(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static Genero desdeEntrada(String entrada) {
        if (entrada == null) {
            throw new DatoInvalidoException("Debe seleccionar un género.");
        }

        String valor = Normalizer.normalize(entrada.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);

        return switch (valor) {
            case "1", "masculino", "m" -> MASCULINO;
            case "2", "femenino", "f" -> FEMENINO;
            case "3", "otro", "o" -> OTRO;
            default -> throw new DatoInvalidoException(
                    "Género inválido. Utilice Masculino, Femenino u Otro."
            );
        };
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
