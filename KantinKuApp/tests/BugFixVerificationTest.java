package tests;

import config.DatabaseStartup;
import dao.impl.MenuDAOImpl;
import dao.impl.PesananDAOImpl;
import models.DetailPesanan;
import models.MenuItem;
import models.Pesanan;
import services.SellerAuthService;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BugFixVerificationTest {
    public static void main(String[] args) {
        System.out.println("=== VERIFIKASI PERBAIKAN BUG SESUAI AUDIT ===");
        try {
            DatabaseStartup.initialize();

            // 1. Uji Validasi Password dengan Simbol
            testPasswordWithSymbols();
            System.out.println("[PASS] 1. Password dengan simbol (@, !, #, $) sekarang diterima dengan valid.");

            // 2. Uji Integer Overflow pada formatPrice
            testFormatPriceOverflow();
            System.out.println("[PASS] 2. Format harga mendukung angka besar (> Rp2.14 Miliar) tanpa integer overflow.");

            // 3. Uji Validasi Harga Pesanan ke Database
            testOrderPriceValidation();
            System.out.println("[PASS] 3. Validasi harga pesanan ke database (menolak manipulasi harga Rp0 / harga tidak sesuai).");

            // 4. Uji Pengembalian Stok saat Pesanan Dibatalkan / Ditolak
            testStockRestorationOnCancel();
            System.out.println("[PASS] 4. Pengembalian stok otomatis bekerja saat pesanan dibatalkan / ditolak.");

            // 5. Uji Pencegahan Kembali ke Status Sebelumnya (No Previous Status Regression)
            testStatusRegressionPrevention();
            System.out.println("[PASS] 5. Status tidak dapat kembali ke status sebelumnya (misal: Diproses -> Menunggu konfirmasi ditolak).");

            // 6. Uji Catatan Pesanan Pembeli (Opsional) & Tampil di Struk
            testOrderNotesAndReceipt();
            System.out.println("[PASS] 6. Catatan pesanan opsional tersimpan ke database dan dicetak pada struk.");

            // 7. Uji Sinkronisasi Program & Database (AUTO_INCREMENT, Keranjang, User)
            testDatabaseSync();
            System.out.println("[PASS] 7. Sinkronisasi nomor pesanan, keranjang vs katalog DB, dan akun penjual terverifikasi.");

            System.out.println("\n>>> SEMUA VERIFIKASI PERBAIKAN BUG BERHASIL! <<<");
        } catch (Throwable t) {
            System.err.println("\n>>> VERIFIKASI GAGAL! <<<");
            t.printStackTrace();
            System.exit(1);
        }
    }

    private static void testPasswordWithSymbols() throws Exception {
        SellerAuthService auth = new SellerAuthService();
        String user = "symusr" + (System.currentTimeMillis() % 10000);
        String email = user + "@audit.test";
        char[] pass = "Pass@123#Special!".toCharArray();

        auth.register(user, email, pass);
        String logged = auth.authenticate(user, pass);
        if (!user.equalsIgnoreCase(logged)) {
            throw new AssertionError("Gagal autentikasi password bersimbol.");
        }

        // Cleanup
        try (var conn = config.DatabaseConnection.getConnection();
             var stmt = conn.prepareStatement("DELETE FROM users WHERE email = ?")) {
            stmt.setString(1, email);
            stmt.executeUpdate();
        }
    }

    private static void testFormatPriceOverflow() throws Exception {
        Method m = views.penjual.SellerDashboardFrame.class.getDeclaredMethod("formatPrice", long.class);
        m.setAccessible(true);
        long largeAmount = 3_500_000_000L; // Rp 3.5 Miliar (di atas batas Integer.MAX_VALUE 2.14 Miliar)
        String formatted = (String) m.invoke(null, largeAmount);
        if (formatted == null || formatted.contains("-")) {
            throw new AssertionError("Integer overflow terdeteksi pada formatPrice: " + formatted);
        }
    }

    private static void testOrderPriceValidation() throws Exception {
        PesananDAOImpl pesananDAO = new PesananDAOImpl();
        MenuDAOImpl menuDAO = new MenuDAOImpl();
        List<MenuItem> menus = menuDAO.readAll();
        MenuItem menu = null;
        for (MenuItem m : menus) {
            if (m.isActive() && m.getStock() >= 2) {
                menu = m;
                break;
            }
        }
        if (menu == null) return;

        // Coba checkout dengan harga Rp 0 padahal harga asli > 0
        Pesanan fakeOrder = new Pesanan(
                null, "Penipu Harga", "Tunai / COD", 0, "Menunggu konfirmasi",
                "", "081234567890", null
        );
        List<DetailPesanan> details = new ArrayList<>();
        details.add(new DetailPesanan(menu.getId(), menu.getName(), 1, 0, 0, ""));
        fakeOrder.setDetails(details);
        Map<String, Integer> stockReq = new LinkedHashMap<>();
        stockReq.put(menu.getId(), 1);

        boolean rejected = false;
        try {
            pesananDAO.saveNew(fakeOrder, stockReq);
        } catch (Exception ex) {
            rejected = true;
        }
        if (!rejected) {
            throw new AssertionError("Order dengan harga Rp 0 seharusnya ditolak oleh database!");
        }
    }

    private static void testStockRestorationOnCancel() throws Exception {
        PesananDAOImpl pesananDAO = new PesananDAOImpl();
        MenuDAOImpl menuDAO = new MenuDAOImpl();
        List<MenuItem> menus = menuDAO.readAll();
        MenuItem menu = null;
        for (MenuItem m : menus) {
            if (m.isActive() && m.getStock() >= 5) {
                menu = m;
                break;
            }
        }
        if (menu == null) return;

        int initialStock = menu.getStock();

        // Buat pesanan sah 2 porsi
        Pesanan order = new Pesanan(
                null, "Pembeli Batal", "Tunai / COD", menu.getPrice() * 2, "Menunggu konfirmasi",
                "", "081234567890", null
        );
        List<DetailPesanan> details = new ArrayList<>();
        details.add(new DetailPesanan(menu.getId(), menu.getName(), 2, menu.getPrice(), menu.getPrice() * 2, ""));
        order.setDetails(details);
        Map<String, Integer> stockReq = new LinkedHashMap<>();
        stockReq.put(menu.getId(), 2);

        Pesanan saved = pesananDAO.saveNew(order, stockReq);

        // Cek stok berkurang 2
        MenuItem afterOrder = findMenu(menuDAO, menu.getId());
        if (afterOrder.getStock() != initialStock - 2) {
            throw new AssertionError("Stok tidak berkurang saat order dibuat. Expected " + (initialStock - 2) + ", got " + afterOrder.getStock());
        }

        // Batalkan pesanan (Ubah status ke "Ditolak")
        pesananDAO.updateStatus(saved.id, "Ditolak");

        // Cek stok kembali utuh!
        MenuItem afterCancel = findMenu(menuDAO, menu.getId());
        if (afterCancel.getStock() != initialStock) {
            throw new AssertionError("Stok tidak kembali saat pesanan ditolak. Expected " + initialStock + ", got " + afterCancel.getStock());
        }

        // Cleanup
        pesananDAO.delete(saved.id);
    }

    private static void testStatusRegressionPrevention() throws Exception {
        PesananDAOImpl pesananDAO = new PesananDAOImpl();
        MenuDAOImpl menuDAO = new MenuDAOImpl();
        List<MenuItem> menus = menuDAO.readAll();
        MenuItem menu = menus.get(0);

        Pesanan order = new Pesanan(
                null, "Uji Status", "Tunai / COD", menu.getPrice(), "Menunggu konfirmasi",
                "", "081234567890", null
        );
        List<DetailPesanan> details = new ArrayList<>();
        details.add(new DetailPesanan(menu.getId(), menu.getName(), 1, menu.getPrice(), menu.getPrice(), ""));
        order.setDetails(details);
        Map<String, Integer> stockReq = new LinkedHashMap<>();
        stockReq.put(menu.getId(), 1);

        Pesanan saved = pesananDAO.saveNew(order, stockReq);

        // Maju ke "Diproses"
        pesananDAO.updateStatus(saved.id, "Diproses");

        // Coba mundur ke "Menunggu konfirmasi"
        boolean regressionPrevented = false;
        try {
            pesananDAO.updateStatus(saved.id, "Menunggu konfirmasi");
        } catch (Exception ex) {
            regressionPrevented = true;
        }

        if (!regressionPrevented) {
            throw new AssertionError("Status berhasil mundur dari Diproses ke Menunggu konfirmasi! Seharusnya ditolak.");
        }

        // Maju ke "Siap Diambil"
        pesananDAO.updateStatus(saved.id, "Siap Diambil");

        // Coba mundur ke "Diproses"
        boolean regression2Prevented = false;
        try {
            pesananDAO.updateStatus(saved.id, "Diproses");
        } catch (Exception ex) {
            regression2Prevented = true;
        }

        if (!regression2Prevented) {
            throw new AssertionError("Status berhasil mundur dari Siap Diambil ke Diproses! Seharusnya ditolak.");
        }

        // Cleanup
        pesananDAO.delete(saved.id);
    }

    private static void testOrderNotesAndReceipt() throws Exception {
        PesananDAOImpl pesananDAO = new PesananDAOImpl();
        MenuDAOImpl menuDAO = new MenuDAOImpl();
        List<MenuItem> menus = menuDAO.readAll();
        MenuItem menu = menus.get(0);

        String sampleNote = "Jangan pakai daun bawang dan sambal dipisah.";
        Pesanan order = new Pesanan(
                null, "Pembeli Dengan Catatan", "Tunai / COD", menu.getPrice(), "Menunggu konfirmasi",
                "", "081234567890", null
        );
        order.setCatatan(sampleNote);
        List<DetailPesanan> details = new ArrayList<>();
        details.add(new DetailPesanan(menu.getId(), menu.getName(), 1, menu.getPrice(), menu.getPrice(), ""));
        order.setDetails(details);
        Map<String, Integer> stockReq = new LinkedHashMap<>();
        stockReq.put(menu.getId(), 1);

        Pesanan saved = pesananDAO.saveNew(order, stockReq);

        // Baca ulang dari DB untuk memastikan catatan tersimpan
        Pesanan reloaded = pesananDAO.find(saved.id);
        if (reloaded == null || !sampleNote.equals(reloaded.getCatatan())) {
            throw new AssertionError("Catatan tidak tersimpan di database. Expected: " + sampleNote + ", got: " + (reloaded == null ? "null" : reloaded.getCatatan()));
        }

        // Periksa struk
        String strukText = services.Struk.buat(reloaded);
        if (!strukText.contains("Catatan: " + sampleNote)) {
            throw new AssertionError("Struk tidak memuat catatan pesanan pembeli!");
        }

        // Cleanup
        pesananDAO.delete(saved.id);
    }

    private static void testDatabaseSync() throws Exception {
        PesananDAOImpl pesananDAO = new PesananDAOImpl();
        MenuDAOImpl menuDAO = new MenuDAOImpl();

        // 1. Pastikan nextOrderNumber() sinkron dengan AUTO_INCREMENT MySQL
        int nextNum = pesananDAO.nextOrderNumber();
        try (var conn = config.DatabaseConnection.getConnection();
             var stmt = conn.prepareStatement(
                     "SELECT AUTO_INCREMENT FROM information_schema.TABLES "
                     + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'detail_pemesanan'");
             var rs = stmt.executeQuery()) {
            if (rs.next()) {
                int autoInc = rs.getInt(1);
                if (nextNum < autoInc) {
                    throw new AssertionError("nextOrderNumber() (" + nextNum
                            + ") tidak sinkron dengan AUTO_INCREMENT (" + autoInc + ").");
                }
            }
        }

        // 2. Pastikan Keranjang tersinkron dengan perubahan harga & stok katalog DB
        var activeMenus = menuDAO.readActiveBuyerCatalog().orElse(List.of());
        if (!activeMenus.isEmpty()) {
            models.Menu sample = activeMenus.get(0);
            models.Menu stale = new models.Menu(sample.getId(), "Nama Lama", 1000,
                    sample.getNamaGambar(), sample.getKategori(), sample.getDeskripsi(), 99);
            services.Keranjang cart = new services.Keranjang();
            cart.tambahItem(stale, 2);
            boolean changed = cart.sinkronkanDenganKatalog(activeMenus);
            if (!changed || cart.getListItems().get(0).getMenu().getHarga() != sample.getHarga()) {
                throw new AssertionError("Keranjang gagal menyinkronkan harga terbaru dari katalog DB.");
            }
        }

        // 3. Pastikan semua akun penjual di DB punya username & email yang tidak tertukar
        dao.impl.UserDAOImpl userDAO = new dao.impl.UserDAOImpl();
        for (models.Account seller : userDAO.loadSellers()) {
            if (seller.getUsername().contains("@") || !seller.getEmail().contains("@")) {
                throw new AssertionError("Kolom username/email penjual tertukar pada id_user="
                        + seller.getUserId() + " (" + seller.getUsername() + " / " + seller.getEmail() + ")");
            }
        }
        // 4. Pastikan catatan per item ikut tersinkron ke detail_pemesanan.catatan (baik via DAO maupun trigger DB)
        List<MenuItem> activeMenusForNote = new ArrayList<>();
        for (MenuItem m : menuDAO.readAll()) {
            if (m.isActive() && m.getStock() >= 1) {
                activeMenusForNote.add(m);
                if (activeMenusForNote.size() >= 2) break;
            }
        }
        if (activeMenusForNote.size() >= 2) {
            MenuItem item1 = activeMenusForNote.get(0);
            MenuItem item2 = activeMenusForNote.get(1);
            Pesanan itemNoteOrder = new Pesanan(null, "Uji Sinkron Catatan", "QRIS",
                    item1.getPrice() + item2.getPrice(), "Menunggu konfirmasi", "", "081234567890", null);
            List<DetailPesanan> itemDetails = new ArrayList<>();
            itemDetails.add(new DetailPesanan(item1.getId(), item1.getName(), 1, item1.getPrice(), item1.getPrice(), "pedas"));
            itemDetails.add(new DetailPesanan(item2.getId(), item2.getName(), 1, item2.getPrice(), item2.getPrice(), "less ice"));
            itemNoteOrder.setDetails(itemDetails);
            Map<String, Integer> req = new LinkedHashMap<>();
            req.put(item1.getId(), 1);
            req.put(item2.getId(), 1);
            Pesanan savedItemNote = pesananDAO.saveNew(itemNoteOrder, req);
            try {
                Pesanan reloadedItemNote = pesananDAO.find(savedItemNote.id);
                String expectedSummary = item1.getName() + ": pedas; " + item2.getName() + ": less ice";
                if (reloadedItemNote == null || !expectedSummary.equals(reloadedItemNote.getCatatan())) {
                    throw new AssertionError("detail_pemesanan.catatan tidak tersinkron dari order_item.catatan. Expected: "
                            + expectedSummary + ", got: " + (reloadedItemNote == null ? "null" : reloadedItemNote.getCatatan()));
                }
                String strukItemNote = services.Struk.buat(reloadedItemNote);
                int firstIdx = strukItemNote.indexOf("Catatan:");
                int secondIdx = firstIdx < 0 ? -1 : strukItemNote.indexOf("Catatan:", firstIdx + 1);
                if (firstIdx < 0 || secondIdx < 0 || strukItemNote.indexOf("Catatan:", secondIdx + 1) >= 0) {
                    throw new AssertionError("Struk seharusnya menampilkan tepat 2 catatan item tanpa duplikasi ringkasan.");
                }
            } finally {
                pesananDAO.delete(savedItemNote.id);
            }

            // 5. Uji trigger MySQL: walau insert ke detail_pemesanan dengan catatan NULL lalu insert ke order_item
            try (var conn = config.DatabaseConnection.getConnection()) {
                int rawOrderId;
                try (var ps = conn.prepareStatement(
                        "INSERT INTO detail_pemesanan (nama_pembeli, no_hp_pembeli, catatan, status, total_jumlah) VALUES (?, ?, NULL, 'Menunggu konfirmasi', ?)",
                        java.sql.Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, "Uji Trigger DB");
                    ps.setString(2, "081234567890");
                    ps.setInt(3, item1.getPrice() + item2.getPrice());
                    ps.executeUpdate();
                    try (var rs = ps.getGeneratedKeys()) {
                        rs.next();
                        rawOrderId = rs.getInt(1);
                    }
                }
                try {
                    try (var ps = conn.prepareStatement(
                            "INSERT INTO order_item (id_pemesanan, menu_id, jumlah, harga_satuan, subtotal, catatan) VALUES (?, ?, 1, ?, ?, ?)")) {
                        ps.setInt(1, rawOrderId);
                        ps.setInt(2, Integer.parseInt(item1.getId()));
                        ps.setInt(3, item1.getPrice());
                        ps.setInt(4, item1.getPrice());
                        ps.setString(5, "cat1");
                        ps.executeUpdate();

                        ps.setInt(1, rawOrderId);
                        ps.setInt(2, Integer.parseInt(item2.getId()));
                        ps.setInt(3, item2.getPrice());
                        ps.setInt(4, item2.getPrice());
                        ps.setString(5, "cat2");
                        ps.executeUpdate();
                    }
                    try (var ps = conn.prepareStatement("SELECT catatan FROM detail_pemesanan WHERE id_pemesanan = ?")) {
                        ps.setInt(1, rawOrderId);
                        try (var rs = ps.executeQuery()) {
                            rs.next();
                            String dbCatatan = rs.getString(1);
                            String expected = item1.getName() + ": cat1; " + item2.getName() + ": cat2";
                            if (!expected.equals(dbCatatan)) {
                                throw new AssertionError("Trigger MySQL gagal menyinkronkan catatan. Expected: " + expected + ", got: " + dbCatatan);
                            }
                        }
                    }
                } finally {
                    try (var del = conn.prepareStatement("DELETE FROM detail_pemesanan WHERE id_pemesanan = ?")) {
                        del.setInt(1, rawOrderId);
                        del.executeUpdate();
                    }
                }
            }
        }
    }

    private static MenuItem findMenu(MenuDAOImpl dao, String id) throws Exception {
        for (MenuItem m : dao.readAll()) {
            if (m.getId().equals(id)) return m;
        }
        return null;
    }
}
