package cl.empresa.gestion.app;

import cl.empresa.gestion.excepciones.DatoInvalidoException;
import cl.empresa.gestion.excepciones.ExcepcionNegocio;
import cl.empresa.gestion.excepciones.FinEntradaException;
import cl.empresa.gestion.modelo.Colaborador;
import cl.empresa.gestion.modelo.Genero;
import cl.empresa.gestion.servicio.Empresa;
import cl.empresa.gestion.validacion.ValidadorFecha;
import cl.empresa.gestion.validacion.ValidadorRut;
import cl.empresa.gestion.validacion.ValidadorTexto;
import java.io.PrintStream;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Scanner;
import java.util.function.Function;

/** Presenta el menú, recoge datos y comunica los resultados al usuario. */
public final class MenuConsola {
    private static final String MENSAJE_RUT = "RUT (sin puntos ni guion, con dígito verificador): ";

    private final Scanner entrada;
    private final PrintStream salida;
    private final Empresa empresa;
    private final Clock reloj;
    private final PresentadorConsola presentador;

    public MenuConsola(Scanner entrada, PrintStream salida, Empresa empresa, Clock reloj) {
        this.entrada = Objects.requireNonNull(entrada);
        this.salida = Objects.requireNonNull(salida);
        this.empresa = Objects.requireNonNull(empresa);
        this.reloj = Objects.requireNonNull(reloj);
        this.presentador = new PresentadorConsola(salida);
    }

    public void ejecutar() {
        boolean continuar = true;
        while (continuar) {
            presentador.mostrarMenu();
            int opcion = leerOpcion();

            switch (opcion) {
                case 1 -> ejecutarOperacion(this::ingresarColaborador);
                case 2 -> ejecutarOperacion(this::verColaborador);
                case 3 -> ejecutarOperacion(this::desactivarColaborador);
                case 4 -> ejecutarOperacion(this::mostrarEstadoEmpresa);
                case 5 -> {
                    presentador.mostrarSaliendo();
                    continuar = false;
                }
                default -> throw new IllegalStateException("La opción fue validada fuera del rango.");
            }
        }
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
            presentador.mostrarErrorOperacion(excepcion.getMessage());
            operacionFinalizada = true;
        } catch (IllegalArgumentException excepcion) {
            presentador.mostrarDatoInvalido(excepcion.getMessage());
            operacionFinalizada = true;
        } finally {
            if (operacionFinalizada) {
                presentador.mostrarOperacionFinalizada();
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
        presentador.mostrarInicioRegistro();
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
        presentador.mostrarRegistroExitoso(colaborador);
    }

    private void verColaborador() {
        presentador.mostrarInicioConsulta();
        Colaborador colaborador = empresa.buscar(leerRut());
        presentador.mostrarDetalle(colaborador, fechaActual());
    }

    private void desactivarColaborador() {
        presentador.mostrarInicioDesactivacion();
        String rut = leerRut();
        boolean desactivado = empresa.desactivar(rut);
        if (!desactivado) {
            presentador.mostrarYaInactivo();
            return;
        }
        presentador.mostrarDesactivado();
    }

    private void mostrarEstadoEmpresa() {
        presentador.mostrarEstadoEmpresa(
                empresa.getColaboradoresActivos(),
                empresa.getColaboradoresInactivos(),
                empresa.getCantidadTotal(),
                fechaActual()
        );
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