package com.coppel.denuncias.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Catalogo de estatus posibles de una denuncia. */
@Entity
@Table(name = "estatus_denuncia")
@Getter
@Setter
@NoArgsConstructor
public class EstatusDenuncia {

    /** Estatus que se asigna automaticamente al registrar una denuncia. */
    public static final String EN_PROCESO = "EN_PROCESO";
    public static final String FINALIZADA = "FINALIZADA";
    public static final String CANCELADA  = "CANCELADA";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_estatus")
    private Integer id;

    @Column(name = "codigo", nullable = false, length = 20)
    private String codigo;

    @Column(name = "nombre", nullable = false, length = 50)
    private String nombre;

    @Column(name = "es_final", nullable = false)
    private Boolean esFinal = false;
}
