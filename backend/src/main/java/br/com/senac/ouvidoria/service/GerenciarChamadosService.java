package br.com.senac.ouvidoria.service;

import br.com.senac.ouvidoria.controller.AdminChamadoResponse;
import br.com.senac.ouvidoria.controller.AtualizarChamadoRequest;
import br.com.senac.ouvidoria.model.Chamado;
import br.com.senac.ouvidoria.model.StatusChamado;
import br.com.senac.ouvidoria.repository.ChamadoRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GerenciarChamadosService {

    private final ChamadoRepository chamadoRepository;

    public GerenciarChamadosService(ChamadoRepository chamadoRepository) {
        this.chamadoRepository = chamadoRepository;
    }

    @Transactional(readOnly = true)
    public List<AdminChamadoResponse> listar(StatusChamado status, String type, String priority) {
        return chamadoRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
                .filter(chamado -> status == null || chamado.getStatus() == status)
                .filter(chamado -> matches(effectiveType(chamado), type))
                .filter(chamado -> matches(effectivePriority(chamado), priority))
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public AdminChamadoResponse atualizar(UUID id, AtualizarChamadoRequest request) {
        Chamado chamado = chamadoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        chamado.setStatus(request.status());
        if (request.type() != null) {
            chamado.setTipoRevisado(normalize(request.type()));
        }
        if (request.priority() != null) {
            chamado.setPrioridadeRevisada(normalize(request.priority()));
        }
        if (request.teamResponse() != null) {
            chamado.setRespostaEquipe(normalize(request.teamResponse()));
        }

        return toResponse(chamadoRepository.save(chamado));
    }

    private AdminChamadoResponse toResponse(Chamado chamado) {
        return new AdminChamadoResponse(
                chamado.getId(),
                chamado.getProtocolo(),
                chamado.getTitulo(),
                chamado.getDescricao(),
                chamado.getLocalizacao(),
                chamado.getStatus(),
                chamado.getTipoSugerido(),
                chamado.getPrioridadeSugerida(),
                effectiveType(chamado),
                effectivePriority(chamado),
                chamado.getRespostaEquipe(),
                chamado.getCreatedAt(),
                chamado.getUpdatedAt());
    }

    private String effectiveType(Chamado chamado) {
        return chamado.getTipoRevisado() != null
                ? chamado.getTipoRevisado()
                : chamado.getTipoSugerido();
    }

    private String effectivePriority(Chamado chamado) {
        return chamado.getPrioridadeRevisada() != null
                ? chamado.getPrioridadeRevisada()
                : chamado.getPrioridadeSugerida();
    }

    private boolean matches(String actual, String requested) {
        return requested == null || requested.isBlank()
                || (actual != null && actual.equalsIgnoreCase(requested.strip()));
    }

    private String normalize(String value) {
        String normalized = value.strip();
        return normalized.isEmpty() ? null : normalized;
    }
}
