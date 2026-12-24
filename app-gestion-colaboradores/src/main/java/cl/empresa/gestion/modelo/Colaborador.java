package cl.empresa.gestion.modelo;

import cl.empresa.gestion.excepciones.DatoInvalidoException;
import cl.empresa.gestion.validacion.ValidadorRut;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Representa a un colaborador de la empresa.
 * Sus datos están encapsulados y su estado cambia a inactivo sin eliminar el objeto.
 */
public final class Colaborador extends Persona {
    private final String rutNormalizado;
    private LocalDate fechaIngreso;
    private String cargo;
    private String departamento;
    private int sueldoBase;
    private boolean activo;

    public Colaborador(
            String rut,
            String nombres,
            String apellidoMaterno,
            String apellidoPaterno,
            Genero genero,
            LocalDate fechaNacimiento,
            LocalDate fechaIngreso,
            String cargo,
            String departamento,
            int sueldoBase
    ) {
        super(nombres, apellidoMaterno, apellidoPaterno, genero, fechaNacimiento);
        this.rutNormalizado = ValidadorRut.normalizar(rut);
        setFechaIngreso(fechaIngreso);
        setCargo(cargo);
        setDepartamento(departamento);
        setSueldoBase(sueldoBase);
        this.activo = true;
    }

    public String getRut() {
        return ValidadorRut.formatearNormalizado(rutNormalizado);
    }

    public String getRutNormalizado() {
        return rutNormalizado;
    }

    @Override
    public String getIdentificador() {
        return getRut();
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        Objects.requireNonNull(fechaIngreso, "La fecha de ingreso es obligatoria.");
        if (fechaIngreso.isAfter(LocalDate.now())) {
            throw new DatoInvalidoException("La fecha de ingreso no puede estar en el futuro.");
        }
        if (fechaIngreso.isBefore(getFechaNacimiento())) {
            throw new DatoInvalidoException("La fecha de ingreso no puede ser anterior al nacimiento.");
        }
        this.fechaIngreso = fechaIngreso;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = validarTexto(cargo, "El cargo");
    }

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = validarTexto(departamento, "El departamento");
    }

    public int getSueldoBase() {
        return sueldoBase;
    }

    public void setSueldoBase(int sueldoBase) {
        if (sueldoBase < 0) {
            throw new DatoInvalidoException("El sueldo base no puede ser negativo.");
        }
        this.sueldoBase = sueldoBase;
    }

    public boolean isActivo() {
        return activo;
    }

    public void desactivar() {
        this.activo = false;
    }

    public long calcularDiasEnCargo(LocalDate fechaReferencia) {
        Objects.requireNonNull(fechaReferencia, "La fecha de referencia es obligatoria.");
        if (fechaReferencia.isBefore(fechaIngreso)) {
            throw new DatoInvalidoException("La fecha de referencia es anterior al ingreso.");
        }
        return ChronoUnit.DAYS.between(fechaIngreso, fechaReferencia);
    }

    public LiquidacionSueldo calcularLiquidacion() {
        return LiquidacionSueldo.calcular(sueldoBase);
    }
}
