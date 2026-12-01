
package com.nexusai.nexusai;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PesquisaDocumentoService {

    private final DocumentoRepository documentoRepository;

    public PesquisaDocumentoService(DocumentoRepository documentoRepository) {
        this.documentoRepository = documentoRepository;
    }

    public List<DocumentoTrecho> pesquisar(String termo, Long usuarioId) {

        if (termo == null || termo.isBlank()) {
            throw new IllegalArgumentException(
                    "Digite um termo para pesquisar."
            );
        }

        return documentoRepository
                .findByTextoContainingIgnoreCaseAndUsuarioId(
                        termo,
                        usuarioId
                )
                .stream()
                .map(documento -> {

                    String texto = documento.getTexto();

                    int posicao = texto.toLowerCase()
                            .indexOf(termo.toLowerCase());

                    int inicio = Math.max(0, posicao - 100);

                    int fim = Math.min(
                            texto.length(),
                            posicao + termo.length() + 150
                    );

                    String trecho = texto.substring(inicio, fim);

                    return new DocumentoTrecho(
                            documento.getId(),
                            documento.getNomeArquivo(),
                            trecho
                    );
                })
                .toList();
    }
}
    