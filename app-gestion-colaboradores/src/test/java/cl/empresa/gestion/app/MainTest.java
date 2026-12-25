package cl.empresa.gestion.app;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MainTest {
    @Test
    void finalizaDeFormaControladaSiLaEntradaTerminaDuranteUnaOperacion() {
        InputStream entradaOriginal = System.in;
        PrintStream salidaOriginal = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        String datos = "1\n";

        try (PrintStream salidaCapturada = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(datos.getBytes(StandardCharsets.UTF_8)));
            System.setOut(salidaCapturada);

            assertDoesNotThrow(() -> Main.main(new String[0]));
        } finally {
            System.setIn(entradaOriginal);
            System.setOut(salidaOriginal);
        }

        String resultado = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(resultado.contains("Entrada finalizada. Saliendo de la aplicación."));
        assertFalse(resultado.contains("Exception in thread"));
        assertFalse(resultado.contains("at cl.empresa.gestion"));
    }
}