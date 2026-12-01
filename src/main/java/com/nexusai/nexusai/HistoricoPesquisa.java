
package com.nexusai.nexusai;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "historico_pesquisas")
public class HistoricoPesquisa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT")
    private String pergunta;

    private LocalDateTime dataPesquisa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    public HistoricoPesquisa() {
    }

    public HistoricoPesquisa(String pergunta, Usuario usuario) {
        this.pergunta = pergunta;
        this.usuario = usuario;
        this.dataPesquisa = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getPergunta() {
        return pergunta;
    }

    public LocalDateTime getDataPesquisa() {
        return dataPesquisa;
    }

    public Usuario getUsuario() {
        return usuario;
    }
}
