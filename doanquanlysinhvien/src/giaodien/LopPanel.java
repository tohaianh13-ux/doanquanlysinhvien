package giaodien;

import dao.KhoaDAO;
import dao.LopDAO;
import model.Khoa;
import model.Lop;
import util.AppUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class LopPanel extends JPanel implements Refreshable {
    private final LopDAO dao = new LopDAO();
    private final KhoaDAO khoaDAO = new KhoaDAO();

    private final DefaultTableModel model = AppUtil.createReadOnlyModel(new String[]{"Mã Lớp", "Tên Lớp", "Mã Khoa"});
    private final JTable table = new JTable(model);

    private final JTextField txtMaLop = new JTextField(15);
    private final JTextField txtTenLop = new JTextField(15);
    private final JComboBox<String> cbMaKhoa = new JComboBox<>();
    private final JComboBox<String> cbFilterKhoa = new JComboBox<>();

    public LopPanel() {
        setLayout(new BorderLayout(8, 8));
        AppUtil.styleTable(table);

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Thông tin Lớp Học"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; inputPanel.add(new JLabel("Mã Lớp:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; inputPanel.add(txtMaLop, gbc);
        gbc.gridx = 2; gbc.gridy = 0; inputPanel.add(new JLabel("Tên Lớp:"), gbc);
        gbc.gridx = 3; gbc.gridy = 0; inputPanel.add(txtTenLop, gbc);
        gbc.gridx = 0; gbc.gridy = 1; inputPanel.add(new JLabel("Mã Khoa:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; inputPanel.add(cbMaKhoa, gbc);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Lọc lớp học theo Khoa"));
        JButton btnFilter = new JButton("Lọc Lớp Theo Khoa");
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
                txtMaLop.setText(AppUtil.getCellText(model, row, 0));
                txtMaLop.setEnabled(false);
                txtTenLop.setText(AppUtil.getCellText(model, row, 1));
                cbMaKhoa.setSelectedItem(AppUtil.getCellText(model, row, 2));
            }
        });

        btnFilter.addActionListener(e -> {
            String khoa = (String) cbFilterKhoa.getSelectedItem();
            if (khoa == null || khoa.startsWith("--")) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn khoa!");
                return;
            }
            renderTable(dao.getLopByKhoa(khoa));
        });

        btnShowAll.addActionListener(e -> {
            if (cbFilterKhoa.getItemCount() > 0) cbFilterKhoa.setSelectedIndex(0);
            renderTable(dao.getAllLop());
        });

        btnAdd.addActionListener(e -> {
            if (!txtMaLop.isEnabled()) {
                JOptionPane.showMessageDialog(this, "Vui lòng bấm 'Làm mới' trước khi thêm mới!");
                return;
            }
            String ma = txtMaLop.getText().trim(), ten = txtTenLop.getText().trim(), khoa = (String) cbMaKhoa.getSelectedItem();
            if (ma.isEmpty() || ten.isEmpty() || khoa == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin lớp!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (dao.insertLop(new Lop(ma, ten, khoa))) {
                JOptionPane.showMessageDialog(this, "Thêm lớp thành công!");
                renderTable(dao.getAllLop());
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Thêm lớp thất bại! Kiểm tra Mã lớp bị trùng.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnUpdate.addActionListener(e -> {
            if (txtMaLop.isEnabled() || txtMaLop.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn lớp cần sửa!");
                return;
            }
            String ma = txtMaLop.getText().trim(), ten = txtTenLop.getText().trim(), khoa = (String) cbMaKhoa.getSelectedItem();
            if (ten.isEmpty() || khoa == null) {
                JOptionPane.showMessageDialog(this, "Tên lớp và Khoa không được để trống!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (dao.updateLop(new Lop(ma, ten, khoa))) {
                JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
                renderTable(dao.getAllLop());
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Cập nhật thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn lớp cần xóa!");
                return;
            }
            String maLop = AppUtil.getCellText(model, row, 0);
            if (!AppUtil.confirmDelete(this, "Bạn có chắc muốn xóa lớp '" + maLop + "'?")) return;
            if (dao.deleteLop(maLop)) {
                JOptionPane.showMessageDialog(this, "Xóa lớp thành công!");
                renderTable(dao.getAllLop());
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Không thể xóa lớp đang chứa sinh viên!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnReset.addActionListener(e -> resetForm());
        refreshData();
    }

    private void renderTable(List<Lop> list) {
        model.setRowCount(0);
        for (Lop l : list) {
            model.addRow(new Object[]{l.getMaLop(), l.getTenLop(), l.getMaKhoa()});
        }
    }

    private void resetForm() {
        txtMaLop.setText(""); txtMaLop.setEnabled(true);
        txtTenLop.setText("");
        if (cbMaKhoa.getItemCount() > 0) cbMaKhoa.setSelectedIndex(0);
        table.clearSelection();
    }

    @Override
    public void refreshData() {
        List<String> dsKhoa = khoaDAO.getAllKhoa().stream().map(Khoa::getMaKhoa).collect(Collectors.toList());
        AppUtil.refillComboBox(cbMaKhoa, dsKhoa, null);
        AppUtil.refillComboBox(cbFilterKhoa, dsKhoa, "-- Chọn Khoa --");
        renderTable(dao.getAllLop());
    }
}
