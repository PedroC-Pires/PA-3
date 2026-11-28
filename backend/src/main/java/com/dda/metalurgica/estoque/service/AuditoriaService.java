package com.dda.metalurgica.estoque.service;

import com.dda.metalurgica.estoque.domain.AcaoAuditoria;
import com.dda.metalurgica.estoque.domain.Auditoria;
import com.dda.metalurgica.estoque.domain.Usuario;
import com.dda.metalurgica.estoque.dto.AuditoriaResponse;
import com.dda.metalurgica.estoque.dto.PaginacaoResponse;
import com.dda.metalurgica.estoque.repository.AuditoriaRepository;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;

    public AuditoriaService(AuditoriaRepository auditoriaRepository) {
        this.auditoriaRepository = auditoriaRepository;
    }

    public void registrar(Usuario usuario, AcaoAuditoria acao, String recurso, String detalhes) {
        auditoriaRepository.save(new Auditoria(usuario, acao, recurso, detalhes));
    }

    @Transactional(readOnly = true)
    public List<AuditoriaResponse> listar() {
        return auditoriaRepository.findAllByOrderByDataHoraDesc().stream()
                .map(this::responder)
                .toList();
    }

    @Transactional(readOnly = true)
    public PaginacaoResponse<AuditoriaResponse> listarPaginado(Pageable paginacao) {
        return PaginacaoResponse.de(auditoriaRepository.findAll(paginacao).map(this::responder));
    }

    private AuditoriaResponse responder(Auditoria a) {
        return new AuditoriaResponse(
                a.getId(),
                a.getDataHora(),
                a.getUsuario().getId(),
                a.getUsuario().getNome(),
                a.getAcao(),
                a.getRecurso(),
                a.getDetalhes());
    }
}