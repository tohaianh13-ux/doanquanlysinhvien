package dao;

import Ketnoi.DatabaseConnection;
import model.Lop;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LopDAO {
    public List<Lop> getAllLop() {
        List<Lop> list = new ArrayList<>();
        String sql = "SELECT * FROM lop ORDER BY ma_lop";
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) return list;
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    list.add(new Lop(rs.getString("ma_lop"), rs.getString("ten_lop"), rs.getString("ma_khoa")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Lop> getLopByKhoa(String maKhoa) {
        List<Lop> list = new ArrayList<>();
        String sql = "SELECT * FROM lop WHERE ma_khoa = ? ORDER BY ma_lop";
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) return list;
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, maKhoa);
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        list.add(new Lop(rs.getString("ma_lop"), rs.getString("ten_lop"), rs.getString("ma_khoa")));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insertLop(Lop l) {
        String sql = "INSERT INTO lop (ma_lop, ten_lop, ma_khoa) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) return false;
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, l.getMaLop());
                pstmt.setString(2, l.getTenLop());
                pstmt.setString(3, l.getMaKhoa());
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateLop(Lop l) {
        String sql = "UPDATE lop SET ten_lop = ?, ma_khoa = ? WHERE ma_lop = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) return false;
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, l.getTenLop());
                pstmt.setString(2, l.getMaKhoa());
                pstmt.setString(3, l.getMaLop());
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteLop(String maLop) {
        String sql = "DELETE FROM lop WHERE ma_lop = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) return false;
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, maLop);
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
