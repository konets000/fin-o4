package cl.empresa.gestion.modelo;

import cl.empresa.gestion.excepciones.ExcepcionNegocio;
import java.lang.reflect.Modifier;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModificadoresModeloTest {
    @Test
    void settersDePersonaSonFinalesParaProtegerSusInvariantes() throws NoSuchMethodException {
        assertTrue(Modifier.isFinal(Persona.class.getMethod("setNombres", String.class).getModifiers()));
        assertTrue(Modifier.isFinal(Persona.class.getMethod("setApellidoMaterno", String.class).getModifiers()));
        assertTrue(Modifier.isFinal(Persona.class.getMethod("setApellidoPaterno", String.class).getModifiers()));
        assertTrue(Modifier.isFinal(Persona.class.getMethod("setGenero", Genero.class).getModifiers()));
        assertTrue(Modifier.isFinal(Persona.class.getMethod(
                "setFechaNacimiento", java.time.LocalDate.class
        ).getModifiers()));
    }

    @Test
    void excepcionDeNegocioEsUnaClaseBaseAbstracta() {
        assertTrue(Modifier.isAbstract(ExcepcionNegocio.class.getModifiers()));
    }
}
