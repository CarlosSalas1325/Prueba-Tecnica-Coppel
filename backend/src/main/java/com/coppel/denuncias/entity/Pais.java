package com.coppel.denuncias.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Catalogo de paises donde opera el grupo. */
@Entity
@Table(name = "pais")
@Getter
@Setter
@NoArgsConstructor
public class Pais {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pais")
    private Integer id;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "codigo_iso", nullable = false, length = 3)
    private String codigoIso;

    @Column(name = "activo", nullable = false)
    private Boolean activo = true;
}
