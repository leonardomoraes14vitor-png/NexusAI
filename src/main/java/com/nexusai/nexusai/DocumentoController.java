
package com.nexusai.nexusai;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/documentos")
public class DocumentoController {

    private final LeitorPDF leitorPDF = new LeitorPDF();

    private final DocumentoRepository documentoRepository;
    private final PesquisaDocumentoService pesquisaDocumentoService;
    private final UsuarioRepository usuarioRepository;

    public DocumentoController(
            DocumentoRepository documentoRepository,
            PesquisaDocumentoService pesquisaDocumentoService,
            UsuarioRepository usuarioRepository) {

        this.documentoRepository = documentoRepository;
        this.pesquisaDocumentoService = pesquisaDocumentoService;
        this.usuarioRepository = usuarioRepository;
    }

    private Usuario usuarioLogado(Authentication authentication) {
        return usuarioRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException("Usuário não encontrado."));
    }

    @GetMapping
    public List<DocumentoResumo> listarDocumentos(
            Authentication authentication) {

        Usuario usuario = usuarioLogado(authentication);

        return documentoRepository
                .findAllByUsuarioIdOrderByDataUploadDesc(usuario.getId())
                .stream()
                .map(documento -> new DocumentoResumo(
                        documento.getId(),
                        documento.getNomeArquivo(),
                        documento.getDataUpload()
                ))
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentoDetalhe> obterDocumento(
            @PathVariable Long id,
            Authentication authentication) {

        Usuario usuario = usuarioLogado(authentication);

        return documentoRepository
                .findByIdAndUsuarioId(id, usuario.getId())
                .map(documento -> ResponseEntity.ok(
                        new DocumentoDetalhe(
                                documento.getId(),
                                documento.getNomeArquivo(),
                                documento.getDataUpload(),
                                documento.getTexto()
                        )
                ))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/pesquisar")
    public ResponseEntity<List<DocumentoTrecho>> pesquisarNoDocumento(
            @PathVariable Long id,
            @RequestParam String termo,
            Authentication authentication) {

        if (termo == null || termo.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        Usuario usuario = usuarioLogado(authentication);

        return documentoRepository
                .findByIdAndUsuarioId(id, usuario.getId())
                .map(documento -> {

                    String texto = documento.getTexto();
                    String textoMinusculo = texto.toLowerCase();
                    String termoMinusculo = termo.toLowerCase();

                    int posicao = textoMinusculo.indexOf(termoMinusculo);

                    if (posicao == -1) {
                        return ResponseEntity.ok(
                                List.<DocumentoTrecho>of()
                        );
                    }

                    int inicio = Math.max(0, posicao - 100);

                    int fim = Math.min(
                            texto.length(),
                            posicao + termo.length() + 150
                    );

                    String trecho = texto.substring(inicio, fim);

                    DocumentoTrecho resultado = new DocumentoTrecho(
                            documento.getId(),
                            documento.getNomeArquivo(),
                            trecho
                    );

                    return ResponseEntity.ok(List.of(resultado));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> excluirDocumento(
            @PathVariable Long id,
            Authentication authentication) {

        Usuario usuario = usuarioLogado(authentication);

        return documentoRepository
                .findByIdAndUsuarioId(id, usuario.getId())
                .map(documento -> {
                    documentoRepository.delete(documento);
                    return ResponseEntity.ok(
                            "Documento excluído com sucesso!"
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/pesquisar")
    public List<DocumentoResumo> pesquisarDocumentos(
            @RequestParam String termo,
            Authentication authentication) {

        Usuario usuario = usuarioLogado(authentication);

        return documentoRepository
                .findByTextoContainingIgnoreCaseAndUsuarioId(
                        termo,
                        usuario.getId()
                )
                .stream()
                .map(documento -> new DocumentoResumo(
                        documento.getId(),
                        documento.getNomeArquivo(),
                        documento.getDataUpload()
                ))
                .toList();
    }

    @GetMapping("/trechos")
    public List<DocumentoTrecho> pesquisarTrechos(
            @RequestParam String termo,
            Authentication authentication) {

        Usuario usuario = usuarioLogado(authentication);

        return pesquisaDocumentoService.pesquisar(
                termo,
                usuario.getId()
        );
    }

    @PostMapping("/upload")
    public String receberDocumento(
            @RequestParam("arquivo") MultipartFile arquivo,
            Authentication authentication) throws IOException {

        if (arquivo.isEmpty()) {
            return "Nenhum arquivo foi enviado.";
        }

        Usuario usuario = usuarioLogado(authentication);

        String texto = leitorPDF.extrairTexto(arquivo.getBytes());

        if (texto.isBlank()) {
            return "O PDF foi recebido, mas não encontramos texto para extrair.";
        }

        Documento documento = new Documento(
                arquivo.getOriginalFilename(),
                texto,
                usuario
        );

        Documento salvo = documentoRepository.save(documento);

        return "Documento salvo com sucesso no PostgreSQL!"
                + "\nID: " + salvo.getId()
                + "\nNome: " + salvo.getNomeArquivo()
                + "\nCaracteres extraídos: " + texto.length();
    }
}
