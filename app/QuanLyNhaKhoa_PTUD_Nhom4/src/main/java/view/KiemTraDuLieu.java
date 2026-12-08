package view;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

public final class KiemTraDuLieu {

    public static final Pattern SDT = Pattern.compile("^0\\d{9}$");
    public static final Pattern EMAIL = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    public static final Pattern CCCD = Pattern.compile("^\\d{12}$");

    private KiemTraDuLieu() {
    }

    public static String loiSdt(String s) {
        String t = s == null ? "" : s.trim();
        if (t.isEmpty()) {
            return null;
        }
        return SDT.matcher(t).matches() ? null : "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng 0.";
    }

    public static String loiEmail(String s) {
        String t = s == null ? "" : s.trim();
        if (t.isEmpty()) {
            return null;
        }
        return EMAIL.matcher(t).matches() ? null : "Email không đúng định dạng.";
    }

    public static String loiCccd(String s) {
        String t = s == null ? "" : s.trim();
        if (t.isEmpty()) {
            return null;
        }
        return CCCD.matcher(t).matches() ? null : "CCCD phải gồm đúng 12 chữ số.";
    }

    public static String loiNgaySinh(String s) {
        String t = s == null ? "" : s.trim();
        if (t.isEmpty()) {
            return null;
        }
        if (!t.matches("^\\d{2}/\\d{2}/\\d{4}$")) {
            return "Ngày sinh phải theo dạng dd/mm/yyyy.";
        }
        try {
            LocalDate ngay = LocalDate.parse(t, NgayUtil.DMY);
            if (ngay.isAfter(LocalDate.now())) {
                return "Ngày sinh không được ở tương lai.";
            }
            if (ngay.getYear() < 1900) {
                return "Ngày sinh không hợp lệ.";
            }
        } catch (DateTimeParseException e) {
            return "Ngày sinh không hợp lệ (phải theo dạng dd/mm/yyyy).";
        }
        return null;
    }

    public static boolean hopLe(String loi) {
        return loi == null;
    }
}
