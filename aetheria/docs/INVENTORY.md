# Inventory & Equipment Aetheria

Fitur ini mencakup tas berkapasitas 10 item, satu senjata aktif, potion pemulihan, dan menu Java Console. Senjata aktif tetap memakai satu slot tas. Saat senjata diganti, bonus serangan dan dadu damage mengikuti senjata baru. Hero tanpa senjata memakai bonus 0 dan dadu dasar 1d4.

Potion memulihkan HP sampai batas maksimum dan keluar dari tas setelah pemulihan berhasil. Jika HP penuh atau hero sudah kalah, potion tetap tersimpan. Inventory juga menolak penggunaan item dari tas lain dan penambahan item saat penuh.

## Menjalankan demo

Dari folder proyek `aetheria` dengan JDK 17 dan Maven:

```sh
mvn test
java -cp target/classes aetheria.InventoryDemo
```

Demo dimulai dengan hero yang kehilangan 4 HP, dua senjata, dan dua potion. Masukkan `1` lalu `2` untuk mengganti senjata. Masukkan `3` untuk memulihkan HP, lalu `3` lagi untuk melihat potion cadangan tetap tersimpan saat HP penuh. Pilih `0` untuk keluar.

## Penerapan PBO

| Materi praktikum | Penerapan |
| --- | --- |
| Modul 3 dan 7, abstraksi dan polimorfisme | `Item` mendefinisikan `use(Hero)`. `Inventory.useItem()` memanggil kontrak itu melalui referensi `Item`, lalu Java memilih implementasi `Weapon` atau `Potion`. |
| Modul 4, enkapsulasi | Daftar item dan senjata aktif bersifat private. Penambahan, pemakaian, dan pelepasan item melewati method yang menjaga kapasitas dan kepemilikan. |
| Modul 5, relasi kelas | `Hero` memiliki `Inventory` melalui komposisi. `Inventory` menyimpan `Item` melalui agregasi dan menunjuk maksimum satu `Weapon` aktif. |
| Modul 6, pewarisan | `Weapon` dan `Potion` mewarisi identitas item serta meng-override efek dan status habis pakai. |
| Modul 9, koleksi | `List<Item>` menyimpan item. `getConsumables()` dan `getSortedItems()` mengembalikan hasil yang bisa dibaca tanpa mengubah daftar internal. |
| Modul 10, exception | `GameException` menjadi induk exception kondisi permainan. Controller menangkapnya dan menampilkan pesan yang bisa ditindaklanjuti pemain. |

## Integrasi dengan fitur tim

- Menu utama membuka inventory melalui `new InventoryController(view).open(hero)` dengan `ConsoleView` yang dipakai bersama.
- Saat battle, pilih dari `hero.getInventory().getConsumables()` lalu panggil `hero.getInventory().useItem(item, hero)`. Giliran dapat dilanjutkan setelah pemakaian berhasil.
- Saat pemain memperoleh drop, tambahkan item dengan `hero.getInventory().addItem(drop)`. Tangkap `InventoryFullException` untuk menampilkan nama drop yang ditolak.
- `Hero.getAttackBonus()` dan `Hero.rollDamage(critical)` sudah membaca bonus dan konfigurasi dadu melalui `Inventory`.

Kontrak mengikuti [UML Inventory dan Item](uml/05_Inventory_dan_Item.puml) di repositori. Versi ini memakai checked exception pada operasi yang dapat ditolak, sesuai desain MVC dan kontrak `GameException`.
