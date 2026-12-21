package com.example.qlctcn;

public class GiaoDich {
    private String id;
    private String tenGiaoDich;
    private long soTien;
    private String loaiGiaoDich; // "CHI" hoặc "THU"
    private String ngayGiaoDich;
    private String ghiChu;
    private String maDanhMuc;
    private String maNguoiDung;

    public GiaoDich() {}

    public GiaoDich(String id, String tenGiaoDich, long soTien, String loaiGiaoDich,
                    String ngayGiaoDich, String ghiChu, String maDanhMuc, String maNguoiDung) {
        this.id = id;
        this.tenGiaoDich = tenGiaoDich;
        this.soTien = soTien;
        this.loaiGiaoDich = loaiGiaoDich;
        this.ngayGiaoDich = ngayGiaoDich;
        this.ghiChu = ghiChu;
        this.maDanhMuc = maDanhMuc;
        this.maNguoiDung = maNguoiDung;
    }

    public String getId() { return id; }
    public String getTenGiaoDich() { return tenGiaoDich; }
    public long getSoTien() { return soTien; }
    public String getLoaiGiaoDich() { return loaiGiaoDich; }
    public String getNgayGiaoDich() { return ngayGiaoDich; }
    public String getGhiChu() { return ghiChu; }
    public String getMaDanhMuc() { return maDanhMuc; }
    public String getMaNguoiDung() { return maNguoiDung; }
}
