package com.example.backend.repository;

import com.google.cloud.firestore.CollectionReference;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.Query;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.cloud.firestore.Transaction;
import com.google.api.core.ApiFuture;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.function.Supplier;

@Component
public class FirestoreAccess {
    private static final String COUNTERS = "counters";

    private final Firestore firestore;
    private final ThreadLocal<TransactionContext> currentTransaction = new ThreadLocal<>();

    public FirestoreAccess(Firestore firestore) {
        this.firestore = firestore;
    }

    public <T> T inTransaction(Supplier<T> operation) {
        if (currentTransaction.get() != null) {
            return operation.get();
        }

        try {
            TransactionResult<T> committed = firestore.runTransaction(transaction -> {
                TransactionContext context = new TransactionContext(transaction);
                currentTransaction.set(context);
                try {
                    T result = operation.get();
                    context.writes().values().forEach(write -> {
                        if (write.deleted()) {
                            transaction.delete(write.reference());
                        } else {
                            transaction.set(write.reference(), write.values());
                        }
                    });
                    return new TransactionResult<>(result, List.copyOf(context.afterCommit()));
                } finally {
                    currentTransaction.remove();
                }
            }).get();
            committed.afterCommit().forEach(Runnable::run);
            return committed.value();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Transaction Firestore interrompue", exception);
        } catch (ExecutionException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            if (cause instanceof Error error) {
                throw error;
            }
            throw new IllegalStateException("Echec de la transaction Firestore", cause);
        }
    }

    public void afterCommit(Runnable action) {
        TransactionContext context = currentTransaction.get();
        if (context == null) {
            action.run();
        } else {
            context.afterCommit().add(action);
        }
    }

    public boolean isInTransaction() {
        return currentTransaction.get() != null;
    }

    public Map<String, Object> get(String collection, String documentId) {
        try {
            DocumentReference reference = firestore.collection(collection).document(documentId);
            TransactionContext context = currentTransaction.get();
            if (context != null) {
                PendingWrite pending = context.writes().get(reference.getPath());
                if (pending != null) {
                    return pending.deleted() ? null : new HashMap<>(pending.values());
                }
            }
            DocumentSnapshot snapshot = context == null ? reference.get().get()
                    : context.transaction().get(reference).get();
            if (!snapshot.exists()) {
                return null;
            }
            Map<String, Object> data = new HashMap<>(snapshot.getData());
            data.putIfAbsent("_document_id", snapshot.getId());
            return data;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Lecture Firestore interrompue", exception);
        } catch (ExecutionException exception) {
            throw new IllegalStateException("Echec de lecture Firestore", exception.getCause());
        }
    }

    public List<Map<String, Object>> findAll(String collection) {
        try {
            CollectionReference reference = firestore.collection(collection);
            TransactionContext context = currentTransaction.get();
            QuerySnapshot snapshot = context == null
                    ? reference.get().get()
                    : context.transaction().get(reference).get();
            Map<String, Map<String, Object>> documents = new LinkedHashMap<>();
            for (QueryDocumentSnapshot document : snapshot.getDocuments()) {
                Map<String, Object> data = new HashMap<>(document.getData());
                data.putIfAbsent("_document_id", document.getId());
                documents.put(document.getId(), data);
            }
            if (context != null) {
                String prefix = reference.getPath() + "/";
                context.writes().values().stream()
                        .filter(write -> write.reference().getPath().startsWith(prefix))
                        .forEach(write -> {
                            String documentId = write.reference().getId();
                            if (write.deleted()) {
                                documents.remove(documentId);
                            } else {
                                Map<String, Object> data = new HashMap<>(write.values());
                                data.put("_document_id", documentId);
                                documents.put(documentId, data);
                            }
                        });
            }
            return new ArrayList<>(documents.values());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Lecture Firestore interrompue", exception);
        } catch (ExecutionException exception) {
            throw new IllegalStateException("Echec de lecture Firestore", exception.getCause());
        }
    }

    public void set(String collection, String documentId, Map<String, Object> values) {
        DocumentReference reference = firestore.collection(collection).document(documentId);
        TransactionContext context = currentTransaction.get();
        if (context == null) {
            await(reference.set(values), "Ecriture Firestore");
        } else {
            context.writes().put(reference.getPath(), new PendingWrite(reference, values, false));
        }
    }

    public void delete(String collection, String documentId) {
        DocumentReference reference = firestore.collection(collection).document(documentId);
        TransactionContext context = currentTransaction.get();
        if (context == null) {
            await(reference.delete(), "Suppression Firestore");
        } else {
            context.writes().put(reference.getPath(), new PendingWrite(reference, Map.of(), true));
        }
    }

    public int nextId(String collection) {
        DocumentReference counter = firestore.collection(COUNTERS).document(collection);
        try {
            return firestore.runTransaction(transaction -> {
                DocumentSnapshot snapshot = transaction.get(counter).get();
                long lastId;
                if (snapshot.exists() && snapshot.getLong("last_id") != null) {
                    lastId = snapshot.getLong("last_id");
                } else {
                    QuerySnapshot documents = transaction.get(firestore.collection(collection)).get();
                    lastId = documents.getDocuments().stream()
                            .map(document -> document.getData())
                            .map(data -> data.get("id_" + singular(collection)))
                            .filter(Number.class::isInstance)
                            .map(Number.class::cast)
                            .mapToLong(Number::longValue)
                            .max()
                            .orElse(0);
                }
                long nextId = lastId + 1;
                transaction.set(counter, Map.of("last_id", nextId));
                return Math.toIntExact(nextId);
            }).get();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Allocation d'identifiant interrompue", exception);
        } catch (ExecutionException exception) {
            throw new IllegalStateException("Echec de l'allocation d'identifiant", exception.getCause());
        }
    }

    private static String singular(String collection) {
        return switch (collection) {
            case "categories" -> "categorie";
            case "lieux" -> "lieu";
            case "etablissements" -> "etablissement";
            case "utilisateurs" -> "utilisateur";
            case "services" -> "service";
            case "affectations" -> "affectation";
            case "files_attente" -> "file";
            case "tickets" -> "ticket";
            case "historiques" -> "historique";
            case "notifications" -> "notification";
            case "appareils" -> "appareil";
            case "roles" -> "role";
            default -> throw new IllegalArgumentException("Collection inconnue: " + collection);
        };
    }

    private static void await(ApiFuture<?> future, String action) {
        try {
            future.get();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(action + " interrompue", exception);
        } catch (ExecutionException exception) {
            throw new IllegalStateException(action + " echouee", exception.getCause());
        }
    }

    private static final class TransactionContext {
        private final Transaction transaction;
        private final List<Runnable> afterCommit = new ArrayList<>();
        private final Map<String, PendingWrite> writes = new LinkedHashMap<>();

        private TransactionContext(Transaction transaction) {
            this.transaction = transaction;
        }

        private Transaction transaction() { return transaction; }
        private List<Runnable> afterCommit() { return afterCommit; }
        private Map<String, PendingWrite> writes() { return writes; }
    }

    private record TransactionResult<T>(T value, List<Runnable> afterCommit) {}
    private record PendingWrite(DocumentReference reference, Map<String, Object> values, boolean deleted) {}
}
