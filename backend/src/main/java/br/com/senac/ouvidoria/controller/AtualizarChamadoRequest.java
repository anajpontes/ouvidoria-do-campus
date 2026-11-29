package br.com.senac.ouvidoria.controller;

import br.com.senac.ouvidoria.model.StatusChamado;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AtualizarChamadoRequest(
        @NotNull StatusChamado status,
        @NotBlank @Size(max = 80) String type,
        @NotBlank @Size(max = 40) String priority,
        @NotNull @AssertTrue Boolean humanReviewConfirmed,
        @Size(max = 1000) String teamResponse) {
}
