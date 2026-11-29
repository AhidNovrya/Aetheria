package aetheria.view;

import aetheria.model.exception.InvalidInputException;
import aetheria.model.item.Inventory;
import aetheria.model.item.Item;
import aetheria.util.GameConstants;
import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

/** Input dan tampilan permainan console. */
public class ConsoleView implements AutoCloseable {
    private final Scanner scanner;
    private final PrintStream output;

    public ConsoleView(Scanner scanner) {
        this(scanner, System.out);
    }

    public ConsoleView(Scanner scanner, PrintStream output) {
        this.scanner = scanner;
        this.output = output;
    }

    public int readInt(int min, int max) throws InvalidInputException {
        String input = readLine("Pilihan: ");
        int number;
        try {
            number = Integer.parseInt(input.strip());
        } catch (NumberFormatException exception) {
            throw new InvalidInputException(min, max);
        }
        if (number < min || number > max) {
            throw new InvalidInputException(min, max);
        }
        return number;
    }

    public String readLine(String prompt) {
        output.print(prompt);
        output.flush();
        return scanner.nextLine();
    }

    public void showInventory(Inventory inventory) {
        List<Item> items = inventory.getItems();
        output.printf("%n== Inventory (%d/%d) ==%n", items.size(), GameConstants.MAX_INVENTORY);
        if (items.isEmpty()) {
            showMessage("Inventory kosong.");
        }
        for (int index = 0; index < items.size(); index++) {
            Item item = items.get(index);
            String equipped = item == inventory.getEquippedWeapon() ? " [Terpasang]" : "";
            output.printf("%d. %s%s - %s%n", index + 1, item.getName(), equipped, item.getDescription());
        }
        showMessage("0. Kembali");
    }

    public void showMessage(String message) {
        output.println(message);
    }

    public void showError(String message) {
        output.println("! " + message);
    }

    @Override
    public void close() {
        scanner.close();
    }
}
