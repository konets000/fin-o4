package cl.appcuentacorriente.movimientos;

import cl.appcuentacorriente.excepciones.CantidadNegativaException;
import cl.appcuentacorriente.excepciones.FechaInvalidaException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Clase base de un movimiento. Es abstracta porque los movimientos concretos
 * son Abono y Cargo. La clase permite almacenar ambos tipos en un Movimiento[].
 */
public abstract class Movimiento implements Describible {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu");

    private final TipoMovimiento tipo;
    private final LocalDate fecha;
    private final int cantidad;

    protected Movimiento(TipoMovimiento tipo, LocalDate fecha, int cantidad) {
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de movimiento es obligatorio.");
        }
        if (fecha == null) {
            throw new FechaInvalidaException("La fecha del movimiento es obligatoria.");
        }
        if (cantidad < 0) {
            throw new CantidadNegativaException("La cantidad del movimiento no puede ser negativa.");
        }

        this.tipo = tipo;
        this.fecha = fecha;
        this.cantidad = cantidad;
    }

    public TipoMovimiento getTipo() {
        return tipo;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public int getCantidad() {
        return cantidad;
    }

    protected String fechaFormateada() {
        return fecha.format(FORMATO_FECHA);
    }

    /** Cada subclase define su propia descripción: ejemplo de polimorfismo. */
    @Override
    public abstract String describir();

    @Override
    public String toString() {
        return describir();
    }
}
