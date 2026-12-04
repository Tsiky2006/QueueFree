package com.example.backend.repository;

public class TicketActifExistantException extends RuntimeException {
    public TicketActifExistantException() {
        super("Le client possede deja un ticket actif");
    }
}
