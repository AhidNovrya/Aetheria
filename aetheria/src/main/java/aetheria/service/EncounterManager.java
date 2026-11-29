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
import aetheria.util.Validator;

import java.util.Random;

/** Membuat monster untuk encounter sesuai tipe dan level hero. */
public class EncounterManager {

    private final Random random;

    public EncounterManager() {
        this(new Random());
    }

    /** Constructor tambahan (di luar UML) agar tes bisa memakai Random ber-seed. */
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
}