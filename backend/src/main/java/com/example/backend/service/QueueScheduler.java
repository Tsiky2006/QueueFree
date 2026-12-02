package com.example.backend.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class QueueScheduler {
    private static final Logger log = LoggerFactory.getLogger(QueueScheduler.class);

    private final TicketService ticketService;

    public QueueScheduler(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @Scheduled(fixedDelayString = "${app.queue.expiration-scan-ms:30000}",
            initialDelayString = "${app.queue.expiration-scan-ms:30000}")
    public void expirerAbsents() {
        try {
            int count = ticketService.expirerTicketsAbsents();
            if (count > 0) {
                log.info("{} ticket(s) absent(s) expire(s)", count);
            }
        } catch (Exception ex) {
            log.error("Echec de l'expiration automatique des tickets", ex);
        }
    }

    @Scheduled(fixedDelayString = "${app.queue.notification-scan-ms:60000}",
            initialDelayString = "${app.queue.notification-scan-ms:60000}")
    public void notifierProximite() {
        try {
            ticketService.notifierToursProchesPlanifie();
        } catch (Exception ex) {
            log.error("Echec de l'envoi des notifications de proximite", ex);
        }
    }
}
