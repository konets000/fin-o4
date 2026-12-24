package cl.appcuentacorriente.cuentas;

import cl.appcuentacorriente.excepciones.CantidadNegativaException;
import cl.appcuentacorriente.excepciones.FechaInvalidaException;
import cl.appcuentacorriente.excepciones.ReglaNegocioException;
import cl.appcuentacorriente.movimientos.Movimiento;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CuentaCorrienteTest {

    private static final LocalDate FECHA = LocalDate.of(2026, 12, 13);

    @Test
    void saldoInicialOmitidoONuloSeInicializaEnCero() {
        assertEquals(0, new CuentaCorriente("001", "Ana").getSaldo());
        assertEquals(0, new CuentaCorriente("002", "Luis", null).getSaldo());
    }

    @Test
    void datosObligatoriosNoPuedenEstarVacios() {
        assertThrows(ReglaNegocioException.class, () -> new CuentaCorriente(" ", "Ana"));
        assertThrows(ReglaNegocioException.class, () -> new CuentaCorriente("001", null));
    }

    @Test
    void abonoYCargoActualizanElSaldo() {
        CuentaCorriente cuenta = new CuentaCorriente("001", "Ana", 100);
        cuenta.abonar(50, FECHA);
        cuenta.cargar(30, FECHA);

        assertEquals(120, cuenta.getSaldo());
        assertEquals(2, cuenta.getCantidadMovimientos());
        assertEquals(50, cuenta.obtenerMovimiento(0).getCantidad());
        assertEquals(30, cuenta.obtenerMovimiento(1).getCantidad());
    }

    @Test
    void cargoSuperiorAlSaldoDejaLaCuentaEnCeroYRegistraElImporteSolicitado() {
        CuentaCorriente cuenta = new CuentaCorriente("001", "Ana", 100);
        cuenta.cargar(150, FECHA);

        assertEquals(0, cuenta.getSaldo());
        assertEquals(150, cuenta.obtenerMovimiento(0).getCantidad());
    }

    @Test
    void cantidadesNegativasNoModificanSaldoNiHistorial() {
        CuentaCorriente cuenta = new CuentaCorriente("001", "Ana", 100);

        assertThrows(CantidadNegativaException.class, () -> cuenta.abonar(-1, FECHA));
        assertThrows(CantidadNegativaException.class, () -> cuenta.cargar(-1, FECHA));

        assertEquals(100, cuenta.getSaldo());
        assertEquals(0, cuenta.getCantidadMovimientos());
    }

    @Test
    void operacionesEnCeroNoAgreganMovimientos() {
        CuentaCorriente cuenta = new CuentaCorriente("001", "Ana", 100);
        cuenta.abonar(0, FECHA);
        cuenta.cargar(0, FECHA);

        assertEquals(100, cuenta.getSaldo());
        assertEquals(0, cuenta.getCantidadMovimientos());
    }

    @Test
    void historialConservaSoloLosDiezMovimientosMasRecientes() {
        CuentaCorriente cuenta = new CuentaCorriente("001", "Ana");
        for (int i = 1; i <= 12; i++) {
            cuenta.abonar(i, FECHA);
        }

        assertEquals(10, cuenta.getCantidadMovimientos());
        assertEquals(10, cuenta.getMovimientos().length);
        assertEquals(3, cuenta.obtenerMovimiento(0).getCantidad());
        assertEquals(12, cuenta.obtenerMovimiento(9).getCantidad());
    }

    @Test
    void getterDevuelveUnaCopiaDelArregloInterno() {
        CuentaCorriente cuenta = new CuentaCorriente("001", "Ana");
        cuenta.abonar(10, FECHA);

        Movimiento[] copia = cuenta.getMovimientos();
        copia[0] = null;

        assertNotNull(cuenta.obtenerMovimiento(0));
    }

    @Test
    void fechaNulaSeRechazaAntesDeRegistrarElMovimiento() {
        CuentaCorriente cuenta = new CuentaCorriente("001", "Ana", 100);

        assertThrows(FechaInvalidaException.class, () -> cuenta.abonar(10, null));
        assertThrows(FechaInvalidaException.class, () -> cuenta.cargar(10, null));

        assertEquals(100, cuenta.getSaldo());
        assertEquals(0, cuenta.getCantidadMovimientos());
    }

    @Test
    void desbordamientoDeAbonoNoCorrompeLaCuenta() {
        CuentaCorriente cuenta = new CuentaCorriente("001", "Ana", Integer.MAX_VALUE);

        assertThrows(ReglaNegocioException.class, () -> cuenta.abonar(1, FECHA));

        assertEquals(Integer.MAX_VALUE, cuenta.getSaldo());
        assertEquals(0, cuenta.getCantidadMovimientos());
    }

    @Test
    void indiceFueraDelHistorialSeRechaza() {
        CuentaCorriente cuenta = new CuentaCorriente("001", "Ana");
        assertThrows(IndexOutOfBoundsException.class, () -> cuenta.obtenerMovimiento(0));
        assertThrows(IndexOutOfBoundsException.class, () -> cuenta.obtenerMovimiento(-1));
    }
}
