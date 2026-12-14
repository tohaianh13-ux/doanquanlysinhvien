package giaodien;

import dao.KetQuaDAO;
import dao.MonHocDAO;
import dao.SinhVienDAO;
import model.KetQua;
import model.MonHoc;
import model.SinhVien;
import util.AppUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class KetQuaPanel extends JPanel implements Refreshable {
    private final KetQuaDAO dao = new KetQuaDAO();
    private final SinhVienDAO svDAO = new SinhVienDAO();
    private final MonHocDAO mhDAO = new MonHocDAO();

    private final DefaultTableModel model = AppUtil.createReadOnlyModel(
            new String[]{"ID", "Mã SV", "Mã MH", "Học Kỳ", "Điểm QT", "Điểm Thi", "Tổng Kết", "Điểm Chữ", "Kết Quả"});
    private final JTable table = new JTable(model);

    private final JTextField txtID = new JTextField(6);
    private final JComboBox<String> cbMaSV = new JComboBox<>();
    private final JComboBox<String> cbMaMH = new JComboBox<>();
    private final JTextField txtHocKy = new JTextField(14);
    private final JTextField txtDiemQT = new JTextField(14);
    private final JTextField txtDiemThi = new JTextField(14);
    private final JTextField txtFilterSV = new JTextField(14);

    public KetQuaPanel() {
        setLayout(new BorderLayout(8, 8));
        AppUtil.styleTable(table);
        txtID.setEnabled(false);

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Nhập / Cập nhật Điểm"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; inputPanel.add(new JLabel("Mã SV:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; inputPanel.add(cbMaSV, gbc);
        gbc.gridx = 2; gbc.gridy = 0; inputPanel.add(new JLabel("Mã MH:"), gbc);
        gbc.gridx = 3; gbc.gridy = 0; inputPanel.add(cbMaMH, gbc);

        gbc.gridx = 0; gbc.gridy = 1; inputPanel.add(new JLabel("Học Kỳ:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; inputPanel.add(txtHocKy, gbc);
        gbc.gridx = 2; gbc.gridy = 1; inputPanel.add(new JLabel("Điểm QT (0-10):"), gbc);
        gbc.gridx = 3; gbc.gridy = 1; inputPanel.add(txtDiemQT, gbc);

        gbc.gridx = 0; gbc.gridy = 2; inputPanel.add(new JLabel("Điểm Thi (0-10):"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; inputPanel.add(txtDiemThi, gbc);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Lọc bảng điểm theo Sinh Viên"));
        JButton btnFilter = new JButton("Lọc Theo Mã SV");
        JButton btnShowAll = new JButton("Hiện Tất Cả");
        filterPanel.add(new JLabel("Nhập Mã SV:"));
        filterPanel.add(txtFilterSV);
        filterPanel.add(btnFilter);
        filterPanel.add(btnShowAll);

        JPanel northGroup = new JPanel(new BorderLayout());
        northGroup.add(inputPanel, BorderLayout.CENTER);
        northGroup.add(filterPanel, BorderLayout.SOUTH);

        JPanel btnPanel = new JPanel();
        JButton btnAdd = new JButton("Thêm");
        JButton btnUpdate = new JButton("Sửa");
        JButton btnDelete = new JButton("Xóa");
        JButton btnReset = new JButton("Làm mới");
        JButton btnExport = new JButton("Xuất Excel (CSV)");
        btnPanel.add(btnAdd); btnPanel.add(btnUpdate); btnPanel.add(btnDelete); btnPanel.add(btnReset); btnPanel.add(btnExport);

        add(northGroup, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0 && !e.getValueIsAdjusting()) {
                txtID.setText(AppUtil.getCellText(model, row, 0));
                cbMaSV.setSelectedItem(AppUtil.getCellText(model, row, 1));
                cbMaMH.setSelectedItem(AppUtil.getCellText(model, row, 2));
                txtHocKy.setText(AppUtil.getCellText(model, row, 3));
                txtDiemQT.setText(AppUtil.getCellText(model, row, 4));
                txtDiemThi.setText(AppUtil.getCellText(model, row, 5));
            }
        });

        btnFilter.addActionListener(e -> {
            String sv = txtFilterSV.getText().trim();
            if (sv.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập mã sinh viên!");
                return;
            }
            renderTable(dao.getKetQuaByMaSV(sv));
        });

        btnShowAll.addActionListener(e -> {
            txtFilterSV.setText("");
            renderTable(dao.getAllKetQua());
        });

        btnAdd.addActionListener(e -> {
            KetQua kq = buildValidatedKQ(0);
            if (kq == null) return;
            if (dao.insertKetQua(kq)) {
                JOptionPane.showMessageDialog(this, "Nhập điểm thành công!");
                renderTable(dao.getAllKetQua());
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Nhập điểm thất bại! Sinh viên đã có điểm môn này trong cùng học kỳ.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnUpdate.addActionListener(e -> {
            if (txtID.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn dòng điểm cần sửa!");
                return;
            }
            KetQua kq = buildValidatedKQ(Integer.parseInt(txtID.getText().trim()));
            if (kq == null) return;
            if (dao.updateKetQua(kq)) {
                JOptionPane.showMessageDialog(this, "Cập nhật điểm thành công!");
                renderTable(dao.getAllKetQua());
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Cập nhật thất bại! Kiểm tra trùng (Mã SV, Mã MH, Học kỳ).", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn dòng điểm cần xóa!");
                return;
            }
            int id = Integer.parseInt(AppUtil.getCellText(model, row, 0));
            if (!AppUtil.confirmDelete(this, "Bạn có chắc muốn xóa bản ghi điểm ID = " + id + "?")) return;
            if (dao.deleteKetQua(id)) {
                JOptionPane.showMessageDialog(this, "Xóa thành công!");
                renderTable(dao.getAllKetQua());
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Xóa thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnReset.addActionListener(e -> resetForm());
        btnExport.addActionListener(e -> AppUtil.exportTableToCsv(this, table, "BangDiemSinhVien"));

        refreshData();
    }

    private KetQua buildValidatedKQ(int id) {
        String maSV = (String) cbMaSV.getSelectedItem();
        String maMH = (String) cbMaMH.getSelectedItem();
        String hocKy = txtHocKy.getText().trim();
        if (maSV == null || maMH == null || hocKy.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn Mã SV, Mã MH và nhập Học kỳ!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        try {
            float qt = Float.parseFloat(txtDiemQT.getText().trim());
            float thi = Float.parseFloat(txtDiemThi.getText().trim());
            if (qt < 0 || qt > 10 || thi < 0 || thi > 10) {
                JOptionPane.showMessageDialog(this, "Điểm phải nằm trong khoảng từ 0 đến 10!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
                return null;
            }
            return new KetQua(id, maSV, maMH, hocKy, qt, thi, 0, "", "");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Điểm phải là số hợp lệ!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }

    private void renderTable(List<KetQua> list) {
        model.setRowCount(0);
        for (KetQua kq : list) {
            model.addRow(new Object[]{
                    kq.getId(), kq.getMaSV(), kq.getMaMH(), kq.getHocKy(),
                    kq.getDiemQuaTrinh(), kq.getDiemThi(), kq.getDiemTongKet(), kq.getDiemChu(), kq.getKetQua()
            });
        }
    }

    private void resetForm() {
        txtID.setText("");
        if (cbMaSV.getItemCount() > 0) cbMaSV.setSelectedIndex(0);
        if (cbMaMH.getItemCount() > 0) cbMaMH.setSelectedIndex(0);
        txtHocKy.setText(""); txtDiemQT.setText(""); txtDiemThi.setText("");
        table.clearSelection();
    }

    @Override
    public void refreshData() {
        AppUtil.refillComboBox(cbMaSV, svDAO.getAllSinhVien().stream().map(SinhVien::getMaSV).collect(Collectors.toList()), null);
        AppUtil.refillComboBox(cbMaMH, mhDAO.getAllMonHoc().stream().map(MonHoc::getMaMH).collect(Collectors.toList()), null);
        renderTable(dao.getAllKetQua());
    }
}
