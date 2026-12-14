package dao;

import Ketnoi.DatabaseConnection;
import model.SinhVien;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SinhVienDAO {
    private SinhVien mapRow(ResultSet rs) throws SQLException {
        return new SinhVien(
                rs.getString("ma_sv"),
                rs.getString("ho_ten"),
                rs.getString("gioi_tinh"),
                rs.getString("ngay_sinh"),
                rs.getString("dia_chi"),
                rs.getString("email"),
                rs.getString("so_dien_thoai"),
                rs.getString("ma_lop")
        );
    }

    public List<SinhVien> getAllSinhVien() {
        List<SinhVien> list = new ArrayList<>();
        String sql = "SELECT * FROM sinh_vien ORDER BY ma_sv";
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) return list;
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<SinhVien> getSinhVienByLop(String maLop) {
        List<SinhVien> list = new ArrayList<>();
        String sql = "SELECT * FROM sinh_vien WHERE ma_lop = ? ORDER BY ma_sv";
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) return list;
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, maLop);
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<SinhVien> searchSinhVien(String keyword) {
        List<SinhVien> list = new ArrayList<>();
        String sql = "SELECT * FROM sinh_vien WHERE ma_sv LIKE ? OR ho_ten LIKE ? ORDER BY ma_sv";
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) return list;
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                String pattern = "%" + keyword + "%";
                pstmt.setString(1, pattern);
                pstmt.setString(2, pattern);
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insertSinhVien(SinhVien sv) {
        String sql = "INSERT INTO sinh_vien (ma_sv, ho_ten, gioi_tinh, ngay_sinh, dia_chi, email, so_dien_thoai, ma_lop) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) return false;
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, sv.getMaSV());
                pstmt.setString(2, sv.getHoTen());
                pstmt.setString(3, sv.getGioiTinh());
                pstmt.setString(4, sv.getNgaySinh());
                pstmt.setString(5, sv.getDiaChi());
                pstmt.setString(6, sv.getEmail());
                pstmt.setString(7, sv.getSoDienThoai());
                pstmt.setString(8, sv.getMaLop());
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateSinhVien(SinhVien sv) {
        String sql = "UPDATE sinh_vien SET ho_ten = ?, gioi_tinh = ?, ngay_sinh = ?, dia_chi = ?, email = ?, so_dien_thoai = ?, ma_lop = ? WHERE ma_sv = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) return false;
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, sv.getHoTen());
                pstmt.setString(2, sv.getGioiTinh());
                pstmt.setString(3, sv.getNgaySinh());
                pstmt.setString(4, sv.getDiaChi());
                pstmt.setString(5, sv.getEmail());
                pstmt.setString(6, sv.getSoDienThoai());
                pstmt.setString(7, sv.getMaLop());
                pstmt.setString(8, sv.getMaSV());
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteSinhVien(String maSV) {
        String sql = "DELETE FROM sinh_vien WHERE ma_sv = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) return false;
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, maSV);
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
