
package com.nexusai.nexusai;

import java.time.LocalDateTime;

public record DocumentoDetalhe(
        Long id,
        String nomeArquivo,
        LocalDateTime dataUpload,
        String texto
) {
}
