package cl.empresa.gestion.app;

import cl.empresa.gestion.modelo.Colaborador;
import cl.empresa.gestion.modelo.LiquidacionSueldo;
import java.io.PrintStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

/**
 * Responsable de presentar el menú y los resultados de las operaciones de la empresa.
 * No lee datos ni modifica el estado de los colaboradores.
 */
public final class PresentadorConsola {
    private static final DateTimeFormatter FORMATO_SALIDA =
            DateTimeFormatter.ofPattern("dd-MM-uuuu");

    private final PrintStream salida;

    public PresentadorConsola(PrintStream salida) {
        this.salida = Objects.requireNonNull(salida);
    }

    public void mostrarMenu() {
        salida.println();
        salida.println("==============================================");
        salida.println("       SISTEMA DE GESTIÓN DE COLABORADORES");
        salida.println("==============================================");
        salida.println("1. Ingresar Colaborador");
        salida.println("2. Ver Colaborador");
        salida.println("3. Eliminar Colaborador");
        salida.println("4. Estado de la Empresa");
        salida.println("5. Salir");
    }

    public void mostrarSaliendo() {
        salida.println("Saliendo de la aplicación.");
    }

    public void mostrarInicioRegistro() {
        salida.println("\n--- INGRESAR COLABORADOR ---");
    }

    public void mostrarInicioConsulta() {
        salida.println("\n--- VER COLABORADOR ---");
    }

    public void mostrarInicioDesactivacion() {
        salida.println("\n--- ELIMINAR / DESACTIVAR COLABORADOR ---");
    }

    public void mostrarErrorOperacion(String mensaje) {
        salida.println("No se pudo completar la operación: " + mensaje);
    }

    public void mostrarDatoInvalido(String mensaje) {
        salida.println("Dato inválido: " + mensaje);
    }

    public void mostrarOperacionFinalizada() {
        salida.println("Operación finalizada.");
    }

    public void mostrarRegistroExitoso(Colaborador colaborador) {
        salida.println("Colaborador registrado correctamente: " + colaborador.getRut());
    }

    public void mostrarDesactivado() {
        salida.println("Colaborador desactivado. El registro se conserva en la empresa.");
    }

    public void mostrarYaInactivo() {
        salida.println("El colaborador ya se encuentra inactivo.");
    }

    public void mostrarDetalle(Colaborador colaborador, LocalDate fechaReferencia) {
        LiquidacionSueldo liquidacion = colaborador.calcularLiquidacion();

        salida.println();
        salida.println("RUT: " + colaborador.getIdentificador());
        salida.println("Nombre: " + colaborador.getNombres() + ", "
                + colaborador.getApellidoMaterno() + ", "
                + colaborador.getApellidoPaterno());
        salida.println("Edad: " + colaborador.calcularEdad(fechaReferencia) + " años");
        salida.println("Género: " + colaborador.getGenero().getEtiqueta());
        salida.println("Fecha de nacimiento: " + colaborador.getFechaNacimiento().format(FORMATO_SALIDA));
        salida.println("Fecha de ingreso: " + colaborador.getFechaIngreso().format(FORMATO_SALIDA));
        salida.println("Cargo: " + colaborador.calcularDiasEnCargo(fechaReferencia)
                + " días - " + colaborador.getCargo());
        salida.println("Departamento: " + colaborador.getDepartamento());
        salida.println("Estado: " + (colaborador.isActivo() ? "Activo" : "Inactivo"));
        salida.println("Sueldo Líquido:");
        salida.println("  Sueldo Base: $" + liquidacion.sueldoBase());
        salida.println("  Gratificación: $" + liquidacion.gratificacion());
        salida.println("  Colación: $" + liquidacion.colacion());
        salida.println("  Locomoción: $" + liquidacion.locomocion());
        salida.println("  Salud (7%): -$" + liquidacion.descuentoSalud());
        salida.println("  AFP (10%): -$" + liquidacion.descuentoAfp());
        salida.println("  TOTAL LÍQUIDO: $" + liquidacion.sueldoLiquido());
    }

    public void mostrarEstadoEmpresa(
            List<Colaborador> activos,
            List<Colaborador> inactivos,
            int cantidadTotal,
            LocalDate fechaReferencia
    ) {
        salida.println("\n--- ESTADO DE LA EMPRESA ---");
        salida.println("[Colaboradores Activos]");
        if (activos.isEmpty()) {
            salida.println("(Sin colaboradores activos)");
        } else {
            for (Colaborador colaborador : activos) {
                imprimirResumen(colaborador, fechaReferencia);
            }
        }

        salida.println("[Colaboradores Inactivos]");
        if (inactivos.isEmpty()) {
            salida.println("(Sin colaboradores inactivos)");
        } else {
            for (Colaborador colaborador : inactivos) {
                imprimirResumen(colaborador, fechaReferencia);
            }
        }
        salida.println("Total de registros: " + cantidadTotal);
    }

    private void imprimirResumen(Colaborador colaborador, LocalDate fechaReferencia) {
        salida.printf(
                "%s, %d, %s%n",
                colaborador.getNombres(),
                colaborador.calcularEdad(fechaReferencia),
                colaborador.getCargo()
        );
    }
}
