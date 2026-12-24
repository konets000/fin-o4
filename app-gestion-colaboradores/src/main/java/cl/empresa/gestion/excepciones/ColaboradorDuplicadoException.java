package cl.empresa.gestion.excepciones;

/** Se produce cuando se intenta registrar un RUT que ya existe en la empresa. */
public final class ColaboradorDuplicadoException extends ExcepcionNegocio {
    private static final long serialVersionUID = 1L;

    public ColaboradorDuplicadoException(String mensaje) {
        super(mensaje);
    }
}
