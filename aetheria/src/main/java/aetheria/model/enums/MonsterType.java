/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package aetheria.model.enums;

/** Jenis monster yang ada di Aetheria. */
public enum MonsterType {
    SLIME("Slime"),
    GOBLIN("Goblin"),
    MIMIC("Mimic"),
    SKELETON("Skeleton"),
    WOLF("Wolf");

    private final String displayName;

    MonsterType(String displayName) {
        this.displayName = displayName;
    }

    /** Nama yang ditampilkan ke pemain. */
    public String getDisplayName() {
        return displayName;
    }
}
