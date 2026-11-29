// bagian Gyan
package aetheria.controller;

import aetheria.model.character.Hero;
import aetheria.model.character.Mimic;
import aetheria.model.character.Monster;
import aetheria.model.exception.GameException;
import aetheria.model.item.Item;
import aetheria.model.item.Potion;
import aetheria.service.BattleManager;
import aetheria.util.Validator;
import aetheria.view.ConsoleView;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Controller pertarungan yang menghubungkan ConsoleView dengan BattleManager.
 * Mengatur alur giliran, menangkap GameException, dan menampilkan log battle.
 */
public class BattleController {

    private final ConsoleView view;
    private final BattleManager battle;

    public BattleController(ConsoleView view, BattleManager battle) {
        this.view = Validator.requireNonNull(view, "view");
        this.battle = Validator.requireNonNull(battle, "battle");
    }

    /**
     * Menjalankan pertarungan turn-based sampai salah satu karakter kalah.
     *
     * @return true jika hero menang, false jika hero kalah atau input berakhir
     */
    public boolean runBattle(Hero hero, Monster monster) {
        battle.start(hero, monster);

        // Tampilkan adegan pembuka khusus bila lawan adalah Mimic.
        if (monster instanceof Mimic mimic) {
            view.showMessage("");
            view.showMessage(mimic.getIntroScene(hero));
        }

        view.showMessage("\n=== Pertarungan Dimulai: " + hero.getName()
                + " vs " + monster.getName() + " ===");

        try {
            while (!battle.isOver()) {
                view.showBattleStatus(hero, monster);
                playerTurn();
                if (battle.isOver()) {
                    break;
                }
                monsterTurn();
            }
        } catch (NoSuchElementException endOfInput) {
            // Menghentikan pertarungan dengan aman saat stream input console berakhir.
        }

        boolean heroWon = battle.isHeroWinner();
        battle.finish();

        if (heroWon) {
            view.showMessage("\nKemenangan! " + monster.getName() + " berhasil dikalahkan.");
        } else if (!hero.isAlive()) {
            view.showMessage("\n" + hero.getName() + " tumbang dalam pertarungan...");
        }
        return heroWon;
    }

    // ─── Pengaturan giliran hero dan monster ────────────────────────────────

    /** Menangani giliran hero: cek status ROOT, eksekusi aksi pilihan, dan tick status akhir giliran. */
    private void playerTurn() {
        Hero hero = battle.getHero();
        if (!battle.processTurnStart(hero)) {
            view.showMessage(hero.getName() + " terkena ROOT dan melewatkan gilirannya!");
        } else {
            boolean actionTaken = false;
            while (!actionTaken) {
                view.showBattleMenu(hero);
                try {
                    int choice = view.readInt(1, 3);
                    if (choice == 1) {
                        view.showMessage(battle.playerAttack());
                        actionTaken = true;
                    } else if (choice == 2) {
                        view.showMessage(battle.playerSkill());
                        actionTaken = true;
                    } else {
                        actionTaken = chooseAndUsePotion(hero);
                    }
                } catch (GameException exception) {
                    view.showError(exception.getMessage());
                }
            }
        }

        if (!battle.isOver()) {
            String endLog = battle.processTurnEnd(hero);
            if (!endLog.isBlank()) {
                view.showMessage(endLog);
            }
        }
    }

    /** Menangani giliran monster: cek status ROOT, jalankan aksi monster, dan tick status akhir giliran. */
    private void monsterTurn() {
        Monster monster = battle.getMonster();
        if (!battle.processTurnStart(monster)) {
            view.showMessage(monster.getName() + " terkena ROOT dan melewatkan gilirannya!");
        } else {
            view.showMessage(battle.monsterTurn());
        }

        if (!battle.isOver()) {
            String endLog = battle.processTurnEnd(monster);
            if (!endLog.isBlank()) {
                view.showMessage(endLog);
            }
        }
    }

    /** Menampilkan daftar potion yang tersedia di inventory agar pemain dapat memilihnya saat battle. */
    private boolean chooseAndUsePotion(Hero hero) throws GameException {
        List<Item> consumables = hero.getInventory().getConsumables();
        if (consumables.isEmpty()) {
            view.showError("Tidak ada potion di inventory.");
            return false;
        }

        view.showMessage("\n== Pilih Potion ==");
        for (int index = 0; index < consumables.size(); index++) {
            Item item = consumables.get(index);
            view.showMessage((index + 1) + ". " + item.getName() + " - " + item.getDescription());
        }
        view.showMessage("0. Batal");

        int selected = view.readInt(0, consumables.size());
        if (selected == 0) {
            return false;
        }

        Item chosen = consumables.get(selected - 1);
        if (!(chosen instanceof Potion potion)) {
            view.showError("Item yang dipilih bukan potion.");
            return false;
        }

        view.showMessage(battle.playerUsePotion(potion));
        return true;
    }
}
