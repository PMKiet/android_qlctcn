package com.example.qlctcn;

public class DanhMuc {
    private String id;
    private String tenDanhMuc;
    private String maNguoiDung;

    public DanhMuc() {}

    public DanhMuc(String id, String tenDanhMuc, String maNguoiDung) {
        this.id = id;
        this.tenDanhMuc = tenDanhMuc;
        this.maNguoiDung = maNguoiDung;
    }

    public String getId() { return id; }
    public String getTenDanhMuc() { return tenDanhMuc; }
    public String getMaNguoiDung() { return maNguoiDung; }
}
