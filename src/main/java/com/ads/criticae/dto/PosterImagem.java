package com.ads.criticae.dto;

/** Imagem do pôster: tipo (ex.: image/png) e os bytes do arquivo. */
public record PosterImagem(String tipo, byte[] dados) {}