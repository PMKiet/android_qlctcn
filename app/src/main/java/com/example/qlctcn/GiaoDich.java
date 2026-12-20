package com.example.qlctcn;

public class GiaoDich {
    public String id;
    public String userId;
    public String tenGiaoDich;
    public long soTien;
    public String loai;       // "CHI" hoặc "THU"
    public String danhMuc;    // "Ăn uống", "Đi lại", "Mua sắm", "Lương", "Khác"
    public String ngay;       // "29/11/2026"
    public String thangNam;   // "11/2026" -> Giúp lọc theo tháng cực dễ trên Firestore
    public String ghiChu;

    // Bắt buộc có constructor rỗng để sau này Cloud Firestore tự chuyển dữ liệu sang Object
    public GiaoDich() {
    }

    public GiaoDich(String id, String userId, String tenGiaoDich, long soTien,
                    String loai, String danhMuc, String ngay, String thangNam, String ghiChu) {
        this.id = id;
        this.userId = userId;
        this.tenGiaoDich = tenGiaoDich;
        this.soTien = soTien;
        this.loai = loai;
        this.danhMuc = danhMuc;
        this.ngay = ngay;
        this.thangNam = thangNam;
        this.ghiChu = ghiChu;
    }
}