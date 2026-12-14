package giaodien;

import dao.TaiKhoanDAO;
import model.TaiKhoan;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private final TaiKhoan currentUser;
    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();

    public MainFrame(TaiKhoan user) {
        this.currentUser = user;
        setTitle("HỆ THỐNG QUẢN LÝ SINH VIÊN - Quyền: " + user.getRole());
        setSize(1240, 780);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(25, 85, 155));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JLabel lblTitle = new JLabel("HỆ THỐNG QUẢN LÝ SINH VIÊN  |  Xin chào: " + currentUser.getUsername() + " (" + currentUser.getRole() + ")");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTitle.setForeground(Color.WHITE);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightActions.setOpaque(false);
        JButton btnChangePass = new JButton("Đổi mật khẩu");
        JButton btnLogout = new JButton("Đăng xuất");
        rightActions.add(btnChangePass);
        rightActions.add(btnLogout);

        headerPanel.add(lblTitle, BorderLayout.WEST);
        headerPanel.add(rightActions, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        btnChangePass.addActionListener(e -> showChangePasswordDialog());
        btnLogout.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn đăng xuất?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                new LoginFrame().setVisible(true);
                this.dispose();
            }
        });

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Quản Lý Sinh Viên", new SinhVienPanel());
        tabbedPane.addTab("Quản Lý Môn Học", new MonHocPanel());
        tabbedPane.addTab("Quản Lý Điểm / Kết Quả", new KetQuaPanel());
        tabbedPane.addTab("Quản Lý Lớp", new LopPanel());
        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            tabbedPane.addTab("Quản Lý Khoa", new KhoaPanel());
            tabbedPane.addTab("Quản Lý Tài Khoản", new TaiKhoanPanel(currentUser));
        }
        tabbedPane.addTab("Thống Kê & GPA", new ThongKePanel());

        tabbedPane.addChangeListener(e -> {
            Component selected = tabbedPane.getSelectedComponent();
            if (selected instanceof Refreshable) {
                ((Refreshable) selected).refreshData();
            }
        });

        add(tabbedPane, BorderLayout.CENTER);
    }

    private void showChangePasswordDialog() {
        JPasswordField txtOld = new JPasswordField(16);
        JPasswordField txtNew = new JPasswordField(16);
        JPasswordField txtConfirm = new JPasswordField(16);

        JPanel panel = new JPanel(new GridLayout(3, 2, 8, 8));
        panel.add(new JLabel("Mật khẩu hiện tại:"));
        panel.add(txtOld);
        panel.add(new JLabel("Mật khẩu mới (>= 6 ký tự):"));
        panel.add(txtNew);
        panel.add(new JLabel("Nhập lại mật khẩu mới:"));
        panel.add(txtConfirm);

        int option = JOptionPane.showConfirmDialog(this, panel, "Đổi mật khẩu", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (option != JOptionPane.OK_OPTION) return;

        String oldPass = new String(txtOld.getPassword()).trim();
        String newPass = new String(txtNew.getPassword()).trim();
        String confirmPass = new String(txtConfirm.getPassword()).trim();

        if (newPass.length() < 6) {
            JOptionPane.showMessageDialog(this, "Mật khẩu mới phải có ít nhất 6 ký tự!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!newPass.equals(confirmPass)) {
            JOptionPane.showMessageDialog(this, "Mật khẩu xác nhận không khớp!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (taiKhoanDAO.changePassword(currentUser.getUsername(), oldPass, newPass)) {
            JOptionPane.showMessageDialog(this, "Đổi mật khẩu thành công!");
        } else {
            JOptionPane.showMessageDialog(this, "Mật khẩu hiện tại không đúng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}
