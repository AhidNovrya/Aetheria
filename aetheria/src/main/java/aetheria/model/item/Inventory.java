package aetheria.model.item;

import aetheria.model.character.Hero;
import aetheria.model.exception.InventoryFullException;
import aetheria.model.exception.ItemNotUsableException;
import aetheria.util.GameConstants;
import aetheria.util.Validator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Tas hero dengan kapasitas tetap dan satu slot senjata aktif. */
public class Inventory {
    private final List<Item> items = new ArrayList<>();
    private Weapon equippedWeapon;

    public void addItem(Item item) throws InventoryFullException {
        Validator.requireNonNull(item, "item");
        if (indexOfItem(item) >= 0) {
            throw new IllegalArgumentException("Item ini sudah ada di inventory.");
        }
        if (isFull()) {
            throw new InventoryFullException(item.getName());
        }
        items.add(item);
    }

    public boolean removeItem(Item item) {
        int index = indexOfItem(item);
        if (index < 0) {
            return false;
        }
        items.remove(index);
        if (item == equippedWeapon) {
            equippedWeapon = null;
        }
        return true;
    }

    public List<Item> getItems() {
        return List.copyOf(items);
    }

    public List<Item> getConsumables() {
        return items.stream().filter(Item::isConsumable).toList();
    }

    public List<Item> getSortedItems(Comparator<Item> comparator) {
        Validator.requireNonNull(comparator, "comparator");
        return items.stream().sorted(comparator).toList();
    }

    public void useItem(Item item, Hero hero) throws ItemNotUsableException {
        if (hero == null || hero.getInventory() != this) {
            throw new ItemNotUsableException("Item hanya dapat digunakan oleh pemilik inventory ini.");
        }
        if (indexOfItem(item) < 0) {
            throw new ItemNotUsableException("Item tidak ada di inventory.");
        }
        if (!hero.isAlive()) {
            throw new ItemNotUsableException("Hero yang sudah kalah tidak dapat menggunakan item.");
        }

        item.use(hero);
        if (item.isConsumable()) {
            removeItem(item);
        }
    }

    public void equipWeapon(Weapon weapon) throws ItemNotUsableException {
        if (indexOfItem(weapon) < 0) {
            throw new ItemNotUsableException("Senjata harus ada di inventory sebelum dipasang.");
        }
        equippedWeapon = weapon;
    }

    public Weapon getEquippedWeapon() {
        return equippedWeapon;
    }

    public int getWeaponBonus() {
        return equippedWeapon == null ? 0 : equippedWeapon.getBonusAttack();
    }

    public int[] getEquippedDamageDice() {
        if (equippedWeapon == null) {
            return new int[]{1, 4};
        }
        return new int[]{equippedWeapon.getDamageDiceCount(), equippedWeapon.getDamageDieSides()};
    }

    public boolean isFull() {
        return size() >= GameConstants.MAX_INVENTORY;
    }

    public int size() {
        return items.size();
    }

    private int indexOfItem(Item item) {
        for (int index = 0; index < items.size(); index++) {
            if (items.get(index) == item) {
                return index;
            }
        }
        return -1;
    }
}
