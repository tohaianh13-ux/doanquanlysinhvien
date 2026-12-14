package util;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;

public class AppUtil {
    private static final DateTimeFormatter VN_DATE_FMT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter SQL_DATE_FMT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    public static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Không hỗ trợ thuật toán SHA-256", e);
        }
    }

    public static String toSqlDate(String vnDate) {
        try {
            return LocalDate.parse(vnDate.trim(), VN_DATE_FMT).format(SQL_DATE_FMT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static String toVnDate(String sqlDate) {
        if (sqlDate == null || sqlDate.trim().isEmpty()) return "";
        try {
            return LocalDate.parse(sqlDate.trim(), SQL_DATE_FMT).format(VN_DATE_FMT);
        } catch (DateTimeParseException e) {
            return sqlDate;
        }
    }

    public static DefaultTableModel createReadOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static String getCellText(DefaultTableModel model, int row, int col) {
        Object val = model.getValueAt(row, col);
        return val != null ? val.toString() : "";
    }

    public static boolean confirmDelete(Component parent, String message) {
        return JOptionPane.showConfirmDialog(
                parent, message, "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE
        ) == JOptionPane.YES_OPTION;
    }

    public static void refillComboBox(JComboBox<String> cb, List<String> items, String placeholder) {
        Object current = cb.getSelectedItem();
        cb.removeAllItems();
        if (placeholder != null) {
            cb.addItem(placeholder);
        }
        for (String item : items) {
            cb.addItem(item);
        }
        if (current != null) {
            cb.setSelectedItem(current);
        }
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
    }

    public static void exportTableToCsv(Component parent, JTable table, String defaultName) {
        if (table.getRowCount() == 0) {
            JOptionPane.showMessageDialog(parent, "Bảng đang trống, không có dữ liệu để xuất!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Xuất file Excel (CSV)");
        chooser.setSelectedFile(new File(defaultName + ".csv"));
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));

        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getAbsolutePath() + ".csv");
        }

        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            bw.write('\uFEFF');
            int cols = table.getColumnCount();
            for (int c = 0; c < cols; c++) {
                bw.write(escapeCsv(table.getColumnName(c)));
                if (c < cols - 1) bw.write(",");
            }
            bw.newLine();

            for (int r = 0; r < table.getRowCount(); r++) {
                for (int c = 0; c < cols; c++) {
                    Object val = table.getValueAt(r, c);
                    bw.write(escapeCsv(val == null ? "" : val.toString()));
                    if (c < cols - 1) bw.write(",");
                }
                bw.newLine();
            }
            JOptionPane.showMessageDialog(parent, "Xuất file thành công:\n" + file.getAbsolutePath(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(parent, "Lỗi khi xuất file: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String escapeCsv(String value) {
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
