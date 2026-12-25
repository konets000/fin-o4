package cl.empresa.gestion.app;

import cl.empresa.gestion.excepciones.FinEntradaException;
import cl.empresa.gestion.modelo.Colaborador;
import cl.empresa.gestion.modelo.Genero;
import cl.empresa.gestion.servicio.Empresa;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Scanner;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MenuConsolaTest {
    @Test
    void permiteRegistrarConsultarDesactivarYListarAntesDeSalirConOpcionCinco() {
        String datos = String.join("\n",
                "1",
                "123456785",
                "Ana",
                "Soto",
                "Pérez",
                "2",
                "01-01-1990",
                "01-01-2020",
                "Analista",
                "Tecnología",
                "1000000",
                "2",
                "123456785",
                "3",
                "123456785",
                "4",
                "5",
                ""
        );
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream salida = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        Empresa empresa = new Empresa();
        Clock reloj = Clock.fixed(Instant.parse("2026-12-24T12:00:00Z"), ZoneOffset.UTC);
        MenuConsola menu = new MenuConsola(new Scanner(datos), salida, empresa, reloj);

        menu.ejecutar();

        String resultado = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(resultado.contains("1. Ingresar Colaborador"));
        assertTrue(resultado.contains("RUT: 12.345.678-5"));
        assertTrue(resultado.contains("TOTAL LÍQUIDO: $960000"));
        assertTrue(resultado.contains("[Colaboradores Activos]"));
        assertTrue(resultado.contains("[Colaboradores Inactivos]"));
        assertTrue(resultado.contains("Ana, 36, Analista"));
        assertTrue(resultado.contains("Colaborador desactivado"));
        assertTrue(resultado.contains("Saliendo de la aplicación."));
        assertEquals(1, empresa.getColaboradoresInactivos().size());
    }

    @Test
    void vuelveAPedirFechasQueIncumplenLasReglasDelColaborador() {
        String datos = String.join("\n",
                "1",
                "123456785",
                "Ana",
                "Soto",
                "Pérez",
                "2",
                "01-01-2030",
                "01-01-1990",
                "01-01-2030",
                "01-01-1980",
                "01-01-2020",
                "Analista",
                "Tecnología",
                "1000000",
                "5",
                ""
        );
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream salida = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        Empresa empresa = new Empresa();
        Clock reloj = Clock.fixed(Instant.parse("2026-12-24T12:00:00Z"), ZoneOffset.UTC);
        MenuConsola menu = new MenuConsola(new Scanner(datos), salida, empresa, reloj);

        menu.ejecutar();

        String resultado = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(resultado.contains("La fecha de nacimiento no puede estar en el futuro."));
        assertTrue(resultado.contains("La fecha de ingreso no puede estar en el futuro."));
        assertTrue(resultado.contains("La fecha de ingreso no puede ser anterior a la fecha de nacimiento."));
        assertTrue(resultado.contains("Colaborador registrado correctamente"));
        assertEquals(1, empresa.getColaboradoresActivos().size());
    }

    @Test
    void vuelveAPedirLaOpcionCuandoLaEntradaNoEsNumerica() {
        String datos = String.join("\n", "hola", "8", "5", "");
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream salida = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        MenuConsola menu = new MenuConsola(
                new Scanner(datos), salida, new Empresa(),
                Clock.fixed(Instant.parse("2026-12-24T12:00:00Z"), ZoneOffset.UTC)
        );

        menu.ejecutar();

        String resultado = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(resultado.contains("Entrada inválida"));
        assertTrue(resultado.contains("Opción fuera de rango"));
        assertTrue(resultado.contains("Saliendo de la aplicación."));
    }

    @Test
    void rechazaRutDuplicadoAntesDeSolicitarLosDemasDatos() {
        Empresa empresa = new Empresa();
        empresa.registrar(new Colaborador(
                "123456785", "Luis", "Soto", "Pérez", Genero.MASCULINO,
                java.time.LocalDate.of(1985, 2, 3), java.time.LocalDate.of(2010, 4, 5),
                "Gerente", "Administración", 1_200_000
        ));
        String datos = String.join("\\n",
                "1",
                "123456785",
                "111111111",
                "Ana",
                "Soto",
                "Pérez",
                "2",
                "01-01-1990",
                "01-01-2020",
                "Analista",
                "Tecnología",
                "1000000",
                "5",
                ""
        );
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream salida = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        MenuConsola menu = new MenuConsola(
                new Scanner(datos), salida, empresa,
                Clock.fixed(Instant.parse("2026-12-24T12:00:00Z"), ZoneOffset.UTC)
        );

        menu.ejecutar();

        String resultado = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(resultado.contains("Ya existe un colaborador registrado con el RUT 12.345.678-5."));
        assertEquals("Ana", empresa.buscar("111111111").getNombres());
        assertEquals(2, empresa.getCantidadTotal());
    }

    @Test
    void finDeEntradaNoAnunciaUnaOperacionComoFinalizada() {
        String datos = String.join("\\n", "1", "123456785", "");
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream salida = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        MenuConsola menu = new MenuConsola(
                new Scanner(datos), salida, new Empresa(),
                Clock.fixed(Instant.parse("2026-12-24T12:00:00Z"), ZoneOffset.UTC)
        );

        assertThrows(FinEntradaException.class, menu::ejecutar);
        assertFalse(buffer.toString(StandardCharsets.UTF_8).contains("Operación finalizada."));
    }

}