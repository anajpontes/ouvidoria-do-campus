package br.com.senac.ouvidoria.service;

import br.com.senac.ouvidoria.model.Chamado;
import br.com.senac.ouvidoria.repository.ChamadoRepository;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class ConsultarChamadoService {

    private final ChamadoRepository chamadoRepository;
    private final FollowUpCodeService followUpCodeService;

    public ConsultarChamadoService(
            ChamadoRepository chamadoRepository,
            FollowUpCodeService followUpCodeService) {
        this.chamadoRepository = chamadoRepository;
        this.followUpCodeService = followUpCodeService;
    }

    public Optional<Chamado> consultar(String protocol, String submittedAccessCode) {
        if (!followUpCodeService.matches(protocol, submittedAccessCode)) {
            return Optional.empty();
        }

        return chamadoRepository.findByProtocolo(protocol);
    }
}
