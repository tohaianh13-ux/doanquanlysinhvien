package giaodien;

import dao.KhoaDAO;
import model.Khoa;
import util.AppUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class KhoaPanel extends JPanel implements Refreshable {
    private final KhoaDAO dao = new KhoaDAO();
    private final DefaultTableModel model = AppUtil.createReadOnlyModel(new String[]{"Mã Khoa", "Tên Khoa"});
    private final JTable table = new JTable(model);

    private final JTextField txtMaKhoa = new JTextField(16);
    private final JTextField txtTenKhoa = new JTextField(20);

    public KhoaPanel() {
        setLayout(new BorderLayout(8, 8));
        AppUtil.styleTable(table);

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Thông tin Khoa"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; inputPanel.add(new JLabel("Mã Khoa:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; inputPanel.add(txtMaKhoa, gbc);
        gbc.gridx = 2; gbc.gridy = 0; inputPanel.add(new JLabel("Tên Khoa:"), gbc);
        gbc.gridx = 3; gbc.gridy = 0; inputPanel.add(txtTenKhoa, gbc);

        JPanel btnPanel = new JPanel();
        JButton btnAdd = new JButton("Thêm");
        JButton btnUpdate = new JButton("Sửa");
        JButton btnDelete = new JButton("Xóa");
        JButton btnReset = new JButton("Làm mới");
        btnPanel.add(btnAdd); btnPanel.add(btnUpdate); btnPanel.add(btnDelete); btnPanel.add(btnReset);

        add(inputPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0 && !e.getValueIsAdjusting()) {
                txtMaKhoa.setText(AppUtil.getCellText(model, row, 0));
                txtMaKhoa.setEnabled(false);
                txtTenKhoa.setText(AppUtil.getCellText(model, row, 1));
            }
        });

        btnAdd.addActionListener(e -> {
            if (!txtMaKhoa.isEnabled()) {
                JOptionPane.showMessageDialog(this, "Vui lòng bấm 'Làm mới' trước khi thêm mới!");
                return;
            }
            String ma = txtMaKhoa.getText().trim(), ten = txtTenKhoa.getText().trim();
            if (ma.isEmpty() || ten.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Mã khoa và Tên khoa không được để trống!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (dao.insertKhoa(new Khoa(ma, ten))) {
                JOptionPane.showMessageDialog(this, "Thêm khoa thành công!");
                refreshData();
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Thêm thất bại! Mã khoa đã tồn tại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnUpdate.addActionListener(e -> {
            if (txtMaKhoa.isEnabled() || txtMaKhoa.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn khoa cần sửa!");
                return;
            }
            String ma = txtMaKhoa.getText().trim(), ten = txtTenKhoa.getText().trim();
            if (ten.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Tên khoa không được để trống!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (dao.updateKhoa(new Khoa(ma, ten))) {
                JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
                refreshData();
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Cập nhật thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn khoa cần xóa!");
                return;
            }
            String ma = AppUtil.getCellText(model, row, 0);
            if (!AppUtil.confirmDelete(this, "Bạn có chắc muốn xóa khoa '" + ma + "'?")) return;
            if (dao.deleteKhoa(ma)) {
                JOptionPane.showMessageDialog(this, "Xóa thành công!");
                refreshData();
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Không thể xóa khoa đang có lớp hoặc môn học!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnReset.addActionListener(e -> resetForm());
        refreshData();
    }

    private void resetForm() {
        txtMaKhoa.setText(""); txtMaKhoa.setEnabled(true);
        txtTenKhoa.setText("");
        table.clearSelection();
    }

    @Override
    public void refreshData() {
        model.setRowCount(0);
        for (Khoa k : dao.getAllKhoa()) {
            model.addRow(new Object[]{k.getMaKhoa(), k.getTenKhoa()});
        }
    }
}
