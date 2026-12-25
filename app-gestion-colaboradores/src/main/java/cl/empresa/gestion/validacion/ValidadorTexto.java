package cl.empresa.gestion.validacion;

import cl.empresa.gestion.excepciones.DatoInvalidoException;

/** Centraliza la validación y normalización de los textos obligatorios. */
public final class ValidadorTexto {
    private ValidadorTexto() {
    }

    /** Rechaza los textos vacíos y normaliza espacios iniciales, finales y repetidos. */
    public static String obligatorio(String texto, String campo) {
        if (texto == null || texto.isBlank()) {
            throw new DatoInvalidoException(campo + " es obligatorio.");
        }
        return texto.trim().replaceAll("\\s+", " ");
    }
}
