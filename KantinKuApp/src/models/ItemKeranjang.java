package models;

public class ItemKeranjang {
    private Menu menu;
    private int jumlah;
    private String catatan = "";

    public ItemKeranjang(Menu menu, int jumlah) {
        this.menu = menu;
        this.jumlah = jumlah;
    }

    public Menu getMenu() { return menu; }
    public void setMenu(Menu menu) { this.menu = menu; }
    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) { this.jumlah = jumlah; }
    public String getCatatan() { return catatan == null ? "" : catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan == null ? "" : catatan; }

    public int getSubtotal() {
        return menu.getHarga() * jumlah;
    }
}
