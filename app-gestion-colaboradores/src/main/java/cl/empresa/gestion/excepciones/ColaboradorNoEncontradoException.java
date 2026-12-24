package cl.empresa.gestion.excepciones;

/** Se produce cuando no existe un colaborador con el RUT solicitado. */
public final class ColaboradorNoEncontradoException extends ExcepcionNegocio {
    private static final long serialVersionUID = 1L;

    public ColaboradorNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
