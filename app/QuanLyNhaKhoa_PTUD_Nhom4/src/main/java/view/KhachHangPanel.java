package view;

import entity.ChiNhanh;
import entity.KhachHang;
import entity.NhanVien;
import entity.NhomKhachHang;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import service.impl.DanhMuc_Service;
import service.impl.KhachHang_Service;

public class KhachHangPanel extends JPanel {

    private static final String[] COT = {
        "Mã KH", "Họ và tên", "Giới tính", "Ngày sinh", "Số điện thoại", "Email", "Địa chỉ", "CCCD",
        "Ghi chú", "Nhóm KH", "Chi nhánh", "Lý do khám", "Tiền sử bệnh", "Dị ứng",
        "Bác sĩ", "Tư vấn", "Số lần khám", "Lần khám gần nhất", "Ngày tạo"
    };

    @FunctionalInterface
    public interface MoHoSoKeHoach {

        void mo(String ma, String ten, String sdt, String email, String diaChi, String lyDo);
    }

    private final MoHoSoKeHoach moKeHoach;
    private final Consumer<String> moToaThuoc;
    private final KhachHang_Service khachHangService = new KhachHang_Service();
    private final DanhMuc_Service danhMucService = new DanhMuc_Service();
    private final DefaultTableModel model;
    private final JTable bang;
    private final JTextField txtTim = new JTextField();
    private final JPanel panelLocThem = new JPanel(new GridLayout(2, 6, 8, 8));
    private final JLabel lblDem = new JLabel();
    private int demMa = 1;

    public KhachHangPanel(MoHoSoKeHoach moKeHoach) {
        this(moKeHoach, null);
    }

    public KhachHangPanel(MoHoSoKeHoach moKeHoach, Consumer<String> moToaThuoc) {
        this.moKeHoach = moKeHoach;
        this.moToaThuoc = moToaThuoc;
        setOpaque(false);
        setBorder(new EmptyBorder(8, 8, 8, 8));
        JPanel pnlthe = new JPanel(new BorderLayout(0, 8));
        pnlthe.setBackground(ViewTheme.TRANG);
        pnlthe.setBorder(new EmptyBorder(12, 14, 12, 14));

        JLabel tieuDe = ViewTheme.tieuDeTrang("Khách hàng");
        JButton btnToa = new JButton("Toa thuốc");
        JButton btnThem = new JButton("Thêm khách hàng");
        ViewTheme.nutXanh(btnToa);
        ViewTheme.nutCam(btnThem);
        btnThem.addActionListener(e -> moForm(-1));
        btnToa.addActionListener(e -> moToaChoKhach());

        JPanel pnlDau = new JPanel(new BorderLayout());
        pnlDau.setOpaque(false);
        pnlDau.add(tieuDe, BorderLayout.WEST);
        JPanel pnlPhai = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlPhai.setOpaque(false);
        pnlPhai.add(btnToa);
        pnlPhai.add(btnThem);
        pnlDau.add(pnlPhai, BorderLayout.EAST);

        ViewTheme.vienNhap(txtTim);
        txtTim.setPreferredSize(new Dimension(220, 32));
        JButton btnTim = new JButton("Tìm");
        ViewTheme.nutChinh(btnTim);
        btnTim.addActionListener(e -> loc());
        txtTim.addActionListener(e -> loc());

        panelLocThem.setOpaque(false);
        panelLocThem.setVisible(false);
        panelLocThem.add(hop("Giới tính", "Tất cả", "Nam", "Nữ"));
        panelLocThem.add(hop("Nguồn", "Tất cả", "Cư dân", "Facebook"));
        panelLocThem.add(o("Ngày điều trị"));
        panelLocThem.add(o("Ngày hẹn"));
        panelLocThem.add(o("Ngày tạo"));
        panelLocThem.add(hop("Nhóm khách hàng", "Tất cả", "PTUD", "VIP"));
        panelLocThem.add(o("Chọn độ tuổi hoặc tháng sinh"));
        panelLocThem.add(o("Số tiền đã thanh toán"));
        panelLocThem.add(o("Số tiền dịch vụ"));
        panelLocThem.add(o("Số tiền nợ còn lại"));
        JButton btnLess = new JButton("Less");
        ViewTheme.nutChinh(btnLess);
        panelLocThem.add(btnLess);
        btnLess.addActionListener(e -> panelLocThem.setVisible(false));

        JPanel pnlDong1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        pnlDong1.setOpaque(false);
        pnlDong1.add(txtTim);
        pnlDong1.add(btnTim);

        JPanel pnlVungLoc = new JPanel(new BorderLayout());
        pnlVungLoc.setOpaque(false);
        pnlVungLoc.add(pnlDong1, BorderLayout.NORTH);
        pnlVungLoc.add(panelLocThem, BorderLayout.CENTER);

        model = ViewTheme.taoModel(COT, false, true);
        bang = new JTable(model);
        ViewTheme.trangTriBang(bang);
        ViewTheme.ganThaoTac(bang, (lenh, hang) -> xuLy(lenh, hang));
        bang.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && bang.rowAtPoint(e.getPoint()) >= 0
                        && bang.columnAtPoint(e.getPoint()) != bang.getColumnCount() - 1) {
                    moHoSo(bang.convertRowIndexToModel(bang.rowAtPoint(e.getPoint())));
                }
            }
        });

        JScrollPane scrBang = new JScrollPane(bang);
        scrBang.setBorder(BorderFactory.createLineBorder(ViewTheme.VIEN));
        scrBang.setPreferredSize(new Dimension(400, 220));
        scrBang.getViewport().setBackground(ViewTheme.TRANG);
        ViewTheme.canBangTheoKhung(scrBang, bang);

        lblDem.setFont(ViewTheme.FONT_NHO);
        lblDem.setForeground(ViewTheme.CHU_NHAT);
        JPanel pnlChan = new JPanel(new BorderLayout());
        pnlChan.setOpaque(false);
        JPanel pnlTrai = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        pnlTrai.setOpaque(false);
        pnlTrai.add(new JLabel("Display"));
        JComboBox<String> cmbSoBanGhi = new JComboBox<String>(new String[]{"15", "10", "25"});
        ViewTheme.vienHop(cmbSoBanGhi);
        pnlTrai.add(cmbSoBanGhi);
        pnlTrai.add(new JLabel("records"));
        pnlTrai.add(lblDem);
        pnlChan.add(pnlTrai, BorderLayout.WEST);

        pnlthe.add(pnlDau, BorderLayout.NORTH);
        JPanel pnlGiua = new JPanel(new BorderLayout(0, 8));
        pnlGiua.setOpaque(false);
        pnlGiua.add(pnlVungLoc, BorderLayout.NORTH);
        pnlGiua.add(scrBang, BorderLayout.CENTER);
        pnlthe.add(pnlGiua, BorderLayout.CENTER);
        pnlthe.add(pnlChan, BorderLayout.SOUTH);
        setLayout(new BorderLayout());
        add(pnlthe, BorderLayout.CENTER);
        taiLai();
    }

    public void taiLai() {
        new SwingWorker<List<KhachHang>, Void>() {
            @Override
            protected List<KhachHang> doInBackground() {
                return khachHangService.findAllKhachHang();
            }

            @Override
            protected void done() {
                try {
                    napBang(get());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(KhachHangPanel.this,
                            "Không tải được danh sách khách hàng.\n" + ex.getMessage(),
                            "Lỗi", JOptionPane.ERROR_MESSAGE);
                    napBang(List.of());
                }
            }
        }.execute();
    }

    private void napBang(List<KhachHang> ds) {
        model.setRowCount(0);
        int max = 0;
        for (KhachHang kh : ds) {
            model.addRow(ViewTheme.dongBang(dongTuEntity(kh), false, true));
            try {
                max = Math.max(max, Integer.parseInt(kh.getMaKH()));
            } catch (Exception ignored) {
            }
        }
        demMa = max + 1;
        lblDem.setText(ViewTheme.demDong(ds.isEmpty() ? 0 : 1, ds.size(), ds.size()));
        loc();
    }

    private Object[] dongTuEntity(KhachHang kh) {
        return new Object[]{
            kh.getMaKH(),
            kh.getHoTen(),
            nullToEmpty(kh.getGioiTinh()),
            NgayUtil.fmt(kh.getNgaySinh()),
            nullToEmpty(kh.getSoDienThoai()),
            nullToEmpty(kh.getEmail()),
            nullToEmpty(kh.getDiaChi()),
            nullToEmpty(kh.getCccd()),
            nullToEmpty(kh.getGhiChu()),
            nullToEmpty(entity.Refs.maNhomKh(kh.getNhomKhachHang())),
            nullToEmpty(entity.Refs.maCn(kh.getChiNhanh())),
            nullToEmpty(kh.getLyDoKham()),
            nullToEmpty(kh.getTienSuBenh()),
            nullToEmpty(kh.getDiUng()),
            nullToEmpty(entity.Refs.maNv(kh.getBacSi())),
            nullToEmpty(entity.Refs.maNv(kh.getTuVan())),
            String.valueOf(kh.getSoLanKham()),
            NgayUtil.fmt(kh.getLanKhamGanNhat()),
            NgayUtil.fmt(kh.getNgayTao())
        };
    }

    public void tim(String tuKhoa) {
        txtTim.setText(tuKhoa == null ? "" : tuKhoa);
        loc();
    }

    private void loc() {
        String tuKhoa = txtTim.getText().trim().toLowerCase();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        bang.setRowSorter(sorter);
        if (tuKhoa.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(tuKhoa)));
        }
    }

    private void moToaChoKhach() {
        int hang = bang.getSelectedRow();
        if (hang < 0 && bang.getRowCount() > 0) {
            hang = 0;
        }
        if (hang < 0) {
            JOptionPane.showMessageDialog(this, "Chọn khách hàng trước.");
            return;
        }
        int modelHang = bang.convertRowIndexToModel(hang);
        String maKH = String.valueOf(model.getValueAt(modelHang, 0));
        if (moToaThuoc != null) {
            moToaThuoc.accept(maKH);
        }
    }

    private void xuLy(String lenh, int hang) {
        if ("Xóa".equals(lenh)) {
            if (JOptionPane.showConfirmDialog(this, "Xóa khách hàng này?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                String ma = String.valueOf(model.getValueAt(hang, 0));
                try {
                    khachHangService.delete(ma);
                    taiLai();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Không xóa được khách hàng.\n" + ex.getMessage());
                }
            }
            return;
        }
        if ("Xem".equals(lenh)) {
            moHoSo(hang);
            return;
        }
        moForm(hang);
    }

    private void moHoSo(int hang) {
        if (moKeHoach != null) {
            moKeHoach.mo(
                    String.valueOf(model.getValueAt(hang, 0)),
                    String.valueOf(model.getValueAt(hang, 1)),
                    String.valueOf(model.getValueAt(hang, 4)),
                    String.valueOf(model.getValueAt(hang, 5)),
                    String.valueOf(model.getValueAt(hang, 6)),
                    String.valueOf(model.getValueAt(hang, 11)));
        }
    }

    private void moForm(int hang) {
        boolean sua = hang >= 0;
        Window w = SwingUtilities.getWindowAncestor(this);
        JDialog d = new JDialog(w, sua ? "Cập nhật khách hàng" : "Thêm khách hàng", Dialog.ModalityType.APPLICATION_MODAL);
        d.setLayout(new BorderLayout());
        JPanel pnlNoi = new JPanel(new GridLayout(1, 2, 18, 0));
        pnlNoi.setBackground(ViewTheme.TRANG);
        pnlNoi.setBorder(new EmptyBorder(12, 16, 12, 16));

        JTextField txtma = oForm(sua ? String.valueOf(model.getValueAt(hang, 0)) : String.format("%04d", demMa));
        txtma.setEditable(false);
        JTextField txtten = oForm(sua ? String.valueOf(model.getValueAt(hang, 1)) : "");
        JTextField txtsdt = oForm(sua ? String.valueOf(model.getValueAt(hang, 4)) : "");
        JTextField txtemail = oForm(sua ? String.valueOf(model.getValueAt(hang, 5)) : "");
        JTextField txtcccd = oForm(sua ? String.valueOf(model.getValueAt(hang, 7)) : "");
        JComboBox<String> cmbGioi = new JComboBox<String>(new String[]{"Nam", "Nữ", "Khác"});
        ViewTheme.vienHop(cmbGioi);
        if (sua) {
            cmbGioi.setSelectedItem(model.getValueAt(hang, 2));
        }
        JTextField txtngaySinh = oForm(sua ? String.valueOf(model.getValueAt(hang, 3)) : "");
        JTextField txtdiaChi = oForm(sua ? String.valueOf(model.getValueAt(hang, 6)) : "");
        JTextField txtghi = oForm(sua ? String.valueOf(model.getValueAt(hang, 8)) : "");
        JComboBox<String> cmbChiNhanh = new JComboBox<String>();
        for (ChiNhanh chiNhanh : danhMucService.findAllChiNhanh()) {
            String nhom = chiNhanh.getMaChiNhanh() + " - " + chiNhanh.getTenChiNhanh();
            cmbChiNhanh.addItem(nhom);
        }
        ViewTheme.vienHop(cmbChiNhanh);

        JPanel pnltrai = cotForm("Thông tin khách hàng",
                new String[]{"Mã KH", "Họ và tên", "Số điện thoại", "Địa chỉ email", "CCCD", "Giới tính", "Ngày sinh", "Địa chỉ", "Ghi chú", "Chi nhánh"},
                new JComponent[]{txtma, txtten, txtsdt, txtemail, txtcccd, cmbGioi, txtngaySinh, txtdiaChi, txtghi, cmbChiNhanh},
                new boolean[]{false, true, false, false, false, false, false, false, false, false});

        JTextField txtlyDo = oForm(sua ? String.valueOf(model.getValueAt(hang, 11)) : "");
        JTextField txttienSu = oForm(sua ? String.valueOf(model.getValueAt(hang, 12)) : "");
        JTextField txtdiUng = oForm(sua ? String.valueOf(model.getValueAt(hang, 13)) : "");
        JComboBox<String> cmbNhom = new JComboBox<>();
        JComboBox<String> cmbBacSi = new JComboBox<>();
        JComboBox<String> cmbTuVan = new JComboBox<>();
        cmbBacSi.addItem("");
        cmbTuVan.addItem("");
        for (NhomKhachHang nkh : danhMucService.findAllNhomKhachHang()) {
            String nhom = nkh.getMaNhom() + " - " + nkh.getTenNhom();
            cmbNhom.addItem(nhom);
        }
        for (NhanVien nv : danhMucService.findAllNhanVien()) {
            String nhan = nv.getMaNhanVien() + " - " + nv.getHoTen();
            cmbBacSi.addItem(nhan);
            cmbTuVan.addItem(nhan);
        }
        ViewTheme.vienHop(cmbBacSi);
        ViewTheme.vienHop(cmbTuVan);
        if (sua) {
            chonMa(cmbBacSi, String.valueOf(model.getValueAt(hang, 14)));
            chonMa(cmbTuVan, String.valueOf(model.getValueAt(hang, 15)));
        }

        JPanel pnlphai = new JPanel(new BorderLayout(0, 12));
        pnlphai.setOpaque(false);
        pnlphai.add(cotForm("Bệnh lý",
                new String[]{"Lý do đến khám", "Tiền sử bệnh", "Dị ứng", "Nhóm khách hàng"},
                new JComponent[]{txtlyDo, txttienSu, txtdiUng, cmbNhom},
                new boolean[]{false, false, false, false, false}), BorderLayout.NORTH);
        pnlphai.add(cotForm("Người phụ trách",
                new String[]{"Bác sĩ", "Tư vấn"},
                new JComponent[]{cmbBacSi, cmbTuVan},
                new boolean[]{false, false}), BorderLayout.CENTER);

        pnlNoi.add(pnltrai);
        pnlNoi.add(pnlphai);
        d.add(new JScrollPane(pnlNoi), BorderLayout.CENTER);

        JButton btnBoQua = new JButton("Bỏ qua");
        JButton btnluu = new JButton(sua ? "Lưu" : "Thêm");
        ViewTheme.nutXam(btnBoQua);
        ViewTheme.nutChinh(btnluu);
        btnBoQua.addActionListener(e -> d.dispose());
        btnluu.addActionListener(e -> {
            if (txtten.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(d, "Vui lòng nhập họ và tên.");
                return;
            }
            String loi = KiemTraDuLieu.loiSdt(txtsdt.getText());
            if (loi == null) {
                loi = KiemTraDuLieu.loiEmail(txtemail.getText());
            }
            if (loi == null) {
                loi = KiemTraDuLieu.loiCccd(txtcccd.getText());
            }
            if (loi == null) {
                loi = KiemTraDuLieu.loiNgaySinh(txtngaySinh.getText());
            }
            if (loi != null) {
                JOptionPane.showMessageDialog(d, loi);
                return;
            }
            String emailMoi = txtemail.getText().trim();
            if (!emailMoi.isEmpty()) {
                for (KhachHang khac : khachHangService.findAllKhachHang()) {
                    boolean cungKhach = sua && khac.getMaKH().equals(String.valueOf(model.getValueAt(hang, 0)));
                    if (!cungKhach && emailMoi.equalsIgnoreCase(khac.getEmail() == null ? "" : khac.getEmail().trim())) {
                        JOptionPane.showMessageDialog(d, "Email đã được dùng cho khách hàng " + khac.getMaKH()
                                + " - " + khac.getHoTen() + ".");
                        return;
                    }
                }
            }
            String maKH = sua ? String.valueOf(model.getValueAt(hang, 0)) : String.format("%04d", demMa);
            KhachHang kh = sua ? khachHangService.findById(maKH) : new KhachHang();
            if (kh == null) {
                kh = new KhachHang();
            }
            kh.setMaKH(maKH);
            kh.setHoTen(txtten.getText().trim());
            kh.setGioiTinh(String.valueOf(cmbGioi.getSelectedItem()));
            kh.setNgaySinh(NgayUtil.parseDate(txtngaySinh.getText()));
            kh.setSoDienThoai(txtsdt.getText().trim());
            kh.setEmail(txtemail.getText().trim());
            kh.setDiaChi(txtdiaChi.getText().trim());
            kh.setCccd(txtcccd.getText().trim());
            kh.setGhiChu(txtghi.getText().trim());
            kh.setNhomKhachHang(entity.Refs.nhomKhach(String.valueOf(cmbNhom.getSelectedItem()).substring(0, 4)));
            String cn = String.valueOf(cmbChiNhanh.getSelectedItem());
            kh.setChiNhanh(entity.Refs.chiNhanh(cn.startsWith("CN") ? cn.split(" ")[0] : "CN1"));
            kh.setLyDoKham(txtlyDo.getText().trim());
            kh.setTienSuBenh(txttienSu.getText().trim());
            kh.setDiUng(txtdiUng.getText().trim());
            kh.setBacSi(entity.Refs.nhanVien(maTuCombo(cmbBacSi)));
            kh.setTuVan(entity.Refs.nhanVien(maTuCombo(cmbTuVan)));
            if (!sua) {
                kh.setSoLanKham(0);
                kh.setNgayTao(LocalDateTime.now());
            }
            try {
                if (sua) {
                    khachHangService.update(kh);
                } else {
                    if (khachHangService.add(kh) == null) {
                        JOptionPane.showMessageDialog(d, "Không thêm được khách hàng vào database.");
                        return;
                    }
                    demMa++;
                }
                d.dispose();
                taiLai();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(d, "Lỗi lưu khách hàng.\n" + ex.getMessage());
            }
        });
        JPanel pnlChan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        pnlChan.setBackground(ViewTheme.TRANG);
        pnlChan.add(btnBoQua);
        pnlChan.add(btnluu);
        d.add(pnlChan, BorderLayout.SOUTH);
        d.setSize(980, 640);
        d.setLocationRelativeTo(w);
        d.setVisible(true);
    }

    private JPanel cotForm(String tieu, String[] nhan, JComponent[] o, boolean[] batBuoc) {
        JPanel p = new JPanel(new GridLayout(0, 2, 8, 8));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createTitledBorder(tieu));
        for (int i = 0; i < nhan.length; i++) {
            JLabel lb = new JLabel(batBuoc[i] ? "<html>" + nhan[i] + " <font color='#e74c3c'>*</font></html>" : nhan[i]);
            lb.setFont(ViewTheme.FONT);
            p.add(lb);
            p.add(o[i]);
        }
        return p;
    }

    private JTextField oForm(String giaTri) {
        JTextField t = new JTextField(giaTri);
        ViewTheme.vienNhap(t);
        return t;
    }

    private JComboBox<String> hop(String dau, String... muc) {
        JComboBox<String> c = new JComboBox<String>();
        c.addItem(dau);
        for (String m : muc) {
            if (!m.equals(dau)) {
                c.addItem(m);
            }
        }
        ViewTheme.vienHop(c);
        return c;
    }

    private JTextField o(String goi) {
        JTextField t = new ONhap(goi, 12);
        t.setPreferredSize(new Dimension(160, 32));
        return t;
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    private static String maTuCombo(JComboBox<String> cbo) {
        Object sel = cbo.getSelectedItem();
        if (sel == null) {
            return null;
        }
        String s = String.valueOf(sel).trim();
        if (s.isEmpty()) {
            return null;
        }
        int i = s.indexOf(" - ");
        return i > 0 ? s.substring(0, i).trim() : s;
    }

    private static void chonMa(JComboBox<String> cbo, String ma) {
        if (ma == null || ma.isBlank()) {
            cbo.setSelectedIndex(0);
            return;
        }
        for (int i = 0; i < cbo.getItemCount(); i++) {
            if (cbo.getItemAt(i).startsWith(ma)) {
                cbo.setSelectedIndex(i);
                return;
            }
        }
    }
}
