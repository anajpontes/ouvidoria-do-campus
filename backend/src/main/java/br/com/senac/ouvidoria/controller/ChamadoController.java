package br.com.senac.ouvidoria.controller;

import br.com.senac.ouvidoria.model.Chamado;
import br.com.senac.ouvidoria.service.ConsultarChamadoService;
import br.com.senac.ouvidoria.service.FollowUpCodeService;
import br.com.senac.ouvidoria.service.GeminiClassificationService;
import br.com.senac.ouvidoria.service.RegistrarChamadoService;
import jakarta.validation.Valid;
import java.nio.ByteBuffer;
import java.util.Base64;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chamados")
public class ChamadoController {

    private final RegistrarChamadoService registrarChamadoService;
    private final ConsultarChamadoService consultarChamadoService;
    private final FollowUpCodeService followUpCodeService;
    private final GeminiClassificationService geminiClassificationService;

    public ChamadoController(
            RegistrarChamadoService registrarChamadoService,
            ConsultarChamadoService consultarChamadoService,
            FollowUpCodeService followUpCodeService,
            GeminiClassificationService geminiClassificationService) {
        this.registrarChamadoService = registrarChamadoService;
        this.consultarChamadoService = consultarChamadoService;
        this.followUpCodeService = followUpCodeService;
        this.geminiClassificationService = geminiClassificationService;
    }

    @PostMapping
    public ResponseEntity<ChamadoCriadoResponse> criar(
            @Valid @RequestBody CriarChamadoRequest request) {
        Chamado chamado = new Chamado();
            chamado.setProtocolo(novoProtocolo());
        chamado.setTitulo(request.title().strip());
        chamado.setDescricao(request.description().strip());
        chamado.setLocalizacao(request.location().strip());

        geminiClassificationService.suggest(
                        chamado.getTitulo(), chamado.getDescricao(), chamado.getLocalizacao())
                .ifPresent(suggestion -> {
                    chamado.setTipoSugerido(suggestion.type());
                    chamado.setPrioridadeSugerida(suggestion.priority());
                });

        Chamado criado = registrarChamadoService.registrar(chamado, request.email().strip());
        ChamadoCriadoResponse response = new ChamadoCriadoResponse(
                criado.getProtocolo(),
                followUpCodeService.generate(criado.getProtocolo()),
                criado.getStatus(),
                criado.getCreatedAt());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/consulta")
    public ResponseEntity<AcompanhamentoChamadoResponse> consultar(
            @Valid @RequestBody ConsultarChamadoRequest request) {
        return consultarChamadoService.consultar(
                        request.protocol().strip(), request.accessCode().strip())
                .map(chamado -> ResponseEntity.ok(new AcompanhamentoChamadoResponse(
                        chamado.getProtocolo(),
                        chamado.getStatus(),
                        chamado.getCreatedAt(),
                        chamado.getUpdatedAt(),
                        chamado.getRespostaEquipe())))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private static String novoProtocolo() {
        UUID value = UUID.randomUUID();
        byte[] bytes = ByteBuffer.allocate(Long.BYTES * 2)
                .putLong(value.getMostSignificantBits())
                .putLong(value.getLeastSignificantBits())
                .array();
        return "OUV-" + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
