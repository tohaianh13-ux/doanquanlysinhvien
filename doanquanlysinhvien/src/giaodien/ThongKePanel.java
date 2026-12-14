package giaodien;

import dao.*;
import model.KetQua;
import util.AppUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ThongKePanel extends JPanel implements Refreshable {
    private final KhoaDAO khoaDAO = new KhoaDAO();
    private final LopDAO lopDAO = new LopDAO();
    private final SinhVienDAO svDAO = new SinhVienDAO();
    private final MonHocDAO mhDAO = new MonHocDAO();
    private final KetQuaDAO kqDAO = new KetQuaDAO();
    private final ThongKeDAO tkDAO = new ThongKeDAO();

    private final JLabel lblKhoa = new JLabel();
    private final JLabel lblLop = new JLabel();
    private final JLabel lblSV = new JLabel();
    private final JLabel lblMH = new JLabel();
    private final JLabel lblTyLeDat = new JLabel();
    private final JLabel lblDiemTB = new JLabel();

    private final DefaultTableModel modelSiSo = AppUtil.createReadOnlyModel(new String[]{"Mã Lớp", "Tên Lớp", "Mã Khoa", "Sĩ Số Sinh Viên"});
    private final JTable tableSiSo = new JTable(modelSiSo);

    private final DefaultTableModel modelGPA = AppUtil.createReadOnlyModel(
            new String[]{"Mã SV", "Họ Tên", "Mã Lớp", "Tổng Tín Chỉ", "GPA (Hệ 10)", "GPA (Hệ 4)", "Xếp Loại"});
    private final JTable tableGPA = new JTable(modelGPA);

    public ThongKePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        AppUtil.styleTable(tableSiSo);
        AppUtil.styleTable(tableGPA);

        JPanel summaryPanel = new JPanel(new GridLayout(2, 3, 12, 10));
        summaryPanel.setBorder(BorderFactory.createTitledBorder("Tổng quan hệ thống"));
        Font statFont = new Font("SansSerif", Font.BOLD, 14);
        for (JLabel lbl : new JLabel[]{lblKhoa, lblLop, lblSV, lblMH, lblTyLeDat, lblDiemTB}) {
            lbl.setFont(statFont);
            lbl.setForeground(new Color(25, 85, 155));
            summaryPanel.add(lbl);
        }

        JPanel gpaPanel = new JPanel(new BorderLayout());
        gpaPanel.setBorder(BorderFactory.createTitledBorder("Bảng xếp hạng GPA tích lũy theo tín chỉ (SQL View: vw_ThongKeGPA)"));
        gpaPanel.add(new JScrollPane(tableGPA), BorderLayout.CENTER);

        JPanel siSoPanel = new JPanel(new BorderLayout());
        siSoPanel.setBorder(BorderFactory.createTitledBorder("Thống kê sĩ số theo lớp (Stored Procedure: sp_ThongKeSiSoLop)"));
        siSoPanel.add(new JScrollPane(tableSiSo), BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, gpaPanel, siSoPanel);
        splitPane.setResizeWeight(0.6);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnExportGPA = new JButton("Xuất Bảng GPA (CSV)");
        JButton btnRefresh = new JButton("Cập nhật thống kê");
        bottomPanel.add(btnExportGPA);
        bottomPanel.add(btnRefresh);

        btnExportGPA.addActionListener(e -> AppUtil.exportTableToCsv(this, tableGPA, "BangXepHangGPA"));
        btnRefresh.addActionListener(e -> refreshData());

        add(summaryPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        refreshData();
    }

    @Override
    public void refreshData() {
        List<KetQua> dsKQ = kqDAO.getAllKetQua();
        long soDat = dsKQ.stream().filter(k -> "Đạt".equalsIgnoreCase(k.getKetQua())).count();
        double tyLe = dsKQ.isEmpty() ? 0.0 : (soDat * 100.0 / dsKQ.size());
        double diemTB = dsKQ.stream().mapToDouble(KetQua::getDiemTongKet).average().orElse(0.0);

        lblKhoa.setText("Tổng số Khoa: " + khoaDAO.getAllKhoa().size());
        lblLop.setText("Tổng số Lớp: " + lopDAO.getAllLop().size());
        lblSV.setText("Tổng số Sinh viên: " + svDAO.getAllSinhVien().size());
        lblMH.setText("Tổng số Môn học: " + mhDAO.getAllMonHoc().size());
        lblTyLeDat.setText(String.format("Tỷ lệ Đạt: %d/%d (%.1f%%)", soDat, dsKQ.size(), tyLe));
        lblDiemTB.setText(String.format("Điểm TB chung: %.2f", diemTB));

        modelGPA.setRowCount(0);
        for (Object[] row : tkDAO.getBangXepHangGPA()) {
            modelGPA.addRow(row);
        }

        modelSiSo.setRowCount(0);
        for (Object[] row : tkDAO.getSiSoTheoLop()) {
            modelSiSo.addRow(row);
        }
    }
}
