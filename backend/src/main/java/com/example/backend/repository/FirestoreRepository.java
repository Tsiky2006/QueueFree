package com.example.backend.repository;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public abstract class FirestoreRepository<T> {
    protected final FirestoreAccess firestore;
    private final String collection;
    private final String idField;

    protected FirestoreRepository(FirestoreAccess firestore, String collection) {
        this.firestore = firestore;
        this.collection = collection;
        this.idField = idField(collection);
    }

    protected abstract T fromDocument(Map<String, Object> document);
    protected abstract Map<String, Object> toDocument(T entity);
    protected abstract Integer getId(T entity);
    protected abstract void setId(T entity, Integer id);

    public List<T> findAll() {
        List<T> results = new ArrayList<>();
        for (Map<String, Object> document : firestore.findAll(collection)) {
            results.add(fromDocument(withDocumentId(document)));
        }
        return results;
    }

    public Optional<T> findById(Integer id) {
        if (id == null) {
            return Optional.empty();
        }
        Map<String, Object> document = firestore.get(collection, id.toString());
        return document == null ? Optional.empty() : Optional.of(fromDocument(withDocumentId(document)));
    }

    public T save(T entity) {
        Integer id = getId(entity);
        if (id == null) {
            id = firestore.nextId(collection);
            setId(entity, id);
        }
        firestore.set(collection, id.toString(), toDocument(entity));
        return entity;
    }

    public void deleteById(Integer id) {
        if (id != null) {
            firestore.delete(collection, id.toString());
        }
    }

    protected static String string(Map<String, Object> document, String field) {
        Object value = document.get(field);
        return value == null ? null : value.toString();
    }

    protected static Integer integer(Map<String, Object> document, String field) {
        Object value = document.get(field);
        if (value instanceof Number number) {
            return number.intValue();
        }
        return value instanceof String text ? Integer.valueOf(text) : null;
    }

    protected static Boolean bool(Map<String, Object> document, String field) {
        Object value = document.get(field);
        return value instanceof Boolean result ? result : null;
    }

    protected static LocalDate localDate(Map<String, Object> document, String field) {
        String value = string(document, field);
        return value == null ? null : LocalDate.parse(value);
    }

    protected static LocalTime localTime(Map<String, Object> document, String field) {
        String value = string(document, field);
        return value == null ? null : LocalTime.parse(value);
    }

    protected static OffsetDateTime offsetDateTime(Map<String, Object> document, String field) {
        Object value = document.get(field);
        if (value instanceof com.google.cloud.Timestamp timestamp) {
            return timestamp.toDate().toInstant().atOffset(ZoneOffset.UTC);
        }
        if (value instanceof java.util.Date date) {
            return date.toInstant().atOffset(ZoneOffset.UTC);
        }
        if (value instanceof Number number) {
            return Instant.ofEpochMilli(number.longValue()).atOffset(ZoneOffset.UTC);
        }
        if (value instanceof String text) {
            try {
                return OffsetDateTime.parse(text);
            } catch (java.time.format.DateTimeParseException ignored) {
                return Instant.parse(text).atOffset(ZoneOffset.UTC);
            }
        }
        return null;
    }

    protected static void put(Map<String, Object> document, String field, Object value) {
        document.put(field, value);
    }

    private Map<String, Object> withDocumentId(Map<String, Object> document) {
        Map<String, Object> values = new java.util.HashMap<>(document);
        values.putIfAbsent(idField, values.get("_document_id"));
        return values;
    }

    private static String idField(String collection) {
        return switch (collection) {
            case "roles" -> "id_role";
            case "categories" -> "id_categorie";
            case "lieux" -> "id_lieu";
            case "etablissements" -> "id_etablissement";
            case "utilisateurs" -> "id_utilisateur";
            case "services" -> "id_service";
            case "affectations" -> "id_affectation";
            case "files_attente" -> "id_file";
            case "tickets" -> "id_ticket";
            case "historiques" -> "id_historique";
            case "notifications" -> "id_notification";
            case "appareils" -> "id_appareil";
            default -> throw new IllegalArgumentException("Collection inconnue: " + collection);
        };
    }
}
