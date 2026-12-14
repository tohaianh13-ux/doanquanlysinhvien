package giaodien;

import dao.LopDAO;
import dao.SinhVienDAO;
import model.Lop;
import model.SinhVien;
import util.AppUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class SinhVienPanel extends JPanel implements Refreshable {
    private final SinhVienDAO dao = new SinhVienDAO();
    private final LopDAO lopDAO = new LopDAO();

    private final DefaultTableModel model = AppUtil.createReadOnlyModel(
            new String[]{"Mã SV", "Họ Tên", "Giới Tính", "Ngày Sinh", "Địa Chỉ", "Email", "SĐT", "Mã Lớp"});
    private final JTable table = new JTable(model);

    private final JTextField txtMaSV = new JTextField(15);
    private final JTextField txtHoTen = new JTextField(15);
    private final JComboBox<String> cbGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ", "Khác"});
    private final JTextField txtNgaySinh = new JTextField(15);
    private final JTextField txtDiaChi = new JTextField(15);
    private final JTextField txtEmail = new JTextField(15);
    private final JTextField txtSDT = new JTextField(15);
    private final JComboBox<String> cbMaLop = new JComboBox<>();
    private final JComboBox<String> cbFilterLop = new JComboBox<>();
    private final JTextField txtSearch = new JTextField(14);

    public SinhVienPanel() {
        setLayout(new BorderLayout(8, 8));
        AppUtil.styleTable(table);

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Thông tin Sinh Viên"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; inputPanel.add(new JLabel("Mã SV:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; inputPanel.add(txtMaSV, gbc);
        gbc.gridx = 2; gbc.gridy = 0; inputPanel.add(new JLabel("Họ Tên:"), gbc);
        gbc.gridx = 3; gbc.gridy = 0; inputPanel.add(txtHoTen, gbc);

        gbc.gridx = 0; gbc.gridy = 1; inputPanel.add(new JLabel("Giới Tính:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; inputPanel.add(cbGioiTinh, gbc);
        gbc.gridx = 2; gbc.gridy = 1; inputPanel.add(new JLabel("Ngày Sinh (DD/MM/YYYY):"), gbc);
        gbc.gridx = 3; gbc.gridy = 1; inputPanel.add(txtNgaySinh, gbc);

        gbc.gridx = 0; gbc.gridy = 2; inputPanel.add(new JLabel("Địa Chỉ:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; inputPanel.add(txtDiaChi, gbc);
        gbc.gridx = 2; gbc.gridy = 2; inputPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 3; gbc.gridy = 2; inputPanel.add(txtEmail, gbc);

        gbc.gridx = 0; gbc.gridy = 3; inputPanel.add(new JLabel("Số Điện Thoại:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3; inputPanel.add(txtSDT, gbc);
        gbc.gridx = 2; gbc.gridy = 3; inputPanel.add(new JLabel("Mã Lớp:"), gbc);
        gbc.gridx = 3; gbc.gridy = 3; inputPanel.add(cbMaLop, gbc);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Tìm kiếm & Lọc danh sách"));
        JButton btnSearch = new JButton("Tìm kiếm");
        JButton btnFilter = new JButton("Lọc Theo Lớp");
        JButton btnShowAll = new JButton("Hiện Tất Cả");
        filterPanel.add(new JLabel("Mã/Tên SV:"));
        filterPanel.add(txtSearch);
        filterPanel.add(btnSearch);
        filterPanel.add(new JLabel("  |  Lớp:"));
        filterPanel.add(cbFilterLop);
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
                txtMaSV.setText(AppUtil.getCellText(model, row, 0));
                txtMaSV.setEnabled(false);
                txtHoTen.setText(AppUtil.getCellText(model, row, 1));
                cbGioiTinh.setSelectedItem(AppUtil.getCellText(model, row, 2));
                txtNgaySinh.setText(AppUtil.getCellText(model, row, 3));
                txtDiaChi.setText(AppUtil.getCellText(model, row, 4));
                txtEmail.setText(AppUtil.getCellText(model, row, 5));
                txtSDT.setText(AppUtil.getCellText(model, row, 6));
                cbMaLop.setSelectedItem(AppUtil.getCellText(model, row, 7));
            }
        });

        btnSearch.addActionListener(e -> {
            String kw = txtSearch.getText().trim();
            if (kw.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập mã hoặc tên sinh viên!");
                return;
            }
            renderTable(dao.searchSinhVien(kw));
        });

        btnFilter.addActionListener(e -> {
            String lop = (String) cbFilterLop.getSelectedItem();
            if (lop == null || lop.startsWith("--")) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn một lớp cụ thể!");
                return;
            }
            renderTable(dao.getSinhVienByLop(lop));
        });

        btnShowAll.addActionListener(e -> {
            txtSearch.setText("");
            if (cbFilterLop.getItemCount() > 0) cbFilterLop.setSelectedIndex(0);
            renderTable(dao.getAllSinhVien());
        });

        btnAdd.addActionListener(e -> {
            if (!txtMaSV.isEnabled()) {
                JOptionPane.showMessageDialog(this, "Vui lòng bấm 'Làm mới' trước khi thêm mới!");
                return;
            }
            SinhVien sv = buildValidatedSV();
            if (sv == null) return;
            if (dao.insertSinhVien(sv)) {
                JOptionPane.showMessageDialog(this, "Thêm sinh viên thành công!");
                renderTable(dao.getAllSinhVien());
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Thêm thất bại! Kiểm tra Mã SV hoặc Email bị trùng.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnUpdate.addActionListener(e -> {
            if (txtMaSV.isEnabled() || txtMaSV.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn sinh viên cần sửa trên bảng!");
                return;
            }
            SinhVien sv = buildValidatedSV();
            if (sv == null) return;
            if (dao.updateSinhVien(sv)) {
                JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
                renderTable(dao.getAllSinhVien());
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Cập nhật thất bại! Kiểm tra Email bị trùng.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn sinh viên cần xóa!");
                return;
            }
            String maSV = AppUtil.getCellText(model, row, 0);
            if (!AppUtil.confirmDelete(this, "Bạn có chắc muốn xóa sinh viên '" + maSV + "'?")) return;
            if (dao.deleteSinhVien(maSV)) {
                JOptionPane.showMessageDialog(this, "Xóa thành công!");
                renderTable(dao.getAllSinhVien());
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Không thể xóa sinh viên đang có dữ liệu bảng điểm!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnReset.addActionListener(e -> resetForm());
        btnExport.addActionListener(e -> AppUtil.exportTableToCsv(this, table, "DanhSachSinhVien"));

        refreshData();
    }

    private SinhVien buildValidatedSV() {
        String maSV = txtMaSV.getText().trim();
        String hoTen = txtHoTen.getText().trim();
        String gioiTinh = (String) cbGioiTinh.getSelectedItem();
        String ngaySql = AppUtil.toSqlDate(txtNgaySinh.getText());
        String diaChi = txtDiaChi.getText().trim();
        String email = txtEmail.getText().trim();
        String sdt = txtSDT.getText().trim();
        String maLop = (String) cbMaLop.getSelectedItem();

        if (maSV.isEmpty() || hoTen.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Mã SV, Họ tên và Email không được để trống!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (ngaySql == null) {
            JOptionPane.showMessageDialog(this, "Ngày sinh không hợp lệ (định dạng DD/MM/YYYY)!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            JOptionPane.showMessageDialog(this, "Email không đúng định dạng!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (!sdt.isEmpty() && !sdt.matches("^\\d{9,11}$")) {
            JOptionPane.showMessageDialog(this, "Số điện thoại phải gồm 9–11 chữ số!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (maLop == null || maLop.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Chưa có lớp học nào!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return new SinhVien(maSV, hoTen, gioiTinh, ngaySql, diaChi, email, sdt, maLop);
    }

    private void renderTable(List<SinhVien> list) {
        model.setRowCount(0);
        for (SinhVien sv : list) {
            model.addRow(new Object[]{
                    sv.getMaSV(), sv.getHoTen(), sv.getGioiTinh(), AppUtil.toVnDate(sv.getNgaySinh()),
                    sv.getDiaChi(), sv.getEmail(), sv.getSoDienThoai(), sv.getMaLop()
            });
        }
    }

    private void resetForm() {
        txtMaSV.setText(""); txtMaSV.setEnabled(true);
        txtHoTen.setText(""); cbGioiTinh.setSelectedIndex(0);
        txtNgaySinh.setText(""); txtDiaChi.setText(""); txtEmail.setText(""); txtSDT.setText("");
        if (cbMaLop.getItemCount() > 0) cbMaLop.setSelectedIndex(0);
        table.clearSelection();
    }

    @Override
    public void refreshData() {
        List<String> dsLop = lopDAO.getAllLop().stream().map(Lop::getMaLop).collect(Collectors.toList());
        AppUtil.refillComboBox(cbMaLop, dsLop, null);
        AppUtil.refillComboBox(cbFilterLop, dsLop, "-- Chọn Lớp để lọc --");
        renderTable(dao.getAllSinhVien());
    }
}
