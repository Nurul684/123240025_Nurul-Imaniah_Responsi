package Model.Beasiswa;

import Database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ModelBeasiswa {

  
    public static class Beasiswa {
        private int    id;
        private String nama;
        private String jalur;
        private double ipk;
        private double portofolio;
        private double wawancara;
        private double nilaiAkhir;
        private String status;

        public Beasiswa(int id, String nama, String jalur,
                        double ipk, double portofolio, double wawancara,
                        double nilaiAkhir, String status) {
            this.id          = id;
            this.nama        = nama;
            this.jalur       = jalur;
            this.ipk         = ipk;
            this.portofolio  = portofolio;
            this.wawancara   = wawancara;
            this.nilaiAkhir  = nilaiAkhir;
            this.status      = status;
        }

        
        public int    getId()          { return id; }
        public String getNama()        { return nama; }
        public String getJalur()       { return jalur; }
        public double getIpk()         { return ipk; }
        public double getPortofolio()  { return portofolio; }
        public double getWawancara()   { return wawancara; }
        public double getNilaiAkhir()  { return nilaiAkhir; }
        public String getStatus()      { return status; }
    }

    
    public static double hitungNilaiAkhir(String jalur, double ipk,
                                          double portofolio, double wawancara) {
        double nilaiAkhir;
        if (jalur.equalsIgnoreCase("Jalur Akademik")) {
            nilaiAkhir = (ipk * 0.50) + (portofolio * 0.20) + (wawancara * 0.30);
        } else {
            nilaiAkhir = (ipk * 0.20) + (portofolio * 0.50) + (wawancara * 0.30);
        }
        return nilaiAkhir;
    }

    
    public static String tentukanStatus(double nilaiAkhir) {
        return (nilaiAkhir >= 82.5) ? "LULUS" : "TIDAK LULUS";
    }

    
    public static void create(String nama, String jalur,
                               double ipk, double portofolio, double wawancara)
            throws SQLException {
        double nilaiAkhir = hitungNilaiAkhir(jalur, ipk, portofolio, wawancara);
        String status     = tentukanStatus(nilaiAkhir);

        String sql = "INSERT INTO pendaftar (nama, jalur, ipk, portofolio, wawancara, nilai_akhir, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, jalur);
            ps.setDouble(3, ipk);
            ps.setDouble(4, portofolio);
            ps.setDouble(5, wawancara);
            ps.setDouble(6, nilaiAkhir);
            ps.setString(7, status);
            ps.executeUpdate();
        }
    }

   
    public static List<Beasiswa> readAll() throws SQLException {
        List<Beasiswa> list = new ArrayList<>();
        String sql = "SELECT * FROM pendaftar ORDER BY id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement  st   = conn.createStatement();
             ResultSet  rs   = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Beasiswa(
                    rs.getInt("id"),
                    rs.getString("nama"),
                    rs.getString("jalur"),
                    rs.getDouble("ipk"),
                    rs.getDouble("portofolio"),
                    rs.getDouble("wawancara"),
                    rs.getDouble("nilai_akhir"),
                    rs.getString("status")
                ));
            }
        }
        return list;
    }

    public static void update(int id, String nama, String jalur,
                               double ipk, double portofolio, double wawancara)
            throws SQLException {
        double nilaiAkhir = hitungNilaiAkhir(jalur, ipk, portofolio, wawancara);
        String status     = tentukanStatus(nilaiAkhir);

        String sql = "UPDATE pendaftar SET nama=?, jalur=?, ipk=?, portofolio=?, "
                   + "wawancara=?, nilai_akhir=?, status=? WHERE id=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, jalur);
            ps.setDouble(3, ipk);
            ps.setDouble(4, portofolio);
            ps.setDouble(5, wawancara);
            ps.setDouble(6, nilaiAkhir);
            ps.setString(7, status);
            ps.setInt   (8, id);
            ps.executeUpdate();
        }
    }

    public static void delete(int id) throws SQLException {
        String sql = "DELETE FROM pendaftar WHERE id=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}