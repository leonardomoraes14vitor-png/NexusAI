
package com.nexusai.nexusai;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Sort;
import java.util.List;

public interface HistoricoPesquisaRepository
        extends JpaRepository<HistoricoPesquisa, Long> {

    List<HistoricoPesquisa> findAllByUsuarioId(
            Long usuarioId,
            Sort sort
    );

    long countByUsuarioId(Long usuarioId);
}
