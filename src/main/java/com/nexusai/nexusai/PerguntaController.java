
package com.nexusai.nexusai;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/perguntas")
public class PerguntaController {

    private final PesquisaDocumentoService pesquisaDocumentoService;
    private final HistoricoPesquisaRepository historicoRepository;
    private final UsuarioRepository usuarioRepository;

    public PerguntaController(
            PesquisaDocumentoService pesquisaDocumentoService,
            HistoricoPesquisaRepository historicoRepository,
            UsuarioRepository usuarioRepository) {

        this.pesquisaDocumentoService = pesquisaDocumentoService;
        this.historicoRepository = historicoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @PostMapping
    public String receberPergunta(
            @RequestBody String pergunta,
            Authentication authentication) {

        if (pergunta == null || pergunta.isBlank()) {
            return "Digite uma pergunta.";
        }

        Usuario usuario = usuarioRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException("Usuário não encontrado."));

        historicoRepository.save(new HistoricoPesquisa(pergunta, usuario));

        List<DocumentoTrecho> trechos =
                pesquisaDocumentoService.pesquisar(
                        pergunta,
                        usuario.getId()
                );

        if (trechos.isEmpty()) {
            return "Não encontrei informações relacionadas à sua pesquisa nos documentos cadastrados.";
        }

        StringBuilder resposta = new StringBuilder();

        resposta.append("Encontrei estas informações nos documentos:\n\n");

        for (DocumentoTrecho trecho : trechos) {
            resposta.append("Documento: ")
                    .append(trecho.nomeArquivo())
                    .append("\n");

            resposta.append("Trecho encontrado: ")
                    .append(trecho.trecho())
                    .append("\n\n--------------------\n\n");
        }

        return resposta.toString();
    }
}
