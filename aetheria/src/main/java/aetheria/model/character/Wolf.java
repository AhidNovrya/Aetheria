/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aetheria.model.character;

import aetheria.model.ability.PhysicalSkillUser;
import aetheria.model.ability.StatusInflictor;
import aetheria.model.enums.Ability;
import aetheria.model.enums.MonsterType;
import aetheria.model.enums.StatusType;
import aetheria.util.Dice;

import java.util.EnumMap;

/** Wolf: pemburu cepat yang bisa menjatuhkan lawannya. */
public class Wolf extends Monster implements PhysicalSkillUser, StatusInflictor {

    private static final String SKILL_NAME = "Rending Bite";

    /** Roll d20 minimal segini agar gigitan menjatuhkan target (30%). */
    private static final int KNOCKDOWN_THRESHOLD = 15;

    public Wolf(int heroLevel) {
        super("Wolf",
              scores(),
              scale(13, heroLevel),          // HP
              12 + tier(heroLevel),          // AC
              3 + tier(heroLevel),           // attack bonus
              1, 8, 1 + tier(heroLevel),     // dadu damage: 1d8 + bonus
              scale(55, heroLevel),          // EXP
              scale(6, heroLevel),           // gold
              MonsterType.WOLF);
    }

    /** Skor kemampuan Wolf (ala D&D 5e): gesit dan tangguh. */
    private static EnumMap<Ability, Integer> scores() {
        EnumMap<Ability, Integer> s = new EnumMap<>(Ability.class);
        s.put(Ability.STR, 12);
        s.put(Ability.DEX, 15);
        s.put(Ability.CON, 12);
        s.put(Ability.INT, 3);
        s.put(Ability.WIS, 12);
        s.put(Ability.CHA, 6);
        return s;
    }

    /** Tingkat kekuatan: naik 1 setiap 4 level hero. */
    private static int tier(int heroLevel) {
        return (Math.max(1, heroLevel) - 1) / 4;
    }

    /** Gigit, lalu ada peluang menjatuhkan target bila belum kena ROOT. */
    @Override
    public String useSkill(Character target) {
        String result = performPhysicalSkill(target);
        if (!target.hasStatus(StatusType.ROOT) && Dice.d20() >= KNOCKDOWN_THRESHOLD) {
            result += "\n" + applyStatus(target);
        }
        return result;
    }

    @Override
    public String performPhysicalSkill(Character target) {
        int damage = Dice.roll(2, 4) + getModifier(Ability.DEX);
        int actual = target.takeDamage(Math.max(0, damage));
        return getName() + " mengoyak " + target.getName() + " dengan "
             + SKILL_NAME + " - damage: " + actual;
    }

    @Override
    public String applyStatus(Character target) {
        target.addStatus(StatusType.ROOT, 1);
        return getName() + " menjatuhkan " + target.getName()
             + "! Status ROOT selama 1 giliran.";
    }
}
