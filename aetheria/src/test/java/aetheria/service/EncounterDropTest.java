package aetheria.service;

import aetheria.model.character.Fighter;
import aetheria.model.character.Monster;
import aetheria.model.enums.HeroRace;
import aetheria.model.enums.MonsterType;
import aetheria.model.exception.InventoryFullException;
import aetheria.model.item.Inventory;
import aetheria.model.item.Item;
import aetheria.model.item.Potion;
import aetheria.model.item.Weapon;
import aetheria.util.GameConstants;
import java.util.Random;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EncounterDropTest {
    @Test
    void undianDropHanyaUntukMonsterYangKalah() {
        EncounterManager encounters = encounterWithRoll(0);
        Monster monster = encounters.generateMonster(MonsterType.SLIME, 1);
        assertNull(encounters.rollDrop(monster));

        monster.takeDamage(monster.getHp());
        EncounterManager exactThreshold = encounterWithRoll(GameConstants.DROP_CHANCE);
        assertNull(exactThreshold.rollDrop(monster));
        assertInstanceOf(Potion.class, encounters.rollDrop(monster));
    }

    @Test
    void semuaMonsterMenghasilkanInstanceItemBaru() {
        EncounterManager encounters = encounterWithRoll(0);
        for (MonsterType type : MonsterType.values()) {
            Monster monster = encounters.generateMonster(type, 1);
            monster.takeDamage(monster.getHp());
            Item drop = encounters.rollDrop(monster);
            assertNotNull(drop, type.toString());
            assertNotSame(drop, encounters.rollDrop(monster));
        }
    }

    @Test
    void dropDapatDipasangDanInventoryPenuhMenolaknya() throws Exception {
        EncounterManager encounters = encounterWithRoll(0);
        Monster monster = encounters.generateMonster(MonsterType.MIMIC, 1);
        monster.takeDamage(monster.getHp());
        Weapon weapon = assertInstanceOf(Weapon.class, encounters.rollDrop(monster));
        Fighter hero = new Fighter("Petualang", HeroRace.HUMAN);
        Inventory inventory = hero.getInventory();

        inventory.addItem(weapon);
        inventory.useItem(weapon, hero);
        assertSame(weapon, inventory.getEquippedWeapon());

        while (!inventory.isFull()) {
            inventory.addItem(encounters.rollDrop(monster));
        }
        assertThrows(InventoryFullException.class, () -> inventory.addItem(encounters.rollDrop(monster)));
        assertSame(weapon, inventory.getEquippedWeapon());
        assertEquals(GameConstants.MAX_INVENTORY, inventory.size());
    }

    private EncounterManager encounterWithRoll(double roll) {
        return new EncounterManager(new Random() {
            @Override
            public double nextDouble() {
                return roll;
            }
        });
    }
}
