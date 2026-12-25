package cl.empresa.gestion.modelo;

import cl.empresa.gestion.excepciones.DatoInvalidoException;
import cl.empresa.gestion.validacion.ValidadorFecha;
import cl.empresa.gestion.validacion.ValidadorTexto;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Abstracción de los datos comunes de una persona.
 * Colaborador hereda los atributos y comportamientos que corresponden a toda persona.
 */
public abstract class Persona {
    private String nombres;
    private String apellidoMaterno;
    private String apellidoPaterno;
    private Genero genero;
    private LocalDate fechaNacimiento;

    protected Persona(
            String nombres,
            String apellidoMaterno,
            String apellidoPaterno,
            Genero genero,
            LocalDate fechaNacimiento
    ) {
        setNombres(nombres);
        setApellidoMaterno(apellidoMaterno);
        setApellidoPaterno(apellidoPaterno);
        setGenero(genero);
        setFechaNacimiento(fechaNacimiento);
    }

    public String getNombres() {
        return nombres;
    }

    public final void setNombres(String nombres) {
        this.nombres = ValidadorTexto.obligatorio(nombres, "El nombre");
    }

    public String getApellidoMaterno() {
        return apellidoMaterno;
    }

    public final void setApellidoMaterno(String apellidoMaterno) {
        this.apellidoMaterno = ValidadorTexto.obligatorio(apellidoMaterno, "El apellido materno");
    }

    public String getApellidoPaterno() {
        return apellidoPaterno;
    }

    public final void setApellidoPaterno(String apellidoPaterno) {
        this.apellidoPaterno = ValidadorTexto.obligatorio(apellidoPaterno, "El apellido paterno");
    }

    public Genero getGenero() {
        return genero;
    }

    public final void setGenero(Genero genero) {
        this.genero = Objects.requireNonNull(genero, "El género es obligatorio.");
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public final void setFechaNacimiento(LocalDate fechaNacimiento) {
        ValidadorFecha.validarFechaNacimiento(fechaNacimiento, LocalDate.now());
        this.fechaNacimiento = fechaNacimiento;
    }

    public final int calcularEdad(LocalDate fechaReferencia) {
        Objects.requireNonNull(fechaReferencia, "La fecha de referencia es obligatoria.");
        if (fechaNacimiento.isAfter(fechaReferencia)) {
            throw new DatoInvalidoException("La fecha de nacimiento no puede ser posterior a la fecha actual.");
        }
        return Math.toIntExact(ChronoUnit.YEARS.between(fechaNacimiento, fechaReferencia));
    }

    /** Cada subtipo entrega su identificador en el formato que le corresponde. */
    public abstract String getIdentificador();

}