package cl.empresa.gestion.modelo;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LiquidacionSueldoTest {
    @Test
    void calculaElSueldoLiquidoConLosComponentesDelEnunciado() {
        LiquidacionSueldo resultado = LiquidacionSueldo.calcular(1_000_000);

        assertEquals(75_000, resultado.gratificacion());
        assertEquals(20_000, resultado.colacion());
        assertEquals(35_000, resultado.locomocion());
        assertEquals(70_000, resultado.descuentoSalud());
        assertEquals(100_000, resultado.descuentoAfp());
        assertEquals(960_000L, resultado.sueldoLiquido());
    }

    @Test
    void noAceptaSueldoBaseNegativo() {
        assertThrows(IllegalArgumentException.class, () -> LiquidacionSueldo.calcular(-1));
    }
}
