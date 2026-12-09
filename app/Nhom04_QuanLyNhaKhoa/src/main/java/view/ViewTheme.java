package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.BiConsumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;

public final class ViewTheme {

    public static final int RONG_COT_THAO_TAC = 160;
    public static final int RONG_COT_DU_LIEU = 140;

    private ViewTheme() {
    }

    public static final Color XANH = new Color(14, 165, 219);
    public static final Color XANH_DAM = new Color(10, 132, 184);
    public static final Color NEN = new Color(14, 165, 219);
    public static final Color TRANG = Color.WHITE;
    public static final Color NEN_TIM = new Color(245, 247, 249);
    public static final Color VIEN = new Color(222, 226, 230);
    public static final Color CHU = new Color(52, 58, 64);
    public static final Color CHU_NHAT = new Color(108, 117, 125);
    public static final Color XANH_LA = new Color(92, 184, 92);
    public static final Color CAM = new Color(240, 150, 40);
    public static final Color DO = new Color(217, 83, 79);
    public static final Color TIM = new Color(186, 104, 200);
    public static final Color VANG = new Color(240, 173, 78);
    public static final Color XANH_DUONG_NHAT = new Color(232, 244, 252);

    public static final Font FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_DAM = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_NHO = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_TRANG = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_SO = new Font("Segoe UI", Font.BOLD, 18);

    private static final DateTimeFormatter F_BAY_GIO = DateTimeFormatter.ofPattern("dd MMM yyyy hh:mm:ss a", Locale.ENGLISH);
    private static final DecimalFormat TIEN;

    static {
        DecimalFormatSymbols kyHieu = new DecimalFormatSymbols(Locale.US);
        TIEN = new DecimalFormat("#,##0", kyHieu);
    }

    public static void caiDat() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
        }
        UIManager.put("OptionPane.messageFont", FONT);
        UIManager.put("OptionPane.buttonFont", FONT);
    }

    public static String tien(long so) {
        return TIEN.format(so);
    }

    public static String bayGio() {
        return LocalDateTime.now().format(F_BAY_GIO);
    }

    public static JLabel tieuDeTrang(String chu) {
        JLabel lbl = new JLabel(chu);
        lbl.setFont(FONT_TRANG);
        lbl.setForeground(CHU);
        return lbl;
    }

    public static JLabel tieuDeMuc(String chu) {
        JLabel lbl = new JLabel(chu);
        lbl.setFont(FONT_DAM);
        lbl.setForeground(new Color(46, 160, 80));
        return lbl;
    }

    public static JLabel chuPhu(String chu) {
        JLabel lbl = new JLabel(chu);
        lbl.setFont(FONT);
        lbl.setForeground(CHU_NHAT);
        return lbl;
    }

    public static void vienNhap(JComponent c) {
        c.setFont(FONT);
        c.setForeground(CHU);
        c.setBackground(TRANG);
        c.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(VIEN),
                new EmptyBorder(6, 8, 6, 8)));
    }

    public static void vienHop(JComboBox<?> c) {
        c.setFont(FONT);
        c.setBackground(TRANG);
        c.setPreferredSize(new Dimension(160, 32));
    }

    public static void nutMau(JButton b, Color nen, Color chu) {
        b.setUI(new BasicButtonUI());
        b.setBackground(nen);
        b.setForeground(chu);
        b.setFont(FONT_DAM);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(8, 14, 8, 14));
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.putClientProperty("nenGoc", nen);
        if (b.getClientProperty("daHover") == null) {
            b.putClientProperty("daHover", Boolean.TRUE);
            b.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    Color goc = (Color) b.getClientProperty("nenGoc");
                    if (goc != null) {
                        b.setBackground(goc.brighter());
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    Color goc = (Color) b.getClientProperty("nenGoc");
                    if (goc != null) {
                        b.setBackground(goc);
                    }
                }
            });
        }
    }

    public static void nutChinh(JButton b) {
       nutMau(b, XANH, TRANG);
    }

    public static void nutPhu(JButton b) {
    	nutMau(b, DO, TRANG);
    }

    public static void nutXanh(JButton b) {
    	nutMau(b, XANH_LA, TRANG);
    }

    public static void nutCam(JButton b) {
    	nutMau(b, CAM, TRANG);
    }

    public static void nutXam(JButton b) {
    	nutMau(b, new Color(226, 230, 234), CHU);
    }

    public static void nutDo(JButton b) {
    	nutMau(b, DO, TRANG);
    }

    public static void nutTrong(JButton b) {
        b.setUI(new BasicButtonUI());
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setBorder(new EmptyBorder(8, 10, 8, 10));
        b.setForeground(TRANG);
        b.setFont(FONT_DAM);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static void nutLink(JButton b) {
        b.setUI(new BasicButtonUI());
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setBorder(new EmptyBorder(4, 8, 4, 8));
        b.setForeground(CHU);
        b.setFont(FONT);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static DefaultTableModel taoModel(String[] cot, boolean chon, boolean thaoTac) {
        int them = (chon ? 1 : 0) + (thaoTac ? 1 : 0);
        String[] dayDu = new String[cot.length + them];
        int i = 0;
        if (chon) {
            dayDu[i++] = "";
        }
        for (String c : cot) {
            dayDu[i++] = c;
        }
        if (thaoTac) {
            dayDu[i] = "Thao tác";
        }
        return new DefaultTableModel(dayDu, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return chon && column == 0;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                if (chon && column == 0) {
                    return Boolean.class;
                }
                return String.class;
            }
        };
    }

    public static Object[] dongBang(Object[] duLieu, boolean chon, boolean thaoTac) {
        int them = (chon ? 1 : 0) + (thaoTac ? 1 : 0);
        Object[] dong = new Object[duLieu.length + them];
        int i = 0;
        if (chon) {
            dong[i++] = Boolean.FALSE;
        }
        for (Object o : duLieu) {
            dong[i++] = o == null ? "" : String.valueOf(o);
        }
        if (thaoTac) {
            dong[i] = "Sửa      Xem      Xóa";
        }
        return dong;
    }

    public static void trangTriBang(JTable tbl) {
        tbl.setFont(FONT);
        tbl.setRowHeight(36);
        tbl.setForeground(CHU);
        tbl.setGridColor(VIEN);
        tbl.setShowHorizontalLines(true);
        tbl.setShowVerticalLines(false);
        tbl.setSelectionBackground(XANH_DUONG_NHAT);
        tbl.setSelectionForeground(CHU);
        tbl.setFillsViewportHeight(true);
        tbl.setAutoCreateRowSorter(false);
        JTableHeader dau = tbl.getTableHeader();
        dau.setReorderingAllowed(false);
        dau.setPreferredSize(new Dimension(0, 36));
        dau.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, false, false, row, column);
                lbl.setBackground(NEN_TIM);
                lbl.setForeground(CHU_NHAT);
                lbl.setFont(FONT_DAM);
                lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, VIEN));
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                return lbl;
            }
        });
        tbl.setDefaultRenderer(String.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String tenCot = table.getColumnName(column);
                String chu = value == null ? "" : value.toString();
                if (!isSelected) {
                    c.setBackground(TRANG);
                }
                if ("Thao tác".equals(tenCot)) {
                    c.setForeground(XANH_DAM);
                    if (c instanceof JLabel) {
                        ((JLabel) c).setHorizontalAlignment(SwingConstants.CENTER);
                    }
                } else if (c instanceof JLabel) {
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.LEFT);
                    if ("Hoạt động".equals(chu) || "Đã chi trả".equals(chu) || "Có".equals(chu) || "Đã duyệt".equals(chu)) {
                        c.setForeground(new Color(40, 150, 70));
                    } else if ("Mới".equals(chu) || "Đang điều trị".equals(chu)) {
                        c.setForeground(XANH_DAM);
                    } else if ("Hủy bỏ".equals(chu) || "Không".equals(chu)) {
                        c.setForeground(DO);
                    } else {
                        c.setForeground(CHU);
                    }
                }
                return c;
            }
        });
        for (int i = 0; i < tbl.getColumnCount(); i++) {
            String ten = tbl.getColumnName(i);
            TableColumn cot = tbl.getColumnModel().getColumn(i);
            cot.setPreferredWidth("Thao tác".equals(ten) ? RONG_COT_THAO_TAC : RONG_COT_DU_LIEU);
            cot.setMinWidth(80);
            if ("Thao tác".equals(ten)) {
                cot.setMaxWidth(RONG_COT_THAO_TAC);
            }
        }
        tbl.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
    }

    public static void canBangTheoKhung(JScrollPane scr, JTable tbl) {
        scr.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                canBang(tbl);
            }
        });
        canBang(tbl);
    }

    public static void canBang(JTable tbl) {
        if (tbl == null || tbl.getParent() == null) {
            return;
        }
        int rong = tbl.getParent().getWidth();
        if (rong <= 0) {
            return;
        }
        int tong = 0;
        for (int i = 0; i < tbl.getColumnCount(); i++) {
            tong += tbl.getColumnModel().getColumn(i).getPreferredWidth();
        }
        if (tong <= rong) {
            tbl.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        } else {
            tbl.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            for (int i = 0; i < tbl.getColumnCount(); i++) {
                TableColumn cot = tbl.getColumnModel().getColumn(i);
                cot.setWidth(cot.getPreferredWidth());
            }
        }
    }

    public static void ganThaoTac(JTable bang, BiConsumer<String, Integer> xuLy) {
        bang.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int cot = bang.columnAtPoint(e.getPoint());
                int hang = bang.rowAtPoint(e.getPoint());
                if (hang < 0 || cot < 0) {
                    return;
                }
                if (!"Thao tác".equals(bang.getColumnName(cot))) {
                    return;
                }
                int rong = bang.getCellRect(hang, cot, true).width;
                int x = e.getX() - bang.getCellRect(hang, cot, true).x;
                String lenh = "Sửa";
                if (x > rong * 2 / 3) {
                    lenh = "Xóa";
                } else if (x > rong / 3) {
                    lenh = "Xem";
                }
                int modelRow = bang.convertRowIndexToModel(hang);
                xuLy.accept(lenh, modelRow);
            }
        });
    }

    public static String demDong(int tu, int den, int tong) {
        if (tong <= 0) {
            return "Hiển thị 0 tới 0 của 0 kết quả, kết quả trên 1 trang";
        }
        return "Hiển thị " + tu + " tới " + den + " của " + tong + " kết quả, kết quả trên 1 trang";
    }
}
