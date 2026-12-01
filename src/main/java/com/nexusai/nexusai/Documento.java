
package com.nexusai.nexusai;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "documentos")
public class Documento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nomeArquivo;

    @Column(columnDefinition = "TEXT")
    private String texto;

    private LocalDateTime dataUpload;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    public Documento() {
    }

    public Documento(String nomeArquivo, String texto, Usuario usuario) {
        this.nomeArquivo = nomeArquivo;
        this.texto = texto;
        this.usuario = usuario;
        this.dataUpload = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getNomeArquivo() {
        return nomeArquivo;
    }

    public String getTexto() {
        return texto;
    }

    public LocalDateTime getDataUpload() {
        return dataUpload;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
}
