package giaodien;

import dao.TaiKhoanDAO;
import model.TaiKhoan;
import util.AppUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class TaiKhoanPanel extends JPanel implements Refreshable {
    private final TaiKhoan currentUser;
    private final TaiKhoanDAO dao = new TaiKhoanDAO();
    private final DefaultTableModel model = AppUtil.createReadOnlyModel(new String[]{"Tên Đăng Nhập", "Mật Khẩu (SHA-256)", "Quyền"});
    private final JTable table = new JTable(model);

    private final JTextField txtUsername = new JTextField(15);
    private final JPasswordField txtPassword = new JPasswordField(15);
    private final JComboBox<String> cbRole = new JComboBox<>(new String[]{"USER", "ADMIN"});

    public TaiKhoanPanel(TaiKhoan currentUser) {
        this.currentUser = currentUser;
        setLayout(new BorderLayout(8, 8));
        AppUtil.styleTable(table);

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Quản lý Tài khoản (Mật khẩu lưu dạng SHA-256)"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; inputPanel.add(new JLabel("Tên đăng nhập:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; inputPanel.add(txtUsername, gbc);
        gbc.gridx = 2; gbc.gridy = 0; inputPanel.add(new JLabel("Mật khẩu (>= 6 ký tự):"), gbc);
        gbc.gridx = 3; gbc.gridy = 0; inputPanel.add(txtPassword, gbc);
        gbc.gridx = 4; gbc.gridy = 0; inputPanel.add(new JLabel("Quyền:"), gbc);
        gbc.gridx = 5; gbc.gridy = 0; inputPanel.add(cbRole, gbc);

        JPanel btnPanel = new JPanel();
        JButton btnAdd = new JButton("Thêm tài khoản");
        JButton btnUpdateRole = new JButton("Đổi quyền");
        JButton btnResetPass = new JButton("Đặt lại mật khẩu");
        JButton btnDelete = new JButton("Xóa");
        JButton btnReset = new JButton("Làm mới");
        btnPanel.add(btnAdd); btnPanel.add(btnUpdateRole); btnPanel.add(btnResetPass); btnPanel.add(btnDelete); btnPanel.add(btnReset);

        add(inputPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0 && !e.getValueIsAdjusting()) {
                txtUsername.setText(AppUtil.getCellText(model, row, 0));
                txtUsername.setEnabled(false);
                txtPassword.setText("");
                cbRole.setSelectedItem(AppUtil.getCellText(model, row, 2));
            }
        });

        btnAdd.addActionListener(e -> {
            if (!txtUsername.isEnabled()) {
                JOptionPane.showMessageDialog(this, "Vui lòng bấm 'Làm mới' trước khi thêm tài khoản mới!");
                return;
            }
            String user = txtUsername.getText().trim();
            String pass = new String(txtPassword.getPassword()).trim();
            String role = (String) cbRole.getSelectedItem();
            if (user.isEmpty() || pass.length() < 6) {
                JOptionPane.showMessageDialog(this, "Tên đăng nhập không được trống và mật khẩu tối thiểu 6 ký tự!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (dao.insertTaiKhoan(user, pass, role)) {
                JOptionPane.showMessageDialog(this, "Thêm tài khoản thành công!");
                refreshData();
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Thêm thất bại! Tên đăng nhập đã tồn tại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnUpdateRole.addActionListener(e -> {
            if (txtUsername.isEnabled() || txtUsername.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn tài khoản trên bảng!");
                return;
            }
            String user = txtUsername.getText().trim();
            String role = (String) cbRole.getSelectedItem();
            if (user.equalsIgnoreCase(currentUser.getUsername()) && !"ADMIN".equalsIgnoreCase(role)) {
                JOptionPane.showMessageDialog(this, "Không thể tự hạ quyền tài khoản đang đăng nhập!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (dao.updateRole(user, role)) {
                JOptionPane.showMessageDialog(this, "Cập nhật quyền thành công!");
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "Cập nhật thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnResetPass.addActionListener(e -> {
            if (txtUsername.isEnabled() || txtUsername.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn tài khoản cần đặt lại mật khẩu!");
                return;
            }
            String user = txtUsername.getText().trim();
            String newPass = new String(txtPassword.getPassword()).trim();
            if (newPass.length() < 6) {
                JOptionPane.showMessageDialog(this, "Nhập mật khẩu mới (>= 6 ký tự) vào ô Mật khẩu trước khi bấm!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (dao.resetPassword(user, newPass)) {
                JOptionPane.showMessageDialog(this, "Đặt lại mật khẩu thành công cho '" + user + "'!");
                refreshData();
                txtPassword.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Đặt lại mật khẩu thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn tài khoản cần xóa!");
                return;
            }
            String user = AppUtil.getCellText(model, row, 0);
            if (user.equalsIgnoreCase(currentUser.getUsername())) {
                JOptionPane.showMessageDialog(this, "Không thể xóa tài khoản đang đăng nhập!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!AppUtil.confirmDelete(this, "Bạn có chắc muốn xóa tài khoản '" + user + "'?")) return;
            if (dao.deleteTaiKhoan(user)) {
                JOptionPane.showMessageDialog(this, "Xóa tài khoản thành công!");
                refreshData();
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Xóa thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnReset.addActionListener(e -> resetForm());
        refreshData();
    }

    private void resetForm() {
        txtUsername.setText(""); txtUsername.setEnabled(true);
        txtPassword.setText(""); cbRole.setSelectedIndex(0);
        table.clearSelection();
    }

    @Override
    public void refreshData() {
        model.setRowCount(0);
        for (TaiKhoan tk : dao.getAllTaiKhoan()) {
            model.addRow(new Object[]{tk.getUsername(), tk.getPassword(), tk.getRole()});
        }
    }
}
