
package com.nexusai.nexusai;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DocumentoRepository extends JpaRepository<Documento, Long> {

    List<Documento> findAllByUsuarioIdOrderByDataUploadDesc(Long usuarioId);

    Optional<Documento> findByIdAndUsuarioId(Long id, Long usuarioId);

    List<Documento> findByTextoContainingIgnoreCaseAndUsuarioId(
            String termo,
            Long usuarioId
    );

    boolean existsByIdAndUsuarioId(Long id, Long usuarioId);
}
