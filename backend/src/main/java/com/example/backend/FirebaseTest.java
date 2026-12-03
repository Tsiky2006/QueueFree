package com.example.backend;

import com.example.backend.config.FirebaseConfig;
import com.google.firebase.FirebaseApp;
import com.google.cloud.firestore.Firestore;

import java.util.HashMap;
import java.util.Map;

public class FirebaseTest {

    public static void main(String[] args) throws Exception {

        FirebaseConfig config = new FirebaseConfig();

        FirebaseApp app = config.firebaseApp();

        Firestore db = config.firestore(app);

        Map<String, Object> data = new HashMap<>();

        data.put("application", "QueueFree");
        data.put("message", "Connexion Firebase reussie");
        data.put("statut", "OK");

        try {
            db.collection("test_connexion")
                .document("test001")
                .set(data)
                .get();

            System.out.println("Ecriture Firebase reussie !");

            System.out.println(
                db.collection("test_connexion")
                    .document("test001")
                    .get()
                    .get()
                    .getData()
            );

        } finally {
            db.close();
            app.delete();
        }
    }
}