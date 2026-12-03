
package com.example.backend;

import com.example.backend.config.FirebaseConfig;
import com.google.firebase.FirebaseApp;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.WriteBatch;
import com.google.cloud.firestore.FieldValue;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.HashMap;
import java.util.Map;
import java.time.LocalDate;
import java.time.ZoneId;

public class FirebaseSeeder {

    private static Firestore db;
    private static WriteBatch batch;

    public static void main(String[] args) throws Exception {

        String password = System.getenv("QUEUEFREE_DEMO_PASSWORD");

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                "Definir QUEUEFREE_DEMO_PASSWORD (8 caracteres minimum)"
            );
        }

        FirebaseConfig config = new FirebaseConfig();
        FirebaseApp app = config.firebaseApp();

        try {
            db = config.firestore(app);
            batch = db.batch();

            seedRoles();
            seedCategories();
            seedLieux();
            seedEtablissements();
            seedUtilisateurs(password);
            seedServices();
            seedAffectations();
            seedFilesAttente();

            int total = batch.commit().get().size();

            System.out.println("==============================");
            System.out.println("INITIALISATION FIREBASE REUSSIE");
            System.out.println(total + " documents crees");
            System.out.println("==============================");

        } finally {
            app.delete();
        }
    }

    private static Map<String, Object> data(Object... values) {

        Map<String, Object> map = new HashMap<>();

        for (int i = 0; i < values.length; i += 2) {
            map.put((String) values[i], values[i + 1]);
        }

        return map;
    }

    private static void save(
            String collection,
            int id,
            Map<String, Object> values) {

        batch.create(
            db.collection(collection)
              .document(String.valueOf(id)),
            values
        );
    }

    // ==========================================
    // 1. ROLES
    // ==========================================

    private static void seedRoles() {

        String[] roles = {
            "CLIENT",
            "MANAGER",
            "RESPONSABLE"
        };

        for (int i = 0; i < roles.length; i++) {

            int id = i + 1;

            save("roles", id, data(
                "id_role", id,
                "nom", roles[i]
            ));
        }
    }

    // ==========================================
    // 2. CATEGORIES
    // ==========================================

    private static void seedCategories() {

        String[][] categories = {
            {"Banque", "Services bancaires", "bank"},
            {"Hopital", "Services hospitaliers", "hospital"},
            {"Administration", "Services administratifs", "building"},
            {"Dentiste", "Services dentaires", "tooth"}
        };

        for (int i = 0; i < categories.length; i++) {

            int id = i + 1;

            save("categories", id, data(
                "id_categorie", id,
                "nom", categories[i][0],
                "description", categories[i][1],
                "icone", categories[i][2]
            ));
        }
    }

    // ==========================================
    // 3. LIEUX
    // ==========================================

    private static void seedLieux() {

        String[][] lieux = {
            {"Antananarivo", "Analakely"},
            {"Antananarivo", "Anosy"},
            {"Antananarivo", "Ivato"},
            {"Antananarivo", "Ankorondrano"},
            {"Antananarivo", "Behoririka"},
            {"Antsirabe", "Centre-ville"},
            {"Toamasina", "Centre-ville"},
            {"Mahajanga", "Centre-ville"}
        };

        for (int i = 0; i < lieux.length; i++) {

            int id = i + 1;

            save("lieux", id, data(
                "id_lieu", id,
                "ville", lieux[i][0],
                "quartier", lieux[i][1]
            ));
        }
    }

    // ==========================================
    // 4. ETABLISSEMENTS
    // ==========================================

    private static void seedEtablissements() {

        addEtablissement(
            1, "BNI Analakely",
            "Agence bancaire de demonstration",
            "Analakely", 1, 1, "08:00", "16:00"
        );

        addEtablissement(
            2, "BOA Analakely",
            "Agence bancaire de demonstration",
            "Analakely", 1, 1, "08:00", "16:00"
        );

        addEtablissement(
            3, "Hopital Horizon",
            "Hopital de demonstration",
            "Anosy", 2, 2, "07:00", "17:00"
        );

        addEtablissement(
            4, "Cabinet Sourire",
            "Cabinet dentaire de demonstration",
            "Ivato", 4, 3, "08:00", "17:00"
        );

        addEtablissement(
            5, "Centre administratif",
            "Services administratifs",
            "Analakely", 3, 1, "08:00", "16:00"
        );
    }

    private static void addEtablissement(
            int id, String nom, String description,
            String adresse, int categorie, int lieu,
            String ouverture, String fermeture) {

        save("etablissements", id, data(
            "id_etablissement", id,
            "nom", nom,
            "description", description,
            "adresse", adresse,
            "telephone", null,
            "logo", null,
            "id_categorie", categorie,
            "id_lieu", lieu,
            "heure_ouverture", ouverture,
            "heure_fermeture", fermeture,
            "statut", true
        ));
    }

    // ==========================================
    // 5. UTILISATEURS
    // ==========================================

    private static void seedUtilisateurs(String password) {

        String hash = new BCryptPasswordEncoder()
            .encode(password);

        addUtilisateur(1, "RAKOTO", "Jean",
            "client1@example.com", 1, null, hash);

        addUtilisateur(2, "RASOA", "Marie",
            "client2@example.com", 1, null, hash);

        addUtilisateur(3, "RABE", "Paul",
            "client3@example.com", 1, null, hash);

        addUtilisateur(4, "RANAIVO", "Sarah",
            "client4@example.com", 1, null, hash);

        addUtilisateur(5, "RAKOTO", "Lucas",
            "client5@example.com", 1, null, hash);

        addUtilisateur(6, "Manager", "BNI",
            "manager.bni@example.com", 2, 1, hash);

        addUtilisateur(7, "Manager", "Hopital",
            "manager.hopital@example.com", 2, 3, hash);

        addUtilisateur(8, "Manager", "Dentiste",
            "manager.dentiste@example.com", 2, 4, hash);

        addUtilisateur(9, "Responsable", "BNI",
            "responsable.bni@example.com", 3, 1, hash);

        addUtilisateur(10, "Responsable", "Consultation",
            "responsable.consultation@example.com", 3, 3, hash);

        addUtilisateur(11, "Responsable", "Dentaire",
            "responsable.dentaire@example.com", 3, 3, hash);

        addUtilisateur(12, "Responsable", "Laboratoire",
            "responsable.laboratoire@example.com", 3, 3, hash);

        addUtilisateur(13, "Responsable", "Cabinet",
            "responsable.cabinet@example.com", 3, 4, hash);
    }

    private static void addUtilisateur(
            int id, String nom, String prenom,
            String email, int role, Integer etablissement,
            String hash) {

        save("utilisateurs", id, data(
            "id_utilisateur", id,
            "nom", nom,
            "prenom", prenom,
            "email", email,
            "mot_de_passe", hash,
            "telephone", null,
            "adresse", null,
            "photo", null,
            "id_role", role,
            "id_etablissement", etablissement,
            "statut", true,
            "date_creation", FieldValue.serverTimestamp()
        ));
    }

    // ==========================================
    // 6. SERVICES
    // ==========================================

    private static void seedServices() {

        addService(1, "Depot de dossier",
            1, 10, "08:00", "16:00", "A");

        addService(2, "Depot argent",
            1, 5, "08:00", "16:00", "B");

        addService(3, "Retrait argent",
            1, 5, "08:00", "16:00", "C");

        addService(4, "Ouverture de compte",
            1, 20, "08:00", "16:00", "D");

        addService(5, "Depot de dossier",
            2, 10, "08:00", "16:00", "A");

        addService(6, "Retrait argent",
            2, 5, "08:00", "16:00", "B");

        addService(7, "Consultation generale",
            3, 15, "07:00", "17:00", "H");

        addService(8, "Consultation dentaire",
            3, 30, "08:00", "17:00", "D");

        addService(9, "Prise de sang",
            3, 10, "07:00", "12:00", "P");

        addService(10, "Recuperation des resultats",
            3, 5, "08:00", "16:00", "R");

        addService(11, "Consultation dentaire",
            4, 15, "08:00", "17:00", "S");

        addService(12, "Depot de dossier",
            5, 10, "08:00", "16:00", "A");

        addService(13, "Recuperation de document",
            5, 5, "08:00", "16:00", "B");
    }

    private static void addService(
            int id, String nom, int etablissement,
            int duree, String ouverture,
            String fermeture, String prefixe) {

        save("services", id, data(
            "id_service", id,
            "nom", nom,
            "description", null,
            "id_etablissement", etablissement,
            "duree_moyenne", duree,
            "heure_ouverture", ouverture,
            "heure_fermeture", fermeture,
            "prefixe_ticket", prefixe,
            "statut", true
        ));
    }

    // ==========================================
    // 7. AFFECTATIONS
    // ==========================================

    private static void seedAffectations() {

        int[][] affectations = {
            {9, 1},
            {9, 2},
            {9, 3},
            {9, 4},
            {10, 7},
            {11, 8},
            {12, 9},
            {12, 10},
            {13, 11}
        };

        for (int i = 0; i < affectations.length; i++) {

            int id = i + 1;

            save("affectations", id, data(
                "id_affectation", id,
                "id_responsable", affectations[i][0],
                "id_service", affectations[i][1],
                "date_affectation", FieldValue.serverTimestamp(),
                "statut", true
            ));
        }
    }

    // ==========================================
    // 8. FILES D'ATTENTE
    // ==========================================

    private static void seedFilesAttente() {

        String date = LocalDate.now(
            ZoneId.of("Indian/Antananarivo")
        ).toString();

        for (int i = 1; i <= 13; i++) {

            save("files_attente", i, data(
                "id_file", i,
                "id_service", i,
                "date_file", date,
                "heure_ouverture", FieldValue.serverTimestamp(),
                "heure_fermeture", null,
                "dernier_numero", 0,
                "dernier_ordre", 0,
                "statut", "OUVERTE",
                "fermeture_manuelle", false
            ));
        }
    }
}
