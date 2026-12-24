package cl.empresa.gestion.excepciones;

/** Indica que un dato ingresado no cumple el formato o las reglas requeridas. */
public final class DatoInvalidoException extends ExcepcionNegocio {
    private static final long serialVersionUID = 1L;

    public DatoInvalidoException(String mensaje) {
        super(mensaje);
    }

    public DatoInvalidoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
