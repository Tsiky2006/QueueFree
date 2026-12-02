package com.example.backend.service;

import java.util.List;

public final class Statuts {
    private Statuts() {}

    public static final String ROLE_CLIENT = "CLIENT";
    public static final String ROLE_MANAGER = "MANAGER";
    public static final String ROLE_RESPONSABLE = "RESPONSABLE";

    public static final String TICKET_EN_ATTENTE = "EN_ATTENTE";
    public static final String TICKET_APPELE = "APPELE";
    public static final String TICKET_EN_COURS = "EN_COURS";
    public static final String TICKET_TERMINE = "TERMINE";
    public static final String TICKET_EXPIRE = "EXPIRE";
    public static final String TICKET_ANNULE = "ANNULE";

    public static final List<String> TICKETS_ACTIFS =
            List.of(TICKET_EN_ATTENTE, TICKET_APPELE, TICKET_EN_COURS);
    public static final List<String> TICKETS_TRAITEMENT =
            List.of(TICKET_APPELE, TICKET_EN_COURS);

    public static final String FILE_OUVERTE = "OUVERTE";
    public static final String FILE_CLOTURE_EN_COURS = "CLOTURE_EN_COURS";
    public static final String FILE_FERMEE = "FERMEE";

    public static final String ORIGINE_MOBILE = "MOBILE";
    public static final String ORIGINE_SUR_PLACE = "SUR_PLACE";

    public static final String NOTIF_CREATION = "CREATION";
    public static final String NOTIF_REPORT = "REPORT";
    public static final String NOTIF_ANNULATION = "ANNULATION";
    public static final String NOTIF_APPEL = "APPEL";
    public static final String NOTIF_EXPIRATION = "EXPIRATION";
    public static final String NOTIF_FIN_SERVICE = "FIN_SERVICE";
    public static final String NOTIF_PROXIMITE = "PROXIMITE";
}
