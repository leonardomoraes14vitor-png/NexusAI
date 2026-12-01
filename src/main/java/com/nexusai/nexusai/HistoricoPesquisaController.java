
package com.nexusai.nexusai;

import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/historico")
public class HistoricoPesquisaController {

    private final HistoricoPesquisaRepository historicoRepository;
    private final UsuarioRepository usuarioRepository;

    public HistoricoPesquisaController(
            HistoricoPesquisaRepository historicoRepository,
            UsuarioRepository usuarioRepository) {

        this.historicoRepository = historicoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    private Usuario usuarioLogado(Authentication authentication) {
        return usuarioRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException("Usuário não encontrado."));
    }

    @GetMapping
    public List<HistoricoPesquisa> listarHistorico(
            Authentication authentication) {

        Usuario usuario = usuarioLogado(authentication);

        return historicoRepository.findAllByUsuarioId(
                usuario.getId(),
                Sort.by(
                        Sort.Direction.DESC,
                        "dataPesquisa"
                )
        );
    }

    @GetMapping("/total")
    public long contarPesquisas(Authentication authentication) {

        Usuario usuario = usuarioLogado(authentication);

        return historicoRepository.countByUsuarioId(usuario.getId());
    }
}
