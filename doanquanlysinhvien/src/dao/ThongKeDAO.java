package dao;

import Ketnoi.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ThongKeDAO {
    public List<Object[]> getSiSoTheoLop() {
        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) return rows;
            try (CallableStatement cs = conn.prepareCall("{call sp_ThongKeSiSoLop}");
                 ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                            rs.getString("ma_lop"),
                            rs.getString("ten_lop"),
                            rs.getString("ma_khoa"),
                            rs.getInt("si_so")
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rows;
    }

    public List<Object[]> getBangXepHangGPA() {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT ma_sv, ho_ten, ma_lop, tong_tin_chi, gpa_he_10, gpa_he_4 FROM vw_ThongKeGPA ORDER BY gpa_he_4 DESC, gpa_he_10 DESC";
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) return rows;
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    int tinChi = rs.getInt("tong_tin_chi");
                    double gpa10 = rs.getDouble("gpa_he_10");
                    double gpa4 = rs.getDouble("gpa_he_4");
                    String xepLoai;
                    if (tinChi == 0) xepLoai = "Chưa có điểm";
                    else if (gpa4 >= 3.6) xepLoai = "Xuất sắc";
                    else if (gpa4 >= 3.2) xepLoai = "Giỏi";
                    else if (gpa4 >= 2.5) xepLoai = "Khá";
                    else if (gpa4 >= 2.0) xepLoai = "Trung bình";
                    else xepLoai = "Yếu";

                    rows.add(new Object[]{
                            rs.getString("ma_sv"),
                            rs.getString("ho_ten"),
                            rs.getString("ma_lop"),
                            tinChi,
                            String.format("%.2f", gpa10),
                            String.format("%.2f", gpa4),
                            xepLoai
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rows;
    }
}
