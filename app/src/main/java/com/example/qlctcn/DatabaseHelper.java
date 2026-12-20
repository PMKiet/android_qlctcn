package com.example.qlctcn;

import com.google.firebase.firestore.DocumentSnapshot;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;
import java.util.Map;

public class DatabaseHelper {

    private final FirebaseFirestore db;

    public DatabaseHelper() {
        db = FirebaseFirestore.getInstance();
    }

    // Callback chung cho Thêm / Sửa / Xóa
    public interface ActionCallback {
        void onSuccess();
        void onError(String error);
    }

    // Callback chung cho Lấy dữ liệu
    public interface GetListCallback {
        void onLoaded(List<DocumentSnapshot> documents);
        void onError(String error);
    }

    // 1. THÊM ITEM (Dùng chung cho mọi collection)
    public void themItem(String tenBang, Map<String, Object> data, ActionCallback cb) {
        db.collection(tenBang)
                .add(data)
                .addOnSuccessListener(doc -> cb.onSuccess())
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    // 2. SỬA ITEM (Truyền tên bảng + ID document + dữ liệu mới)
    public void suaItem(String tenBang, String docId, Map<String, Object> data, ActionCallback cb) {
        db.collection(tenBang)
                .document(docId)
                .update(data)
                .addOnSuccessListener(unused -> cb.onSuccess())
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    // 3. XÓA ITEM (Truyền tên bảng + ID document)
    public void xoaItem(String tenBang, String docId, ActionCallback cb) {
        db.collection(tenBang)
                .document(docId)
                .delete()
                .addOnSuccessListener(unused -> cb.onSuccess())
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    // 4. LẤY TOÀN BỘ ITEM CỦA 1 BẢNG
    public void layTatCa(String tenBang, GetListCallback cb) {
        db.collection(tenBang)
                .get()
                .addOnSuccessListener(query -> cb.onLoaded(query.getDocuments()))
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    // 5. LẤY TOÀN BỘ ITEM THEO 1 ĐIỀU KIỆN (Ví dụ: lấy theo ten_dang_nhap hoặc ma_nguoi_dung)
    public void layTheoDieuKien(String tenBang, String tenTruong, Object giaTri, GetListCallback cb) {
        db.collection(tenBang)
                .whereEqualTo(tenTruong, giaTri)
                .get()
                .addOnSuccessListener(query -> cb.onLoaded(query.getDocuments()))
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }
}