package cl.empresa.gestion.excepciones;

/**
 * Base abstracta para condiciones de negocio detectadas durante la ejecución y que la aplicación puede tratar.
 *
 * Una excepción es una situación anómala que Java puede lanzar y que el programa puede capturar.
 * Se diferencia de un error sintáctico, como omitir un punto y coma, porque este impide compilar.
 * También se diferencia de un error lógico, como restar mal un descuento, porque ese error permite
 * compilar y ejecutar el programa, pero produce un resultado incorrecto.
 */
public abstract class ExcepcionNegocio extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public ExcepcionNegocio(String mensaje) {
        super(mensaje);
    }

    public ExcepcionNegocio(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
