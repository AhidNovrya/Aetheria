package aetheria.view;

import aetheria.model.exception.InvalidInputException;
import aetheria.model.item.Inventory;
import aetheria.model.item.Item;
import aetheria.util.GameConstants;
import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;
// bagian Gyan
import aetheria.model.character.Character;
import aetheria.model.character.Hero;
import aetheria.model.character.Monster;
import aetheria.model.enums.Ability;
import aetheria.model.enums.FormType;
import aetheria.model.enums.HeroClass;
import aetheria.model.enums.HeroRace;
import aetheria.model.enums.StatusType;
import aetheria.model.item.Weapon;
import java.util.ArrayList;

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

    // bagian Gyan
    // ─── Tampilan menu utama, pembuatan hero, dan battle ────────────────────

    /** Menampilkan daftar pilihan pada menu utama permainan. */
    public void showMainMenu() {
        output.println();
        output.println("== Menu Utama Aetheria ==");
        output.println("1. Lihat Status Hero");
        output.println("2. Explore / Battle");
        output.println("3. Inventory");
        output.println("4. Quest Board");
        output.println("5. Keluar");
    }

    /** Menampilkan status lengkap hero termasuk atribut D&D dan senjata terpasang. */
    public void showHeroStatus(Hero hero) {
        Weapon weapon = hero.getInventory().getEquippedWeapon();
        String weaponInfo = weapon == null
                ? "Tidak ada (dadu dasar 1d4)"
                : weapon.getName() + " (" + weapon.getDescription() + ")";
        String nextLevelInfo = hero.getLevel() >= GameConstants.MAX_LEVEL
                ? "MAX"
                : hero.getExpToNextLevel() + " EXP lagi";

        output.println();
        output.println("== Status Hero ==");
        output.printf("Nama      : %s (%s - %s)%n",
                hero.getName(), hero.getHeroClass().getDisplayName(), hero.getRace().getDisplayName());
        output.printf("Level     : %d | EXP: %d (Level berikutnya: %s)%n",
                hero.getLevel(), hero.getExp(), nextLevelInfo);
        output.printf("HP        : %d/%d | AC: %d | Attack Bonus: +%d%n",
                hero.getHp(), hero.getMaxHp(), hero.getArmorClass(), hero.getAttackBonus());
        output.printf("Gold      : %d | Skill: %s%n", hero.getGold(), hero.getSkillName());
        output.printf("Senjata   : %s%n", weaponInfo);
        output.println("Atribut   : " + formatAbilities(hero));
    }

    /** Menampilkan daftar 12 class hero yang dapat dipilih pemain. */
    public void showClassMenu() {
        HeroClass[] classes = HeroClass.values();
        output.println();
        output.println("== Pilih Class Hero ==");
        for (int index = 0; index < classes.length; index++) {
            HeroClass heroClass = classes[index];
            output.printf("%2d. %-10s (Hit Die: d%d | Primary: %s)%n",
                    index + 1, heroClass.getDisplayName(), heroClass.getHitDie(), heroClass.getPrimaryAbility());
        }
    }

    /** Menampilkan daftar ras hero beserta bonus rasnya. */
    public void showRaceMenu() {
        HeroRace[] races = HeroRace.values();
        output.println();
        output.println("== Pilih Ras Hero ==");
        for (int index = 0; index < races.length; index++) {
            HeroRace race = races[index];
            output.printf("%d. %-6s (%s)%n", index + 1, race.getDisplayName(), formatRaceBonus(race));
        }
    }

    /** Menampilkan ringkasan kondisi hero dan monster selama pertarungan. */
    public void showBattleStatus(Hero hero, Monster monster) {
        output.println();
        output.println("== Kondisi Pertarungan ==");
        output.println(formatCombatantLine("Hero   ", hero));
        output.println(formatCombatantLine("Monster", monster));
    }

    /** Menampilkan menu aksi yang dapat diambil pemain pada gilirannya. */
    public void showBattleMenu(Hero hero) {
        String skillState = hero.isSkillUsed() ? " [Sudah dipakai]" : "";
        int potionCount = hero.getInventory().getConsumables().size();

        output.println();
        output.println("Pilih Aksi:");
        output.println("1. Serangan Biasa");
        output.printf("2. Special Skill: %s%s%n", hero.getSkillName(), skillState);
        output.printf("3. Gunakan Potion (%d tersedia)%n", potionCount);
    }

    // TODO integrasi QuestManager (bagian Fergie): showQuestBoard(QuestManager qm)

    private String formatAbilities(Hero hero) {
        StringBuilder sb = new StringBuilder();
        Ability[] abilities = Ability.values();
        for (int i = 0; i < abilities.length; i++) {
            Ability ability = abilities[i];
            int score = hero.getAbilityScore(ability);
            int mod = hero.getModifier(ability);
            if (i > 0) {
                sb.append(" | ");
            }
            sb.append(ability.name()).append(' ').append(score)
                    .append(" (").append(mod >= 0 ? "+" : "").append(mod).append(')');
        }
        return sb.toString();
    }

    private String formatRaceBonus(HeroRace race) {
        List<String> bonuses = new ArrayList<>();
        boolean allPlusOne = true;
        for (Ability ability : Ability.values()) {
            int bonus = race.getBonusFor(ability);
            if (bonus != 1) {
                allPlusOne = false;
            }
            if (bonus > 0) {
                bonuses.add("+" + bonus + " " + ability.name());
            }
        }
        if (allPlusOne) {
            return "+1 ke semua atribut";
        }
        return String.join(", ", bonuses);
    }

    private String formatCombatantLine(String label, Character actor) {
        List<String> activeStatuses = new ArrayList<>();
        for (StatusType status : StatusType.values()) {
            if (actor.hasStatus(status)) {
                activeStatuses.add(status.name());
            }
        }
        String formInfo = actor.getForm() == FormType.NORMAL ? "" : " | Form: " + actor.getForm();
        String statusInfo = activeStatuses.isEmpty() ? "" : " | Status: " + String.join(", ", activeStatuses);
        return String.format("%s: %s | HP: %d/%d | AC: %d%s%s",
                label, actor.getName(), actor.getHp(), actor.getMaxHp(),
                actor.getArmorClass(), formInfo, statusInfo);
    }
}
