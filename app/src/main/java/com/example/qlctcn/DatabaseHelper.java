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

    public interface ActionCallback {
        void onSuccess();
        void onError(String error);
    }

    public interface GetListCallback {
        void onLoaded(List<DocumentSnapshot> documents);
        void onError(String error);
    }

    // 1. THÊM ITEM
    public void themItem(String tenBang, Map<String, Object> data, ActionCallback cb) {
        db.collection(tenBang)
                .add(data)
                .addOnSuccessListener(doc -> cb.onSuccess())
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    // 2. SỬA ITEM
    public void suaItem(String tenBang, String docId, Map<String, Object> data, ActionCallback cb) {
        db.collection(tenBang)
                .document(docId)
                .update(data)
                .addOnSuccessListener(unused -> cb.onSuccess())
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    // 3. XÓA ITEM
    public void xoaItem(String tenBang, String docId, ActionCallback cb) {
        db.collection(tenBang)
                .document(docId)
                .delete()
                .addOnSuccessListener(unused -> cb.onSuccess())
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    // 4. LẤY TOÀN BỘ ITEM
    public void layTatCa(String tenBang, GetListCallback cb) {
        db.collection(tenBang)
                .get()
                .addOnSuccessListener(query -> cb.onLoaded(query.getDocuments()))
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    // 5. LẤY ITEM THEO 1 ĐIỀU KIỆN
    public void layTheoDieuKien(String tenBang, String tenTruong, Object giaTri, GetListCallback cb) {
        db.collection(tenBang)
                .whereEqualTo(tenTruong, giaTri)
                .get()
                .addOnSuccessListener(query -> cb.onLoaded(query.getDocuments()))
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }
}
