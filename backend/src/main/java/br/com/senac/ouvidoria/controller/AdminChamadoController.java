package br.com.senac.ouvidoria.controller;

import br.com.senac.ouvidoria.model.StatusChamado;
import br.com.senac.ouvidoria.service.GerenciarChamadosService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/chamados")
public class AdminChamadoController {

    private final GerenciarChamadosService gerenciarChamadosService;

    public AdminChamadoController(GerenciarChamadosService gerenciarChamadosService) {
        this.gerenciarChamadosService = gerenciarChamadosService;
    }

    @GetMapping
    public List<AdminChamadoResponse> listar(
            @RequestParam(required = false) StatusChamado status,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String priority) {
        return gerenciarChamadosService.listar(status, type, priority);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<AdminChamadoResponse> atualizar(
            @PathVariable UUID id,
            @Valid @RequestBody AtualizarChamadoRequest request) {
        return ResponseEntity.ok(gerenciarChamadosService.atualizar(id, request));
    }
}
