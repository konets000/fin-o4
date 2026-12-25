package cl.empresa.gestion.app;

import cl.empresa.gestion.excepciones.DatoInvalidoException;
import cl.empresa.gestion.excepciones.ExcepcionNegocio;
import cl.empresa.gestion.excepciones.FinEntradaException;
import cl.empresa.gestion.modelo.Colaborador;
import cl.empresa.gestion.modelo.Genero;
import cl.empresa.gestion.modelo.LiquidacionSueldo;
import cl.empresa.gestion.servicio.Empresa;
import cl.empresa.gestion.validacion.ValidadorFecha;
import cl.empresa.gestion.validacion.ValidadorRut;
import cl.empresa.gestion.validacion.ValidadorTexto;
import java.io.PrintStream;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.Scanner;
import java.util.function.Function;

/** Presenta el menú, recoge datos y comunica los resultados al usuario. */
public final class MenuConsola {
    private static final DateTimeFormatter FORMATO_SALIDA = DateTimeFormatter.ofPattern("dd-MM-uuuu");

    private final Scanner entrada;
    private final PrintStream salida;
    private final Empresa empresa;
    private final Clock reloj;

    public MenuConsola(Scanner entrada, PrintStream salida, Empresa empresa, Clock reloj) {
        this.entrada = Objects.requireNonNull(entrada);
        this.salida = Objects.requireNonNull(salida);
        this.empresa = Objects.requireNonNull(empresa);
        this.reloj = Objects.requireNonNull(reloj);
    }

    public void ejecutar() {
        boolean continuar = true;
        while (continuar) {
            mostrarMenu();
            int opcion = leerOpcion();

            switch (opcion) {
                case 1 -> ejecutarOperacion(this::ingresarColaborador);
                case 2 -> ejecutarOperacion(this::verColaborador);
                case 3 -> ejecutarOperacion(this::desactivarColaborador);
                case 4 -> ejecutarOperacion(this::mostrarEstadoEmpresa);
                case 5 -> {
                    salida.println("Saliendo de la aplicación.");
                    continuar = false;
                }
                default -> throw new IllegalStateException("La opción fue validada fuera del rango.");
            }
        }
    }

    private void mostrarMenu() {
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

    private int leerOpcion() {
        return leerHastaValido("Seleccione una opción (1-5): ", texto -> {
            final int opcion;
            try {
                opcion = Integer.parseInt(texto);
            } catch (NumberFormatException excepcion) {
                throw new DatoInvalidoException(
                        "Entrada inválida. Debe ingresar un número entero.",
                        excepcion
                );
            }
            if (opcion < 1 || opcion > 5) {
                throw new DatoInvalidoException(
                        "Opción fuera de rango. Seleccione un número entre 1 y 5."
                );
            }
            return opcion;
        });
    }

    private void ejecutarOperacion(Runnable operacion) {
        boolean operacionFinalizada = false;
        try {
            operacion.run();
            operacionFinalizada = true;
        } catch (FinEntradaException excepcion) {
            throw excepcion;
        } catch (ExcepcionNegocio excepcion) {
            salida.println("No se pudo completar la operación: " + excepcion.getMessage());
            operacionFinalizada = true;
        } catch (IllegalArgumentException excepcion) {
            salida.println("Dato inválido: " + excepcion.getMessage());
            operacionFinalizada = true;
        } finally {
            if (operacionFinalizada) {
                salida.println("Operación finalizada.");
            }
        }
    }

    /** Reutiliza el ciclo de lectura, conversión y reintento para los distintos tipos de datos. */
    private <T> T leerHastaValido(String mensaje, Function<String, T> conversion) {
        return leerHastaValido(mensaje, () -> { }, conversion);
    }

    private <T> T leerHastaValido(
            String mensaje,
            Runnable prepararLectura,
            Function<String, T> conversion
    ) {
        while (true) {
            prepararLectura.run();
            String texto = leerLinea(mensaje);
            try {
                return conversion.apply(texto);
            } catch (ExcepcionNegocio | IllegalArgumentException excepcion) {
                salida.println(excepcion.getMessage() + " Intente nuevamente.");
            }
        }
    }

    private void ingresarColaborador() {
        salida.println("\n--- INGRESAR COLABORADOR ---");
        String rut = leerRutDisponible();
        String nombres = leerTextoObligatorio("Nombre(s): ");
        String apellidoMaterno = leerTextoObligatorio("Apellido materno: ");
        String apellidoPaterno = leerTextoObligatorio("Apellido paterno: ");
        Genero genero = leerGenero();
        LocalDate fechaNacimiento = leerFechaNacimiento("Fecha de nacimiento (DD-MM-YYYY): ");
        LocalDate fechaIngreso = leerFechaIngreso("Fecha de ingreso (DD-MM-YYYY): ", fechaNacimiento);

        String cargo = leerTextoObligatorio("Cargo: ");
        String departamento = leerTextoObligatorio("Departamento: ");
        int sueldoBase = leerEnteroNoNegativo("Sueldo base (entero): ");

        Colaborador colaborador = new Colaborador(
                rut, nombres, apellidoMaterno, apellidoPaterno, genero,
                fechaNacimiento, fechaIngreso, cargo, departamento, sueldoBase
        );
        empresa.registrar(colaborador);
        salida.println("Colaborador registrado correctamente: " + colaborador.getRut());
    }

    private void verColaborador() {
        salida.println("\n--- VER COLABORADOR ---");
        Colaborador colaborador = empresa.buscar(leerRut());
        imprimirDetalle(colaborador);
    }

    private void desactivarColaborador() {
        salida.println("\n--- ELIMINAR / DESACTIVAR COLABORADOR ---");
        String rut = leerRut();
        boolean desactivado = empresa.desactivar(rut);
        if (!desactivado) {
            salida.println("El colaborador ya se encuentra inactivo.");
            return;
        }
        salida.println("Colaborador desactivado. El registro se conserva en la empresa.");
    }

    private void mostrarEstadoEmpresa() {
        salida.println("\n--- ESTADO DE LA EMPRESA ---");
        salida.println("[Colaboradores Activos]");
        if (empresa.getColaboradoresActivos().isEmpty()) {
            salida.println("(Sin colaboradores activos)");
        } else {
            for (Colaborador colaborador : empresa.getColaboradoresActivos()) {
                imprimirResumen(colaborador);
            }
        }

        salida.println("[Colaboradores Inactivos]");
        if (empresa.getColaboradoresInactivos().isEmpty()) {
            salida.println("(Sin colaboradores inactivos)");
        } else {
            for (Colaborador colaborador : empresa.getColaboradoresInactivos()) {
                imprimirResumen(colaborador);
            }
        }
        salida.println("Total de registros: " + empresa.getCantidadTotal());
    }

    private void imprimirResumen(Colaborador colaborador) {
        salida.printf(
                "%s, %d, %s%n",
                colaborador.getNombres(),
                colaborador.calcularEdad(fechaActual()),
                colaborador.getCargo()
        );
    }

    private void imprimirDetalle(Colaborador colaborador) {
        LiquidacionSueldo liquidacion = colaborador.calcularLiquidacion();

        salida.println();
        salida.println("RUT: " + colaborador.getRut());
        salida.println("Nombre: " + colaborador.getNombres() + ", "
                + colaborador.getApellidoMaterno() + ", "
                + colaborador.getApellidoPaterno());
        salida.println("Edad: " + colaborador.calcularEdad(fechaActual()) + " años");
        salida.println("Género: " + colaborador.getGenero().getEtiqueta());
        salida.println("Fecha de nacimiento: " + colaborador.getFechaNacimiento().format(FORMATO_SALIDA));
        salida.println("Fecha de ingreso: " + colaborador.getFechaIngreso().format(FORMATO_SALIDA));
        salida.println("Cargo: " + colaborador.calcularDiasEnCargo(fechaActual())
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

    private String leerRut() {
        return leerHastaValido(
                "RUT (sin puntos ni guion, con dígito verificador): ",
                ValidadorRut::normalizar
        );
    }

    /** Solicita un RUT que todavía no esté registrado en la empresa. */
    private String leerRutDisponible() {
        return leerHastaValido(
                "RUT (sin puntos ni guion, con dígito verificador): ",
                texto -> {
                    String rut = ValidadorRut.normalizar(texto);
                    empresa.validarRutDisponible(rut);
                    return rut;
                }
        );
    }

    private Genero leerGenero() {
        return leerHastaValido(
                "Seleccione una opción o escriba el género: ",
                () -> salida.println("Género: 1. Masculino  2. Femenino  3. Otro"),
                Genero::desdeEntrada
        );
    }

    private LocalDate leerFechaNacimiento(String mensaje) {
        return leerHastaValido(mensaje, texto -> {
            LocalDate fecha = ValidadorFecha.parsear(texto);
            ValidadorFecha.validarFechaNacimiento(fecha, fechaActual());
            return fecha;
        });
    }

    private LocalDate leerFechaIngreso(String mensaje, LocalDate fechaNacimiento) {
        return leerHastaValido(mensaje, texto -> {
            LocalDate fecha = ValidadorFecha.parsear(texto);
            ValidadorFecha.validarFechaIngreso(fecha, fechaNacimiento, fechaActual());
            return fecha;
        });
    }

    private int leerEnteroNoNegativo(String mensaje) {
        return leerHastaValido(mensaje, texto -> {
            final int valor;
            try {
                valor = Integer.parseInt(texto);
            } catch (NumberFormatException excepcion) {
                throw new DatoInvalidoException(
                        "Tipo de dato incorrecto. Ingrese un número entero.",
                        excepcion
                );
            }
            if (valor < 0) {
                throw new DatoInvalidoException("El valor no puede ser negativo.");
            }
            return valor;
        });
    }

    private String leerTextoObligatorio(String mensaje) {
        return leerHastaValido(
                mensaje,
                texto -> ValidadorTexto.obligatorio(texto, "Este campo")
        );
    }

    private String leerLinea(String mensaje) {
        salida.print(mensaje);
        salida.flush();
        if (!entrada.hasNextLine()) {
            throw new FinEntradaException();
        }
        return entrada.nextLine().trim();
    }

    private LocalDate fechaActual() {
        return LocalDate.now(reloj);
    }
}