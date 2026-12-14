package giaodien;

import dao.TaiKhoanDAO;
import model.TaiKhoan;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final TaiKhoanDAO dao = new TaiKhoanDAO();

    public LoginFrame() {
        setTitle("Đăng Nhập - Hệ Thống Quản Lý Sinh Viên");
        setSize(420, 260);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel panelTitle = new JPanel();
        panelTitle.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10));
        JLabel lblTitle = new JLabel("ĐĂNG NHẬP HỆ THỐNG");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 19));
        lblTitle.setForeground(new Color(25, 85, 155));
        panelTitle.add(lblTitle);
        add(panelTitle, BorderLayout.NORTH);

        JPanel panelForm = new JPanel(new GridLayout(2, 2, 10, 12));
        panelForm.setBorder(BorderFactory.createEmptyBorder(10, 35, 10, 35));
        panelForm.add(new JLabel("Tên đăng nhập:"));
        panelForm.add(txtUsername);
        panelForm.add(new JLabel("Mật khẩu:"));
        panelForm.add(txtPassword);
        add(panelForm, BorderLayout.CENTER);

        JPanel panelButton = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        JButton btnLogin = new JButton("Đăng nhập");
        JButton btnExit = new JButton("Thoát");
        panelButton.add(btnLogin);
        panelButton.add(btnExit);
        add(panelButton, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(btnLogin);

        btnLogin.addActionListener(e -> handleLogin());
        btnExit.addActionListener(e -> System.exit(0));
    }

    private void handleLogin() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        TaiKhoan tk = dao.login(user, pass);
        if (tk != null) {
            JOptionPane.showMessageDialog(this, "Đăng nhập thành công với quyền: " + tk.getRole());
            new MainFrame(tk).setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Tài khoản hoặc mật khẩu không chính xác (hoặc lỗi kết nối CSDL)!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
