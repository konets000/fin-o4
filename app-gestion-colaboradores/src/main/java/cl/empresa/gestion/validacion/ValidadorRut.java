package cl.empresa.gestion.validacion;

import cl.empresa.gestion.excepciones.DatoInvalidoException;
import java.util.Locale;

/** Normaliza, valida el dígito verificador y formatea el RUT chileno. */
public final class ValidadorRut {
    private ValidadorRut() {
    }

    /**
     * Acepta, por ejemplo, 123456785, 12.345.678-5 o 12345678-5.
     * Devuelve la clave sin puntos ni guion y en mayúsculas.
     */
    public static String normalizar(String entrada) {
        if (entrada == null || entrada.isBlank()) {
            throw new DatoInvalidoException("El RUT es obligatorio.");
        }

        String rut = entrada.replace(".", "")
                .replace("-", "")
                .replaceAll("\\s+", "")
                .toUpperCase(Locale.ROOT);

        if (!rut.matches("\\d{6,8}[0-9K]")) {
            throw new DatoInvalidoException(
                    "RUT inválido. Ingrese los números y el dígito verificador, sin puntos obligatorios."
            );
        }

        String cuerpo = rut.substring(0, rut.length() - 1);
        char digitoIngresado = rut.charAt(rut.length() - 1);
        char digitoEsperado = calcularDigitoVerificador(cuerpo);

        if (digitoIngresado != digitoEsperado) {
            throw new DatoInvalidoException("El dígito verificador del RUT no es correcto.");
        }
        return rut;
    }

    public static String formatear(String entrada) {
        return formatearNormalizado(normalizar(entrada));
    }

    public static String formatearNormalizado(String rutNormalizado) {
        String cuerpo = rutNormalizado.substring(0, rutNormalizado.length() - 1);
        char dv = rutNormalizado.charAt(rutNormalizado.length() - 1);
        StringBuilder salida = new StringBuilder();

        for (int i = 0; i < cuerpo.length(); i++) {
            salida.append(cuerpo.charAt(i));
            int restantes = cuerpo.length() - i - 1;
            if (restantes > 0 && restantes % 3 == 0) {
                salida.append('.');
            }
        }
        return salida + "-" + dv;
    }

    private static char calcularDigitoVerificador(String cuerpo) {
        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.digit(cuerpo.charAt(i), 10) * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }

        int resultado = 11 - (suma % 11);
        if (resultado == 11) {
            return '0';
        }
        if (resultado == 10) {
            return 'K';
        }
        return (char) ('0' + resultado);
    }
}
