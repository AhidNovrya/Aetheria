package aetheria;

import aetheria.controller.InventoryController;
import aetheria.model.character.Fighter;
import aetheria.model.character.Hero;
import aetheria.model.enums.HeroRace;
import aetheria.model.exception.InventoryFullException;
import aetheria.model.item.Inventory;
import aetheria.model.item.Potion;
import aetheria.model.item.Weapon;
import aetheria.view.ConsoleView;
import java.util.Scanner;

/** Demo console mandiri untuk mencoba Inventory dan Equipment. */
public class InventoryDemo {
    public static void main(String[] args) {
        try (ConsoleView view = new ConsoleView(new Scanner(System.in))) {
            Hero hero = new Fighter("Petualang", HeroRace.HUMAN);
            Inventory inventory = hero.getInventory();
            hero.takeDamage(4);
            inventory.addItem(new Weapon("Pedang Latihan", 1, 6, 1));
            inventory.addItem(new Weapon("Kapak Penjaga", 1, 8, 2));
            inventory.addItem(new Potion("Potion Pemulihan", 8));
            inventory.addItem(new Potion("Potion Pemulihan", 8));
            new InventoryController(view).open(hero);
        } catch (InventoryFullException exception) {
            throw new IllegalStateException("Item awal demo melebihi kapasitas inventory.", exception);
        }
    }
}
