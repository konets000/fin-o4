package cl.empresa.gestion.servicio;

import cl.empresa.gestion.excepciones.ColaboradorDuplicadoException;
import cl.empresa.gestion.excepciones.ColaboradorNoEncontradoException;
import cl.empresa.gestion.modelo.Colaborador;
import cl.empresa.gestion.validacion.ValidadorRut;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Administra los colaboradores durante la ejecución.
 * No utiliza archivos, bases de datos ni almacenamiento externo.
 */
public final class Empresa {
    private final Map<String, Colaborador> colaboradores = new LinkedHashMap<>();

    public void registrar(Colaborador colaborador) {
        Objects.requireNonNull(colaborador, "El colaborador es obligatorio.");
        String rut = colaborador.getRutNormalizado();
        validarRutDisponible(rut);
        colaboradores.put(rut, colaborador);
    }

    /** Comprueba la disponibilidad del RUT antes de completar el formulario de registro. */
    public void validarRutDisponible(String rut) {
        String clave = ValidadorRut.normalizar(rut);
        if (colaboradores.containsKey(clave)) {
            throw new ColaboradorDuplicadoException(
                    "Ya existe un colaborador registrado con el RUT "
                            + ValidadorRut.formatearNormalizado(clave) + "."
            );
        }
    }

    public Colaborador buscar(String rut) {
        String clave = ValidadorRut.normalizar(rut);
        Colaborador colaborador = colaboradores.get(clave);
        if (colaborador == null) {
            throw new ColaboradorNoEncontradoException("No existe un colaborador con ese RUT.");
        }
        return colaborador;
    }

    /** Desactiva el registro sin eliminarlo; devuelve false si ya estaba inactivo. */
    public boolean desactivar(String rut) {
        Colaborador colaborador = buscar(rut);
        if (!colaborador.isActivo()) {
            return false;
        }
        colaborador.desactivar();
        return true;
    }

    public List<Colaborador> getColaboradoresActivos() {
        List<Colaborador> resultado = new ArrayList<>();
        for (Colaborador colaborador : colaboradores.values()) {
            if (colaborador.isActivo()) {
                resultado.add(colaborador);
            }
        }
        return List.copyOf(resultado);
    }

    public List<Colaborador> getColaboradoresInactivos() {
        List<Colaborador> resultado = new ArrayList<>();
        for (Colaborador colaborador : colaboradores.values()) {
            if (!colaborador.isActivo()) {
                resultado.add(colaborador);
            }
        }
        return List.copyOf(resultado);
    }

    public int getCantidadTotal() {
        return colaboradores.size();
    }
}
