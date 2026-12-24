package cl.empresa.gestion.modelo;

import cl.empresa.gestion.excepciones.DatoInvalidoException;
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

    public void setNombres(String nombres) {
        this.nombres = validarTexto(nombres, "El nombre");
    }

    public String getApellidoMaterno() {
        return apellidoMaterno;
    }

    public void setApellidoMaterno(String apellidoMaterno) {
        this.apellidoMaterno = validarTexto(apellidoMaterno, "El apellido materno");
    }

    public String getApellidoPaterno() {
        return apellidoPaterno;
    }

    public void setApellidoPaterno(String apellidoPaterno) {
        this.apellidoPaterno = validarTexto(apellidoPaterno, "El apellido paterno");
    }

    public Genero getGenero() {
        return genero;
    }

    public void setGenero(Genero genero) {
        this.genero = Objects.requireNonNull(genero, "El género es obligatorio.");
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        Objects.requireNonNull(fechaNacimiento, "La fecha de nacimiento es obligatoria.");
        if (fechaNacimiento.isAfter(LocalDate.now())) {
            throw new DatoInvalidoException("La fecha de nacimiento no puede estar en el futuro.");
        }
        this.fechaNacimiento = fechaNacimiento;
    }

    public final String getNombreCompleto() {
        return nombres + " " + apellidoMaterno + " " + apellidoPaterno;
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

    protected static String validarTexto(String texto, String campo) {
        if (texto == null || texto.isBlank()) {
            throw new DatoInvalidoException(campo + " es obligatorio.");
        }
        return texto.trim().replaceAll("\\s+", " ");
    }
}
