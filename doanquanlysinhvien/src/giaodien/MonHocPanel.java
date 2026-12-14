package giaodien;

import dao.KhoaDAO;
import dao.MonHocDAO;
import model.Khoa;
import model.MonHoc;
import util.AppUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class MonHocPanel extends JPanel implements Refreshable {
    private final MonHocDAO dao = new MonHocDAO();
    private final KhoaDAO khoaDAO = new KhoaDAO();

    private final DefaultTableModel model = AppUtil.createReadOnlyModel(new String[]{"Mã MH", "Tên Môn Học", "Số Tín Chỉ", "Mã Khoa"});
    private final JTable table = new JTable(model);

    private final JTextField txtMaMH = new JTextField(15);
    private final JTextField txtTenMH = new JTextField(15);
    private final JTextField txtTinChi = new JTextField(15);
    private final JComboBox<String> cbMaKhoa = new JComboBox<>();
    private final JComboBox<String> cbFilterKhoa = new JComboBox<>();

    public MonHocPanel() {
        setLayout(new BorderLayout(8, 8));
        AppUtil.styleTable(table);

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Thông tin Môn Học"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; inputPanel.add(new JLabel("Mã MH:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; inputPanel.add(txtMaMH, gbc);
        gbc.gridx = 2; gbc.gridy = 0; inputPanel.add(new JLabel("Tên Môn Học:"), gbc);
        gbc.gridx = 3; gbc.gridy = 0; inputPanel.add(txtTenMH, gbc);

        gbc.gridx = 0; gbc.gridy = 1; inputPanel.add(new JLabel("Số Tín Chỉ (1-15):"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; inputPanel.add(txtTinChi, gbc);
        gbc.gridx = 2; gbc.gridy = 1; inputPanel.add(new JLabel("Mã Khoa:"), gbc);
        gbc.gridx = 3; gbc.gridy = 1; inputPanel.add(cbMaKhoa, gbc);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Lọc môn học theo Khoa"));
        JButton btnFilter = new JButton("Lọc Theo Khoa");
        JButton btnShowAll = new JButton("Hiện Tất Cả");
        filterPanel.add(new JLabel("Chọn khoa:"));
        filterPanel.add(cbFilterKhoa);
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
        btnPanel.add(btnAdd); btnPanel.add(btnUpdate); btnPanel.add(btnDelete); btnPanel.add(btnReset);

        add(northGroup, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0 && !e.getValueIsAdjusting()) {
                txtMaMH.setText(AppUtil.getCellText(model, row, 0));
                txtMaMH.setEnabled(false);
                txtTenMH.setText(AppUtil.getCellText(model, row, 1));
                txtTinChi.setText(AppUtil.getCellText(model, row, 2));
                cbMaKhoa.setSelectedItem(AppUtil.getCellText(model, row, 3));
            }
        });

        btnFilter.addActionListener(e -> {
            String khoa = (String) cbFilterKhoa.getSelectedItem();
            if (khoa == null || khoa.startsWith("--")) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn một khoa!");
                return;
            }
            renderTable(dao.getMonHocByKhoa(khoa));
        });

        btnShowAll.addActionListener(e -> {
            if (cbFilterKhoa.getItemCount() > 0) cbFilterKhoa.setSelectedIndex(0);
            renderTable(dao.getAllMonHoc());
        });

        btnAdd.addActionListener(e -> {
            if (!txtMaMH.isEnabled()) {
                JOptionPane.showMessageDialog(this, "Vui lòng bấm 'Làm mới' trước khi thêm mới!");
                return;
            }
            MonHoc mh = buildValidatedMH();
            if (mh == null) return;
            if (dao.insertMonHoc(mh)) {
                JOptionPane.showMessageDialog(this, "Thêm môn học thành công!");
                renderTable(dao.getAllMonHoc());
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Thêm thất bại! Kiểm tra Mã MH bị trùng.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnUpdate.addActionListener(e -> {
            if (txtMaMH.isEnabled() || txtMaMH.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn môn học cần sửa!");
                return;
            }
            MonHoc mh = buildValidatedMH();
            if (mh == null) return;
            if (dao.updateMonHoc(mh)) {
                JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
                renderTable(dao.getAllMonHoc());
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Cập nhật thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn môn học cần xóa!");
                return;
            }
            String maMH = AppUtil.getCellText(model, row, 0);
            if (!AppUtil.confirmDelete(this, "Bạn có chắc muốn xóa môn học '" + maMH + "'?")) return;
            if (dao.deleteMonHoc(maMH)) {
                JOptionPane.showMessageDialog(this, "Xóa thành công!");
                renderTable(dao.getAllMonHoc());
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Không thể xóa môn học đang có bảng điểm!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnReset.addActionListener(e -> resetForm());
        refreshData();
    }

    private MonHoc buildValidatedMH() {
        String maMH = txtMaMH.getText().trim();
        String tenMH = txtTenMH.getText().trim();
        String maKhoa = (String) cbMaKhoa.getSelectedItem();
        if (maMH.isEmpty() || tenMH.isEmpty() || maKhoa == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin môn học!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        try {
            int tc = Integer.parseInt(txtTinChi.getText().trim());
            if (tc < 1 || tc > 15) {
                JOptionPane.showMessageDialog(this, "Số tín chỉ phải từ 1 đến 15!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
                return null;
            }
            return new MonHoc(maMH, tenMH, tc, maKhoa);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Số tín chỉ phải là số nguyên!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }

    private void renderTable(List<MonHoc> list) {
        model.setRowCount(0);
        for (MonHoc mh : list) {
            model.addRow(new Object[]{mh.getMaMH(), mh.getTenMH(), mh.getSoTinChi(), mh.getMaKhoa()});
        }
    }

    private void resetForm() {
        txtMaMH.setText(""); txtMaMH.setEnabled(true);
        txtTenMH.setText(""); txtTinChi.setText("");
        if (cbMaKhoa.getItemCount() > 0) cbMaKhoa.setSelectedIndex(0);
        table.clearSelection();
    }

    @Override
    public void refreshData() {
        List<String> dsKhoa = khoaDAO.getAllKhoa().stream().map(Khoa::getMaKhoa).collect(Collectors.toList());
        AppUtil.refillComboBox(cbMaKhoa, dsKhoa, null);
        AppUtil.refillComboBox(cbFilterKhoa, dsKhoa, "-- Chọn Khoa để lọc --");
        renderTable(dao.getAllMonHoc());
    }
}
