package com.coppel.denuncias.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Denuncia registrada por un denunciante.
 * El folio es la unica llave que conoce el denunciante para dar seguimiento.
 */
@Entity
@Table(name = "denuncia")
@Getter
@Setter
@NoArgsConstructor
public class Denuncia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_denuncia")
    private Long id;

    /** Folio numerico de 5 digitos generado por la secuencia de base de datos. */
    @Column(name = "folio", nullable = false, length = 5, updatable = false)
    private String folio;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_empresa", nullable = false)
    private Empresa empresa;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_pais", nullable = false)
    private Pais pais;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_estado", nullable = false)
    private Estado estado;

    @Column(name = "numero_centro", nullable = false)
    private Integer numeroCentro;

    @Column(name = "anonimo", nullable = false)
    private Boolean anonimo;

    @Column(name = "nombre_completo", length = 150)
    private String nombreCompleto;

    @Column(name = "correo", length = 150)
    private String correo;

    @Column(name = "telefono", length = 20)
    private String telefono;

    @Column(name = "detalle", nullable = false, length = 5000)
    private String detalle;

    @Column(name = "fecha_hechos", nullable = false)
    private LocalDate fechaHechos;

    /** Hash BCrypt de la contrasena de seguimiento. */
    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_estatus", nullable = false)
    private EstatusDenuncia estatus;

    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @OneToMany(mappedBy = "denuncia", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("fechaRegistro ASC")
    private List<Comentario> comentarios = new ArrayList<>();

    @PrePersist
    void alPersistir() {
        if (fechaRegistro == null) {
            fechaRegistro = LocalDateTime.now();
        }
    }

    /** Agrega un comentario manteniendo sincronizada la relacion en ambos sentidos. */
    public void agregarComentario(Comentario comentario) {
        comentario.setDenuncia(this);
        this.comentarios.add(comentario);
    }

    public boolean estaCerrada() {
        return estatus != null && Boolean.TRUE.equals(estatus.getEsFinal());
    }   

    
}
