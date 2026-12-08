package view;

import entity.ChiTietNhapKho;
import entity.ChiTietXuatKho;
import entity.NhaCungCap;
import entity.PhieuNhapKho;
import entity.PhieuXuatKho;
import entity.Refs;
import entity.SanPham;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.HierarchyEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import service.impl.Kho_Service;

public class NhapKhoPanel extends JPanel {

    private final JPanel pnlDanhSachDong = new JPanel();
    private final JLabel lblTongTien = new JLabel("0");
    private final JTextField txtNgay = new JTextField(LocalDate.now().toString());
    private final JComboBox<String> cmbLoaiVatTu = new JComboBox<>(new String[]{
        "Thuốc", "Vật liệu tiêu hao", "Thiết bị nha khoa", "Công cụ, dụng cụ"
    });
    private final JComboBox<String> cmbNhaCungCap = new JComboBox<>();
    private final JTextField txtLyDo = new JTextField();
    private final String tieuDe;
    private final String nhanNutLuu;
    private final boolean laNhap;
    private final Kho_Service khoService = new Kho_Service();
    private final Map<String, SanPham> theoNhan = new LinkedHashMap<>();

    public NhapKhoPanel(String tieuDe, String nhanNutLuu) {
        this.tieuDe = tieuDe;
        this.nhanNutLuu = nhanNutLuu;
        this.laNhap = tieuDe.toLowerCase().contains("nhập");
        setOpaque(false);
        setBorder(new EmptyBorder(8, 8, 8, 8));

        JPanel pnlNoiDung = new JPanel(new BorderLayout(0, 12));
        pnlNoiDung.setBackground(ViewTheme.TRANG);
        pnlNoiDung.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel lblTieuDe = ViewTheme.tieuDeTrang(tieuDe);
        ViewTheme.vienNhap(txtNgay);
        ViewTheme.vienHop(cmbLoaiVatTu);
        ViewTheme.vienHop(cmbNhaCungCap);
        ViewTheme.vienNhap(txtLyDo);
        napNhaCungCap();

        JPanel pnlForm = new JPanel(new GridLayout(0, 2, 12, 10));
        pnlForm.setOpaque(false);
        pnlForm.add(lblTaoLabel(laNhap ? "Ngày nhập kho" : "Ngày xuất kho"));
        pnlForm.add(txtNgay);
        pnlForm.add(lblTaoLabel("Loại vật tư"));
        pnlForm.add(cmbLoaiVatTu);
        pnlForm.add(lblTaoLabel("Nhà cung cấp"));
        pnlForm.add(cmbNhaCungCap);
        pnlForm.add(lblTaoLabel("<html>Lý do <font color='#e74c3c'>*</font></html>"));
        pnlForm.add(txtLyDo);

        pnlDanhSachDong.setLayout(new BoxLayout(pnlDanhSachDong, BoxLayout.Y_AXIS));
        pnlDanhSachDong.setOpaque(false);
        pnlDanhSachDong.add(pnlTaoDongHang());

        JButton btnThemDong = new JButton("+");
        ViewTheme.nutChinh(btnThemDong);
        btnThemDong.addActionListener(e -> {
            pnlDanhSachDong.add(pnlTaoDongHang());
            pnlDanhSachDong.revalidate();
        });
        JPanel pnlThemDong = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlThemDong.setOpaque(false);
        pnlThemDong.add(btnThemDong);

        JButton btnBoQua = new JButton("Bỏ qua");
        JButton btnLuu = new JButton(nhanNutLuu);
        ViewTheme.nutXam(btnBoQua);
        ViewTheme.nutChinh(btnLuu);
        btnBoQua.addActionListener(e -> {
            txtLyDo.setText("");
            pnlDanhSachDong.removeAll();
            pnlDanhSachDong.add(pnlTaoDongHang());
            pnlDanhSachDong.revalidate();
            tinhTong();
        });
        btnLuu.addActionListener(e -> luuPhieu());
        JPanel pnlChan = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pnlChan.setOpaque(false);
        pnlChan.add(btnBoQua);
        pnlChan.add(btnLuu);

        JPanel pnlTieuCot = new JPanel(new GridLayout(1, 4, 8, 0));
        pnlTieuCot.setOpaque(false);
        pnlTieuCot.add(ViewTheme.chuPhu("Sản phẩm"));
        pnlTieuCot.add(ViewTheme.chuPhu("Số lượng"));
        pnlTieuCot.add(ViewTheme.chuPhu("Đơn giá"));
        pnlTieuCot.add(ViewTheme.chuPhu("Thành tiền"));

        JPanel pnlTongHang = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlTongHang.setOpaque(false);
        pnlTongHang.add(new JLabel("Tổng thành tiền"));
        lblTongTien.setFont(ViewTheme.FONT_SO);
        pnlTongHang.add(lblTongTien);

        JPanel pnlThan = new JPanel();
        pnlThan.setLayout(new BoxLayout(pnlThan, BoxLayout.Y_AXIS));
        pnlThan.setOpaque(false);
        pnlForm.setAlignmentX(LEFT_ALIGNMENT);
        pnlTieuCot.setAlignmentX(LEFT_ALIGNMENT);
        pnlDanhSachDong.setAlignmentX(LEFT_ALIGNMENT);
        pnlThemDong.setAlignmentX(LEFT_ALIGNMENT);
        pnlTongHang.setAlignmentX(LEFT_ALIGNMENT);
        pnlChan.setAlignmentX(LEFT_ALIGNMENT);
        pnlThan.add(pnlForm);
        pnlThan.add(Box.createVerticalStrut(12));
        pnlThan.add(pnlTieuCot);
        pnlThan.add(pnlDanhSachDong);
        pnlThan.add(pnlThemDong);
        pnlThan.add(pnlTongHang);
        pnlThan.add(Box.createVerticalStrut(12));
        pnlThan.add(pnlChan);

        pnlNoiDung.add(lblTieuDe, BorderLayout.NORTH);
        pnlNoiDung.add(pnlThan, BorderLayout.CENTER);
        setLayout(new BorderLayout());
        add(pnlNoiDung, BorderLayout.CENTER);

        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                napNhaCungCap();
                napSanPham();
            }
        });
        napSanPham();
    }

    private void napNhaCungCap() {
        String giu = cmbNhaCungCap.getSelectedItem() == null ? null : String.valueOf(cmbNhaCungCap.getSelectedItem());
        cmbNhaCungCap.removeAllItems();
        for (NhaCungCap nhaCungCap : khoService.findAllNhaCungCap()) {
            cmbNhaCungCap.addItem(nhaCungCap.getMaNhaCungCap() + " - " + nhaCungCap.getTenNhaCungCap());
        }
        if (cmbNhaCungCap.getItemCount() == 0) {
            cmbNhaCungCap.addItem("NCC01 - STRAUMANN");
        }
        if (giu != null) {
            cmbNhaCungCap.setSelectedItem(giu);
        }
    }

    private void napSanPham() {
        theoNhan.clear();
        for (SanPham sanPham : khoService.findAllSanPham()) {
            String nhan = sanPham.getMaSanPham() + " - " + sanPham.getTenSanPham();
            theoNhan.put(nhan, sanPham);
        }
        for (Component component : pnlDanhSachDong.getComponents()) {
            if (component instanceof JPanel) {
                for (Component con : ((JPanel) component).getComponents()) {
                    if (con instanceof JComboBox) {
                        @SuppressWarnings("unchecked")
                        JComboBox<String> cmb = (JComboBox<String>) con;
                        capNhatComboSanPham(cmb);
                    }
                }
            }
        }
    }

    private void capNhatComboSanPham(JComboBox<String> cmb) {
        String giu = cmb.getSelectedItem() == null ? null : String.valueOf(cmb.getSelectedItem());
        cmb.removeAllItems();
        for (String nhan : theoNhan.keySet()) {
            cmb.addItem(nhan);
        }
        if (giu != null && theoNhan.containsKey(giu)) {
            cmb.setSelectedItem(giu);
        }
    }

    private JPanel pnlTaoDongHang() {
        JPanel pnlDong = new JPanel(new GridLayout(1, 5, 8, 0));
        pnlDong.setOpaque(false);
        pnlDong.setBorder(new EmptyBorder(4, 0, 4, 0));
        pnlDong.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JComboBox<String> cmbSanPham = new JComboBox<>();
        capNhatComboSanPham(cmbSanPham);
        JTextField txtSoLuong = txtTaoTextField("1");
        JTextField txtDonGia = txtTaoTextField("0");
        JTextField txtThanhTien = txtTaoTextField("0");
        txtDonGia.setEditable(false);
        txtThanhTien.setEditable(false);
        ViewTheme.vienHop(cmbSanPham);

        Runnable tinhThanhTien = () -> {
            long soLuong = parseSo(txtSoLuong.getText());
            long donGia = parseSo(txtDonGia.getText());
            txtThanhTien.setText(ViewTheme.tien(soLuong * donGia));
            tinhTong();
        };

        cmbSanPham.addActionListener(e -> {
            SanPham chon = theoNhan.get(String.valueOf(cmbSanPham.getSelectedItem()));
            txtDonGia.setText(chon == null ? "0" : String.valueOf(chon.getDonGia()));
            tinhThanhTien.run();
        });
        txtSoLuong.getDocument().addDocumentListener(new SimpleDocListener(tinhThanhTien));

        JButton btnXoa = new JButton("Xóa");
        ViewTheme.nutDo(btnXoa);
        btnXoa.addActionListener(e -> {
            if (pnlDanhSachDong.getComponentCount() > 1) {
                pnlDanhSachDong.remove(pnlDong);
                pnlDanhSachDong.revalidate();
                pnlDanhSachDong.repaint();
                tinhTong();
            }
        });

        pnlDong.add(cmbSanPham);
        pnlDong.add(txtSoLuong);
        pnlDong.add(txtDonGia);
        pnlDong.add(txtThanhTien);
        pnlDong.add(btnXoa);
        if (cmbSanPham.getItemCount() > 0) {
            cmbSanPham.setSelectedIndex(0);
        }
        return pnlDong;
    }

    private void luuPhieu() {
        if (txtLyDo.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập lý do.");
            return;
        }
        LocalDate ngay = NgayUtil.parseDate(txtNgay.getText().trim());
        if (ngay == null) {
            JOptionPane.showMessageDialog(this, "Ngày phải theo dạng dd/MM/yyyy hoặc yyyy-MM-dd.");
            return;
        }
        String nhaCungCap = maDauCua(cmbNhaCungCap.getSelectedItem());
        List<Object[]> dongDaChon = new ArrayList<>();
        for (Component component : pnlDanhSachDong.getComponents()) {
            if (!(component instanceof JPanel)) {
                continue;
            }
            JPanel pnlDong = (JPanel) component;
            if (pnlDong.getComponentCount() < 4) {
                continue;
            }
            String nhanSp = String.valueOf(((JComboBox<?>) pnlDong.getComponent(0)).getSelectedItem());
            SanPham sanPham = theoNhan.get(nhanSp);
            int soLuong = (int) parseSo(pnlDong.getComponent(1) instanceof JTextField
                    ? ((JTextField) pnlDong.getComponent(1)).getText() : "0");
            long donGia = parseSo(pnlDong.getComponent(2) instanceof JTextField
                    ? ((JTextField) pnlDong.getComponent(2)).getText() : "0");
            if (sanPham == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm cho mọi dòng hàng.");
                return;
            }
            if (soLuong <= 0) {
                JOptionPane.showMessageDialog(this, "Số lượng phải lớn hơn 0.");
                return;
            }
            dongDaChon.add(new Object[]{sanPham, soLuong, donGia});
        }
        if (dongDaChon.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng thêm ít nhất một dòng hàng.");
            return;
        }

        try {
            String ma;
            if (laNhap) {
                PhieuNhapKho phieu = new PhieuNhapKho();
                phieu.setNgayNhap(ngay);
                phieu.setLoaiVatTu(String.valueOf(cmbLoaiVatTu.getSelectedItem()));
                phieu.setNhaCungCap(Refs.nhaCungCap(nhaCungCap));
                phieu.setLyDo(txtLyDo.getText().trim());
                phieu.setNgayTao(LocalDateTime.now());
                phieu.setNguoiTao(Refs.nhanVien(DuLieuMau.NGUOI));
                List<ChiTietNhapKho> chiTiet = new ArrayList<>();
                for (Object[] dong : dongDaChon) {
                    ChiTietNhapKho ct = new ChiTietNhapKho();
                    ct.setSanPham((SanPham) dong[0]);
                    ct.setSoLuong((int) dong[1]);
                    ct.setDonGia((long) dong[2]);
                    chiTiet.add(ct);
                }
                ma = String.valueOf(khoService.nhapKho(phieu, chiTiet) == null ? "" : phieu.getMaPhieuNhap());
            } else {
                PhieuXuatKho phieu = new PhieuXuatKho();
                phieu.setNgayXuat(ngay);
                phieu.setLoaiVatTu(String.valueOf(cmbLoaiVatTu.getSelectedItem()));
                phieu.setNhaCungCap(Refs.nhaCungCap(nhaCungCap));
                phieu.setLyDo(txtLyDo.getText().trim());
                phieu.setNgayTao(LocalDateTime.now());
                phieu.setNguoiTao(Refs.nhanVien(DuLieuMau.NGUOI));
                List<ChiTietXuatKho> chiTiet = new ArrayList<>();
                for (Object[] dong : dongDaChon) {
                    ChiTietXuatKho ct = new ChiTietXuatKho();
                    ct.setSanPham((SanPham) dong[0]);
                    ct.setSoLuong((int) dong[1]);
                    ct.setDonGia((long) dong[2]);
                    chiTiet.add(ct);
                }
                ma = String.valueOf(khoService.xuatKho(phieu, chiTiet) == null ? "" : phieu.getMaPhieuXuat());
            }
            JOptionPane.showMessageDialog(this,
                    "Đã ghi nhận " + tieuDe.toLowerCase() + " " + ma
                    + ". Tổng thành tiền " + lblTongTien.getText());
            txtLyDo.setText("");
            pnlDanhSachDong.removeAll();
            pnlDanhSachDong.add(pnlTaoDongHang());
            pnlDanhSachDong.revalidate();
            pnlDanhSachDong.repaint();
            tinhTong();
            napSanPham();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không lưu được phiếu.\n" + ex.getMessage());
        }
    }

    private void tinhTong() {
        long tongTien = 0;
        for (Component component : pnlDanhSachDong.getComponents()) {
            if (component instanceof JPanel) {
                JPanel pnlDong = (JPanel) component;
                if (pnlDong.getComponentCount() >= 4 && pnlDong.getComponent(3) instanceof JTextField) {
                    tongTien += parseSo(((JTextField) pnlDong.getComponent(3)).getText());
                }
            }
        }
        lblTongTien.setText(ViewTheme.tien(tongTien));
    }

    private static long parseSo(String s) {
        String so = s == null ? "" : s.replaceAll("[^0-9]", "");
        if (so.isEmpty()) {
            return 0;
        }
        try {
            return Long.parseLong(so);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static String maDauCua(Object giaTri) {
        String s = giaTri == null ? "" : String.valueOf(giaTri);
        int viTri = s.indexOf(" - ");
        return viTri > 0 ? s.substring(0, viTri).trim() : s.trim();
    }

    private JTextField txtTaoTextField(String giaTri) {
        JTextField txt = new JTextField(giaTri);
        ViewTheme.vienNhap(txt);
        return txt;
    }

    private JLabel lblTaoLabel(String noiDung) {
        JLabel lbl = new JLabel(noiDung, JLabel.RIGHT);
        lbl.setFont(ViewTheme.FONT);
        return lbl;
    }

    private static final class SimpleDocListener implements javax.swing.event.DocumentListener {
        private final Runnable chay;

        SimpleDocListener(Runnable chay) {
            this.chay = chay;
        }

        @Override
        public void insertUpdate(javax.swing.event.DocumentEvent e) {
            chay.run();
        }

        @Override
        public void removeUpdate(javax.swing.event.DocumentEvent e) {
            chay.run();
        }

        @Override
        public void changedUpdate(javax.swing.event.DocumentEvent e) {
            chay.run();
        }
    }
}
