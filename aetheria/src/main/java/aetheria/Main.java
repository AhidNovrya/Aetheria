// bagian Gyan
package aetheria;

import aetheria.controller.GameController;
import aetheria.view.ConsoleView;

import java.util.Scanner;

/** Entry point utama untuk menjalankan permainan console Aetheria. */
public class Main {
    public static void main(String[] args) {
        try (ConsoleView view = new ConsoleView(new Scanner(System.in))) {
            GameController game = new GameController(view);
            game.start();
        }
    }
}
