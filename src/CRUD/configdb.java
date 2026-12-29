package CRUD;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.FaktorSWOT;

public class configdb {
    private static final String URL = "jdbc:mysql://localhost:3306/db_sapi_karo?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = "root"; // isi sesuai password MySQL kamu

    public Connection getKoneksi() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            try {
                Class.forName("com.mysql.jdbc.Driver");
            } catch (ClassNotFoundException ex) {
                throw new SQLException("Driver MySQL tidak ditemukan di Libraries", ex);
            }
        }
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public void simpanFaktor(FaktorSWOT f) throws SQLException {
        f.hitungSkor();
        String sql = "INSERT INTO faktor_swot (matriks, kategori, faktor, bobot, rating, skor) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, f.getMatriks());
            ps.setString(2, f.getKategori());
            ps.setString(3, f.getFaktor());
            ps.setDouble(4, f.getBobot());
            ps.setDouble(5, f.getRating());
            ps.setDouble(6, f.getSkor());
            ps.executeUpdate();
        }
    }

    public List<FaktorSWOT> tampilSemua(String filterMatriks) throws SQLException {
        List<FaktorSWOT> list = new ArrayList<>();
        boolean pakaiFilter = filterMatriks != null && !filterMatriks.equals("SEMUA");
        String sql = pakaiFilter
                ? "SELECT * FROM faktor_swot WHERE matriks = ? ORDER BY id ASC"
                : "SELECT * FROM faktor_swot ORDER BY id ASC";

        try (Connection conn = getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (pakaiFilter) {
                ps.setString(1, filterMatriks);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    FaktorSWOT f = new FaktorSWOT();
                    f.setId(rs.getInt("id"));
                    f.setMatriks(rs.getString("matriks"));
                    f.setKategori(rs.getString("kategori"));
                    f.setFaktor(rs.getString("faktor"));
                    f.setBobot(rs.getDouble("bobot"));
                    f.setRating(rs.getDouble("rating"));
                    f.setSkor(rs.getDouble("skor"));
                    list.add(f);
                }
            }
        }
        return list;
    }

    public boolean ubahFaktor(FaktorSWOT f) throws SQLException {
        f.hitungSkor();
        String sql = "UPDATE faktor_swot SET matriks=?, kategori=?, faktor=?, bobot=?, rating=?, skor=? WHERE id=?";
        try (Connection conn = getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, f.getMatriks());
            ps.setString(2, f.getKategori());
            ps.setString(3, f.getFaktor());
            ps.setDouble(4, f.getBobot());
            ps.setDouble(5, f.getRating());
            ps.setDouble(6, f.getSkor());
            ps.setInt(7, f.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hapusFaktor(int id) throws SQLException {
        String sql = "DELETE FROM faktor_swot WHERE id = ?";
        try (Connection conn = getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public double hitungTotalMatriks(String matriks, String positif, String negatif) throws SQLException {
        double skorPos = 0, skorNeg = 0;
        String sql = "SELECT kategori, SUM(skor) AS total FROM faktor_swot WHERE matriks = ? GROUP BY kategori";
        try (Connection conn = getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, matriks);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String kat = rs.getString("kategori");
                    double total = rs.getDouble("total");
                    if (kat.equals(positif)) skorPos = total;
                    if (kat.equals(negatif)) skorNeg = total;
                }
            }
        }
        return skorPos - skorNeg;
    }

    public int totalResponden() throws SQLException {
        String sql = "SELECT COALESCE(SUM(sampel), 0) AS jml FROM responden";
        try (Connection conn = getKoneksi();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt("jml") : 0;
        }
    }
}