package br.com.senac.ouvidoria.controller;

import br.com.senac.ouvidoria.model.StatusChamado;
import java.time.Instant;
import java.util.UUID;

public record AdminChamadoResponse(
        UUID id,
        String protocol,
        String title,
        String description,
        String location,
        StatusChamado status,
        String suggestedType,
        String suggestedPriority,
        String reviewedType,
        String reviewedPriority,
        String type,
        String priority,
        String teamResponse,
        Instant createdAt,
        Instant updatedAt) {
}
