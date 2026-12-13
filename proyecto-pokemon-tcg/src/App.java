import java.util.Scanner;
import javax.swing.SwingUtilities;
import vista.VistaConsola;
import vista.VistaGUI;
import vista.VistaJuego;

public class App {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Selecciona el modo de juego:");
        System.out.println("1. Consola");
        System.out.println("2. Interfaz Grafica (GUI)");

        int modo = leerModo(scanner);

        if (modo == 1) {
            VistaJuego vista = new VistaConsola(scanner);
            vista.iniciar();
        } else {
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    VistaJuego vista = new VistaGUI();
                    vista.iniciar();
                }
            });
        }
    }

    private static int leerModo(Scanner scanner) {
        while (true) {
            System.out.print("> ");
            if (!scanner.hasNextLine()) {
                return 1;
            }
            String entrada = scanner.nextLine().trim();
            if ("1".equals(entrada) || "consola".equalsIgnoreCase(entrada)) {
                return 1;
            }
            if ("2".equals(entrada) || "gui".equalsIgnoreCase(entrada)) {
                return 2;
            }
            System.out.println("Opcion invalida. Escribe 1 para Consola o 2 para GUI.");
        }
    }
}
