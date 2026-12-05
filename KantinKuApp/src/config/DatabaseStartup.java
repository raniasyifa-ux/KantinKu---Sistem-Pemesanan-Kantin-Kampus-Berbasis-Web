package config;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseStartup {
    private DatabaseStartup() {
    }

    public static void initialize() throws IOException {
        try {
            DatabaseConnection.verifyConnection();
            ensureRequiredColumns();
        } catch (SQLException exception) {
            throw new IOException("Koneksi MySQL belum dapat disiapkan: " + exception.getMessage(), exception);
        }
    }

    private static void ensureRequiredColumns() throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String catalog = conn.getCatalog();
            ensureColumn(conn, catalog, "menu", "stok", "INT NOT NULL DEFAULT 20 AFTER aktif");
            ensureColumn(conn, catalog, "detail_pemesanan", "no_hp_pembeli",
                    "VARCHAR(20) NULL AFTER nama_pembeli");
            ensureColumn(conn, catalog, "detail_pemesanan", "catatan",
                    "TEXT NULL AFTER no_hp_pembeli");
            ensureColumn(conn, catalog, "order_item", "catatan",
                    "TEXT NULL AFTER subtotal");
            ensureOrderNoteSyncTrigger(conn, catalog);
        }
    }

    private static void ensureOrderNoteSyncTrigger(Connection conn, String catalog) {
        try (PreparedStatement check = conn.prepareStatement(
                "SELECT 1 FROM information_schema.TRIGGERS "
                        + "WHERE TRIGGER_SCHEMA = ? AND TRIGGER_NAME = 'trg_order_item_sync_catatan'")) {
            check.setString(1, catalog);
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next()) {
                    return;
                }
            }
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                        "CREATE TRIGGER trg_order_item_sync_catatan "
                        + "AFTER INSERT ON order_item FOR EACH ROW "
                        + "UPDATE detail_pemesanan d "
                        + "SET d.catatan = ("
                        + "SELECT GROUP_CONCAT(CONCAT(m.nama, ': ', TRIM(oi.catatan)) ORDER BY oi.id_order_item SEPARATOR '; ') "
                        + "FROM order_item oi JOIN menu m ON m.id_menu = oi.menu_id "
                        + "WHERE oi.id_pemesanan = NEW.id_pemesanan AND oi.catatan IS NOT NULL AND TRIM(oi.catatan) <> ''"
                        + ") "
                        + "WHERE d.id_pemesanan = NEW.id_pemesanan "
                        + "AND NEW.catatan IS NOT NULL AND TRIM(NEW.catatan) <> '' "
                        + "AND (d.catatan IS NULL OR TRIM(d.catatan) = '' "
                        + "OR EXISTS (SELECT 1 FROM order_item oi_prev "
                        + "JOIN menu m_prev ON m_prev.id_menu = oi_prev.menu_id "
                        + "WHERE oi_prev.id_pemesanan = NEW.id_pemesanan "
                        + "AND oi_prev.id_order_item <> NEW.id_order_item "
                        + "AND oi_prev.catatan IS NOT NULL AND TRIM(oi_prev.catatan) <> '' "
                        + "AND d.catatan LIKE CONCAT('%', m_prev.nama, ': ', TRIM(oi_prev.catatan), '%')))");
            }
        } catch (SQLException ignored) {
            // Skip trigger creation if DB user lacks TRIGGER privilege.
        }
    }

    private static void ensureColumn(Connection conn, String catalog, String tableName,
            String columnName, String columnDefinition) throws SQLException {
        try (ResultSet rs = conn.getMetaData().getColumns(catalog, null, tableName, columnName)) {
            if (rs.next()) {
                return;
            }
        }
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("ALTER TABLE " + tableName + " ADD COLUMN " + columnName + " " + columnDefinition);
        }
    }
}
