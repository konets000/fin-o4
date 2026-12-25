package cl.empresa.gestion.app;

import cl.empresa.gestion.excepciones.FinEntradaException;
import cl.empresa.gestion.servicio.Empresa;
import java.time.Clock;
import java.util.Scanner;

/** Punto de entrada público de la aplicación de gestión de colaboradores. */
public final class Main {
    private Main() {
        // La aplicación se inicia mediante el método estático main.
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        try {
            MenuConsola menu = new MenuConsola(
                    scanner,
                    System.out,
                    new Empresa(),
                    Clock.systemDefaultZone()
            );
            menu.ejecutar();
        } catch (FinEntradaException excepcion) {
            System.out.println();
            System.out.println("Entrada finalizada. Saliendo de la aplicación.");
        } finally {
            scanner.close();
        }
    }
}