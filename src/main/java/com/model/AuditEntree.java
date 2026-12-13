package com.model;

import java.time.LocalDateTime;

public record AuditEntree(long id, LocalDateTime dateAction, String acteur, String typeAction,
        String entite, String reference, String details, String adresseIp) {
}
