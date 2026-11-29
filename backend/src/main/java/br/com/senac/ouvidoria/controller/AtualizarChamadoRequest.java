package br.com.senac.ouvidoria.controller;

import br.com.senac.ouvidoria.model.StatusChamado;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AtualizarChamadoRequest(
        @NotNull StatusChamado status,
        @Size(max = 80) String type,
        @Size(max = 40) String priority,
        @Size(max = 1000) String teamResponse) {
}
