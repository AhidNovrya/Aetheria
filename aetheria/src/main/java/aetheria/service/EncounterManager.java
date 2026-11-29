/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aetheria.service;

import aetheria.model.character.Goblin;
import aetheria.model.character.Mimic;
import aetheria.model.character.Monster;
import aetheria.model.character.Skeleton;
import aetheria.model.character.Slime;
import aetheria.model.character.Wolf;
import aetheria.model.enums.MonsterType;
import aetheria.model.item.Item;
import aetheria.model.item.Potion;
import aetheria.model.item.Weapon;
import aetheria.util.GameConstants;
import aetheria.util.Validator;

import java.util.Random;

/** Membuat monster untuk encounter sesuai tipe dan level hero. */
public class EncounterManager {

    private final Random random;

    public EncounterManager() {
        this(new Random());
    }

    /** Menerima Random agar encounter dan drop dapat diuji secara deterministik. */
    public EncounterManager(Random random) {
        this.random = Validator.requireNonNull(random, "random");
    }

    /** Membuat monster sesuai tipe, dengan stat diskalakan menurut level hero. */
    public Monster generateMonster(MonsterType type, int heroLevel) {
        Validator.requireNonNull(type, "type");
        switch (type) {
            case SLIME:    return new Slime(heroLevel);
            case GOBLIN:   return new Goblin(heroLevel);
            case MIMIC:    return new Mimic(heroLevel);
            case SKELETON: return new Skeleton(heroLevel);
            case WOLF:     return new Wolf(heroLevel);
            default:
                throw new IllegalArgumentException("Tipe monster tidak dikenal: " + type);
        }
    }

    /** Memilih tipe monster secara acak lalu membuatnya. */
    public Monster generateRandomMonster(int heroLevel) {
        MonsterType[] types = MonsterType.values();
        MonsterType picked = types[random.nextInt(types.length)];
        return generateMonster(picked, heroLevel);
    }

    /** Mengundi satu drop setelah kemenangan. Mengembalikan null bila tidak ada drop. */
    public Item rollDrop(Monster monster) {
        Validator.requireNonNull(monster, "monster");
        if (monster.isAlive() || random.nextDouble() >= GameConstants.DROP_CHANCE) {
            return null;
        }

        return switch (monster.getType()) {
            case SLIME -> new Potion("Potion Slime", 8);
            case GOBLIN -> new Weapon("Pedang Goblin", 1, 6, 1);
            case MIMIC -> new Weapon("Pedang Harta Mimic", 1, 8, 2);
            case SKELETON -> new Weapon("Pedang Tulang", 1, 8, 1);
            case WOLF -> new Potion("Potion Pemburu", 12);
        };
    }
}
