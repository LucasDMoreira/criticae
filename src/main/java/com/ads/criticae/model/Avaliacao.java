package com.ads.criticae.model;

import java.time.LocalDateTime;

/**
 * Tabela "avaliacao": nota e comentário de um usuário sobre um filme.
 * Guardamos só os IDs (usuarioId, filmeId), padrão do Spring Data JDBC
 * para relacionar agregados diferentes.
 * HERANÇA: o id vem de EntidadeBase.
 */
public class Avaliacao extends EntidadeBase {

    private Long usuarioId;
    private Long filmeId;
    private Integer nota;        // 1 a 5 (validado no AvaliacaoService)
    private String comentario;
    private LocalDateTime data = LocalDateTime.now();

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    public Long getFilmeId() { return filmeId; }
    public void setFilmeId(Long filmeId) { this.filmeId = filmeId; }
    public Integer getNota() { return nota; }
    public void setNota(Integer nota) { this.nota = nota; }
    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }
    public LocalDateTime getData() { return data; }
    public void setData(LocalDateTime data) { this.data = data; }
}