package cl.empresa.gestion.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Desglose inmutable de la remuneración líquida.
 * Salud y AFP se calculan sobre el sueldo base, según la fórmula del ejercicio.
 *
 * <p>Ejemplo de error lógico: sumar los descuentos al sueldo en lugar de restarlos.
 * Esa expresión compila, pero produce un sueldo líquido incorrecto.</p>
 *
 * <p>Ejemplo de error sintáctico: omitir el punto y coma en una instrucción Java.
 * El compilador detecta el problema e impide generar el programa.</p>
 */
public record LiquidacionSueldo(
        int sueldoBase,
        int gratificacion,
        int colacion,
        int locomocion,
        int descuentoSalud,
        int descuentoAfp
) {
    public static final int GRATIFICACION_FIJA = 75_000;
    public static final int BONO_COLACION = 20_000;
    public static final int BONO_LOCOMOCION = 35_000;

    public static LiquidacionSueldo calcular(int sueldoBase) {
        if (sueldoBase < 0) {
            throw new IllegalArgumentException("El sueldo base no puede ser negativo.");
        }
        int salud = porcentaje(sueldoBase, 7);
        int afp = porcentaje(sueldoBase, 10);
        return new LiquidacionSueldo(
                sueldoBase,
                GRATIFICACION_FIJA,
                BONO_COLACION,
                BONO_LOCOMOCION,
                salud,
                afp
        );
    }

    private static int porcentaje(int monto, int porcentaje) {
        return BigDecimal.valueOf(monto)
                .multiply(BigDecimal.valueOf(porcentaje))
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP)
                .intValueExact();
    }

    public long sueldoLiquido() {
        return (long) sueldoBase + gratificacion + colacion + locomocion
                - descuentoSalud - descuentoAfp;
    }
}
