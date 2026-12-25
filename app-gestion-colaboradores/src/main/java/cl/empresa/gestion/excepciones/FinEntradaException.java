package cl.empresa.gestion.excepciones;

/**
 * Señala que la entrada estándar se cerró antes de que el usuario terminara
 * la interacción. Permite finalizar la aplicación de forma controlada.
 */
public final class FinEntradaException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public FinEntradaException() {
        super("La entrada estándar se ha cerrado.");
    }
}