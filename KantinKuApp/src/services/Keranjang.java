package services;

import models.ItemKeranjang;
import models.Menu;
import java.util.ArrayList;
import java.util.List;

public class Keranjang {
    private List<ItemKeranjang> listItems;

    public Keranjang() {
        this.listItems = new ArrayList<>();
    }

    public void tambahItem(Menu menu, int qty) {
        for (ItemKeranjang item : listItems) {
            if (isSameMenu(item.getMenu(), menu)) {
                item.setMenu(menu);
                item.setJumlah(item.getJumlah() + qty);
                return;
            }
        }
        listItems.add(new ItemKeranjang(menu, qty));
    }

    public void hapusItem(int index) {
        if (index >= 0 && index < listItems.size()) {
            listItems.remove(index);
        }
    }

    /** Mengubah jumlah item pada baris tertentu (minimal 1). */
    public void ubahJumlah(int index, int jumlahBaru) {
        if (index >= 0 && index < listItems.size() && jumlahBaru >= 1) {
            listItems.get(index).setJumlah(jumlahBaru);
        }
    }

    /** Jumlah porsi menu tertentu yang sudah ada di keranjang. */
    public int jumlahDi(String namaMenu) {
        for (ItemKeranjang item : listItems) {
            if (item.getMenu().getNama().equalsIgnoreCase(namaMenu)) {
                return item.getJumlah();
            }
        }
        return 0;
    }

    public int jumlahDi(Menu menu) {
        if (menu == null) {
            return 0;
        }
        for (ItemKeranjang item : listItems) {
            if (isSameMenu(item.getMenu(), menu)) {
                return item.getJumlah();
            }
        }
        return 0;
    }

    /** Menyelaraskan harga, nama, dan stok item di keranjang dengan katalog database terbaru. */
    public boolean sinkronkanDenganKatalog(List<Menu> katalogAktif) {
        if (listItems.isEmpty()) {
            return false;
        }
        boolean berubah = false;
        java.util.Iterator<ItemKeranjang> iterator = listItems.iterator();
        while (iterator.hasNext()) {
            ItemKeranjang item = iterator.next();
            Menu terbaru = cariMenuDiKatalog(katalogAktif, item.getMenu());
            if (terbaru == null || terbaru.getStok() <= 0) {
                iterator.remove();
                berubah = true;
                continue;
            }
            Menu lama = item.getMenu();
            if (lama.getHarga() != terbaru.getHarga()
                    || lama.getStok() != terbaru.getStok()
                    || !java.util.Objects.equals(lama.getNama(), terbaru.getNama())
                    || !java.util.Objects.equals(lama.getNamaGambar(), terbaru.getNamaGambar())) {
                item.setMenu(terbaru);
                berubah = true;
            }
            if (item.getJumlah() > terbaru.getStok()) {
                item.setJumlah(terbaru.getStok());
                berubah = true;
            }
        }
        return berubah;
    }

    private static boolean isSameMenu(Menu a, Menu b) {
        if (a == null || b == null) {
            return false;
        }
        if (a.getId() != null && !a.getId().isBlank() && b.getId() != null && !b.getId().isBlank()) {
            return a.getId().equals(b.getId());
        }
        return a.getNama().equalsIgnoreCase(b.getNama());
    }

    private static Menu cariMenuDiKatalog(List<Menu> katalogAktif, Menu target) {
        if (katalogAktif == null || target == null) {
            return null;
        }
        for (Menu candidate : katalogAktif) {
            if (isSameMenu(candidate, target)) {
                return candidate;
            }
        }
        return null;
    }

    public void kosongkan() {
        listItems.clear();
    }

    public List<ItemKeranjang> getListItems() {
        return listItems;
    }

    public int getTotalHarga() {
        int total = 0;
        for (ItemKeranjang item : listItems) {
            total += item.getSubtotal();
        }
        return total;
    }

    public int getTotalQty() {
        int total = 0;
        for (ItemKeranjang item : listItems) {
            total += item.getJumlah();
        }
        return total;
    }
}
