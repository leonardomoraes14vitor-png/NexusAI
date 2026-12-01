
package com.nexusai.nexusai;

import java.time.LocalDateTime;

public record DocumentoResumo(
        Long id,
        String nomeArquivo,
        LocalDateTime dataUpload
) {
}
