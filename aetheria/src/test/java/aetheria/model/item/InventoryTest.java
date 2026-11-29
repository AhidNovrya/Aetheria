package aetheria.model.item;

import aetheria.controller.InventoryController;
import aetheria.model.character.Fighter;
import aetheria.model.character.Hero;
import aetheria.model.enums.HeroRace;
import aetheria.model.exception.InventoryFullException;
import aetheria.model.exception.ItemNotUsableException;
import aetheria.util.Dice;
import aetheria.util.GameConstants;
import aetheria.view.ConsoleView;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InventoryTest {
    private final Hero hero = new Fighter("Petualang", HeroRace.HUMAN);
    private final Inventory inventory = hero.getInventory();

    @Test
    void batasKapasitasDihormatiDanSlotBisaDipakaiLagi() throws Exception {
        Potion first = new Potion("Potion", 10);
        inventory.addItem(first);
        for (int index = 1; index < GameConstants.MAX_INVENTORY; index++) {
            inventory.addItem(new Potion("Potion", 10));
        }

        assertTrue(inventory.isFull());
        Potion drop = new Potion("Drop monster", 5);
        assertThrows(InventoryFullException.class, () -> inventory.addItem(drop));
        assertEquals(GameConstants.MAX_INVENTORY, inventory.size());

        assertTrue(inventory.removeItem(first));
        inventory.addItem(drop);
        assertTrue(inventory.getItems().contains(drop));
    }

    @Test
    void senjataMengubahSeranganHeroDanBisaDigantiAtauDilepas() throws Exception {
        int baseAttack = hero.getAttackBonus();
        Weapon sword = new Weapon("Pedang", 2, 6, 3);
        Weapon axe = new Weapon("Kapak", 1, 8, 1);
        inventory.addItem(sword);
        inventory.addItem(axe);

        assertArrayEquals(new int[]{1, 4}, inventory.getEquippedDamageDice());
        inventory.useItem(sword, hero);
        assertEquals(baseAttack + 3, hero.getAttackBonus());
        assertSame(sword, inventory.getEquippedWeapon());
        assertArrayEquals(new int[]{2, 6}, inventory.getEquippedDamageDice());
        assertEquals(2, inventory.size());

        int modifier = Math.max(0, hero.getModifier(hero.getHeroClass().getPrimaryAbility()));
        Dice.setSeed(42);
        int expectedRoll = Dice.roll(4, 6) + modifier;
        Dice.setSeed(42);
        assertEquals(expectedRoll, hero.rollDamage(true));

        inventory.useItem(axe, hero);
        assertEquals(baseAttack + 1, hero.getAttackBonus());
        assertSame(axe, inventory.getEquippedWeapon());
        assertTrue(inventory.removeItem(sword));
        assertSame(axe, inventory.getEquippedWeapon());
        assertTrue(inventory.removeItem(axe));
        assertNull(inventory.getEquippedWeapon());
        assertEquals(baseAttack, hero.getAttackBonus());
        assertArrayEquals(new int[]{1, 4}, inventory.getEquippedDamageDice());
    }

    @Test
    void potionHanyaDihapusSetelahBerhasilMemulihkanHp() throws Exception {
        Potion potion = new Potion("Potion", 20);
        Potion spare = new Potion("Potion", 20);
        inventory.addItem(potion);
        inventory.addItem(spare);

        assertThrows(ItemNotUsableException.class, () -> inventory.useItem(potion, hero));
        assertEquals(2, inventory.size());

        hero.takeDamage(4);
        inventory.useItem(potion, hero);
        assertEquals(hero.getMaxHp(), hero.getHp());
        assertEquals(List.of(spare), inventory.getConsumables());
        assertThrows(ItemNotUsableException.class, () -> inventory.useItem(potion, hero));

        hero.takeDamage(hero.getHp());
        assertThrows(ItemNotUsableException.class, () -> inventory.useItem(spare, hero));
        assertEquals(0, hero.getHp());
        assertEquals(1, inventory.size());
    }

    @Test
    void inventoryMelindungiKoleksiDanKepemilikanItem() throws Exception {
        Weapon sword = new Weapon("Z Pedang", 1, 6, 2);
        Potion potion = new Potion("A Potion", 10);
        inventory.addItem(sword);
        List<Item> snapshot = inventory.getItems();
        inventory.addItem(potion);

        assertEquals(List.of(sword), snapshot);
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(potion));
        assertEquals(List.of(potion, sword), inventory.getSortedItems(Comparator.comparing(Item::getName)));
        assertEquals(List.of(sword, potion), inventory.getItems());
        assertThrows(IllegalArgumentException.class, () -> inventory.addItem(potion));

        Hero other = new Fighter("Teman", HeroRace.HUMAN);
        assertThrows(ItemNotUsableException.class, () -> inventory.useItem(sword, other));
        assertThrows(ItemNotUsableException.class, () -> other.getInventory().equipWeapon(sword));
        assertNull(inventory.getEquippedWeapon());
        assertNull(other.getInventory().getEquippedWeapon());
    }

    @Test
    void menuMenanganiInputSalahDanMenjalankanEfekItem() throws Exception {
        inventory.addItem(new Weapon("Pedang", 1, 6, 2));
        inventory.addItem(new Potion("Potion", 12));
        hero.takeDamage(5);
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try (ConsoleView view = new ConsoleView(new Scanner(" 9\nabc\n1\n2\n0\n"),
                new PrintStream(output, true, StandardCharsets.UTF_8))) {
            new InventoryController(view).open(hero);
        }

        String menu = output.toString(StandardCharsets.UTF_8);
        assertTrue(menu.contains("Masukkan angka dari 0 sampai 2"));
        assertTrue(menu.contains("Pedang terpasang."));
        assertTrue(menu.contains("[Terpasang]"));
        assertTrue(menu.contains("Potion memulihkan 5 HP."));
        assertEquals(hero.getMaxHp(), hero.getHp());
        assertEquals(1, inventory.size());
    }

    @Test
    void menuInventoryKosongKembaliKetikaInputBerakhir() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (ConsoleView view = new ConsoleView(new Scanner(""),
                new PrintStream(output, true, StandardCharsets.UTF_8))) {
            new InventoryController(view).open(hero);
        }
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Inventory kosong."));
    }

    @Test
    void atributItemYangTidakValidDitolak() {
        assertThrows(IllegalArgumentException.class, () -> new Potion(" ", 10));
        assertThrows(IllegalArgumentException.class, () -> new Potion("Potion", 0));
        assertThrows(IllegalArgumentException.class, () -> new Weapon("Pedang", 0, 6, 1));
        assertThrows(IllegalArgumentException.class, () -> new Weapon("Pedang", 1, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Weapon("Pedang", 1, 6, -1));
    }
}
