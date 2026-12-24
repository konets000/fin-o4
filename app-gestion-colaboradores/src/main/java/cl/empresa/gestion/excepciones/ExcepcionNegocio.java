package cl.empresa.gestion.excepciones;

/** Clase base para situaciones de negocio que la aplicación puede recuperar. */
public class ExcepcionNegocio extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public ExcepcionNegocio(String mensaje) {
        super(mensaje);
    }

    public ExcepcionNegocio(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
