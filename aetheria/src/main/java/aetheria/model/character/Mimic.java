/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aetheria.model.character;

import aetheria.model.ability.LifeStealer;
import aetheria.model.ability.PhysicalSkillUser;
import aetheria.model.ability.Shapeshifter;
import aetheria.model.ability.StatusInflictor;
import aetheria.model.enums.Ability;
import aetheria.model.enums.FormType;
import aetheria.model.enums.MonsterType;
import aetheria.model.enums.StatusType;
import aetheria.util.Dice;

import java.util.EnumMap;

/**
 * Mimic: monster penipu yang menyamar dan bisa menyerap HP.
 *
 * MODIFIKASI DI LUAR .puml (signature method UML tidak diubah):
 * 1. Saat HP turun hingga DESPERATION_PERCENT atau kurang, Mimic berubah
 *    wujud menyerupai hero lalu menyerang sekali hingga hero tersisa 1 HP.
 *    Hanya terjadi sekali per battle.
 * 2. getIntroScene(hero) menyediakan teks adegan pembuka (kawan palsu yang
 *    ternyata Mimic). Method ini hanya mengembalikan String; pemanggilnya
 *    (Game/BattleManager) yang menampilkannya sebelum battle.
 */
public class Mimic extends Monster
        implements PhysicalSkillUser, Shapeshifter, LifeStealer, StatusInflictor {

    private static final String SKILL_NAME = "Mimic Bite";

    /** Ambang HP (persen) untuk serangan putus asa. Ubah ke 20 bila mau. */
    private static final int DESPERATION_PERCENT = 20;

    /** Penyamaran yang bisa dipilih Mimic sebelum menampakkan diri. */
    private static final String[] DISGUISES =
            {"kakek tua", "penjaga gerbang", "pedagang keliling"};

    private boolean desperationUsed;

    public Mimic(int heroLevel) {
        super("Mimic",
              scores(),
              scale(20, heroLevel),          // HP
              12 + tier(heroLevel),          // AC
              4 + tier(heroLevel),           // attack bonus
              1, 8, 2 + tier(heroLevel),     // dadu damage: 1d8 + bonus
              scale(80, heroLevel),          // EXP
              scale(25, heroLevel),          // gold
              MonsterType.MIMIC);
        this.desperationUsed = false;
    }

    /** Skor kemampuan Mimic (ala D&D 5e): kuat dan licik. */
    private static EnumMap<Ability, Integer> scores() {
        EnumMap<Ability, Integer> s = new EnumMap<>(Ability.class);
        s.put(Ability.STR, 17);
        s.put(Ability.DEX, 12);
        s.put(Ability.CON, 15);
        s.put(Ability.INT, 5);
        s.put(Ability.WIS, 13);
        s.put(Ability.CHA, 8);
        return s;
    }

    /** Tingkat kekuatan: naik 1 setiap 4 level hero. */
    private static int tier(int heroLevel) {
        return (Math.max(1, heroLevel) - 1) / 4;
    }

    private boolean isDesperate() {
        return getHp() * 100 <= getMaxHp() * DESPERATION_PERCENT;
    }

    /** Adegan pembuka sebelum battle: kawan palsu yang ternyata Mimic. */
    public String getIntroScene(Character hero) {
        String disguise = DISGUISES[Dice.roll(1, DISGUISES.length) - 1];
        return "Seorang " + disguise + " menyapa " + hero.getName()
             + ": \"Ikuti aku, ruangan terakhir ada di depan. Kamu pasti menang di sana.\"\n"
             + "Di tengah jalan, sang " + disguise + " tiba-tiba menyerang!\n"
             + hero.getName() + " berhasil menghindar!\n"
             + "Sosoknya meleleh dan menampakkan wujud asli: sebuah Mimic!";
    }

    /** Memilih kemampuan: serangan putus asa, atau acak antara gigit, serap, dan status. */
    @Override
    public String useSkill(Character target) {
        if (!desperationUsed && isDesperate() && target instanceof Hero) {
            desperationUsed = true;
            return desperateImitation((Hero) target);
        }
        int roll = Dice.roll(1, 10);
        if (roll <= 6) {
            return performPhysicalSkill(target);
        } else if (roll <= 8) {
            return drainLife(target);
        }
        return applyStatus(target);
    }

    /** Berubah menyerupai hero, lalu menyerang sampai hero tersisa 1 HP. */
    private String desperateImitation(Hero hero) {
        StringBuilder sb = new StringBuilder();
        sb.append(transform()).append('\n');
        sb.append(getName()).append(" meniru ")
          .append(hero.getHeroClass().getDisplayName()).append(" ")
          .append(hero.getName()).append(" dan melancarkan ")
          .append(hero.getSkillName()).append("!").append('\n');
        int damage = Math.max(0, hero.getHp() - 1);
        int actual = hero.takeDamage(damage);
        sb.append(hero.getName()).append(" menerima ").append(actual)
          .append(" damage dan nyaris tumbang (HP: ").append(hero.getHp()).append(")!");
        return sb.toString();
    }

    @Override
    public String performPhysicalSkill(Character target) {
        int damage = Dice.roll(2, 6) + getModifier(Ability.STR);
        int actual = target.takeDamage(Math.max(0, damage));
        return getName() + " menggigit " + target.getName() + " dengan "
             + SKILL_NAME + " - damage: " + actual;
    }

    @Override
    public String transform() {
        setForm(FormType.OBJECT, 2, 1);
        return getName() + " berubah wujud!";
    }

    @Override
    public String revertForm() {
        setForm(FormType.NORMAL, 0, 0);
        return getName() + " kembali ke wujud aslinya.";
    }

    @Override
    public String drainLife(Character target) {
        int damage = Dice.roll(1, 6) + getModifier(Ability.CON);
        int actual = target.takeDamage(Math.max(0, damage));
        int healed = heal(actual);
        return getName() + " menyerap nyawa " + target.getName()
             + " - damage: " + actual + ", memulihkan " + healed + " HP";
    }

    @Override
    public String applyStatus(Character target) {
        if (target.hasStatus(StatusType.POISON)) {
            return performPhysicalSkill(target);
        }
        target.addStatus(StatusType.POISON, 2);
        return getName() + " meracuni " + target.getName()
             + "! Status POISON selama 2 giliran.";
    }

    @Override
    public void clearBattleEffects() {
        super.clearBattleEffects();
        desperationUsed = false;
    }
}