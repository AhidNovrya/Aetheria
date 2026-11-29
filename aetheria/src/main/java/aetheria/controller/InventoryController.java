package aetheria.controller;

import aetheria.model.character.Hero;
import aetheria.model.exception.GameException;
import aetheria.model.exception.ItemNotUsableException;
import aetheria.model.item.Inventory;
import aetheria.model.item.Item;
import aetheria.view.ConsoleView;
import java.util.List;
import java.util.NoSuchElementException;

/** Menangani pilihan item pada menu inventory. */
public class InventoryController {
    private final ConsoleView view;

    public InventoryController(ConsoleView view) {
        this.view = view;
    }

    public void open(Hero hero) {
        Inventory inventory = hero.getInventory();
        while (true) {
            view.showMessage("HP " + hero.getHp() + "/" + hero.getMaxHp()
                    + " | Bonus senjata +" + inventory.getWeaponBonus());
            view.showInventory(inventory);
            List<Item> items = inventory.getItems();

            try {
                int choice = view.readInt(0, items.size());
                if (choice == 0) {
                    return;
                }
                useOrEquip(hero, items.get(choice - 1));
            } catch (GameException exception) {
                view.showError(exception.getMessage());
            } catch (NoSuchElementException endOfInput) {
                return;
            }
        }
    }

    private void useOrEquip(Hero hero, Item item) throws ItemNotUsableException {
        Inventory inventory = hero.getInventory();
        int previousHp = hero.getHp();
        inventory.useItem(item, hero);
        if (item == inventory.getEquippedWeapon()) {
            view.showMessage(item.getName() + " terpasang.");
        } else if (hero.getHp() > previousHp) {
            view.showMessage(item.getName() + " memulihkan " + (hero.getHp() - previousHp) + " HP.");
        } else {
            view.showMessage(item.getName() + " digunakan.");
        }
    }
}
