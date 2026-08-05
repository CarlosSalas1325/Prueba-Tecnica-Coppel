-- ============================================================================
--  PORTAL DE DENUNCIAS - GRUPO COPPEL
--
--  Ejecutar con:
--     psql -U postgres -d portal_denuncias -f 01_schema.sql
-- ============================================================================

-- ---------------------------------------------------------------------------
-- Limpieza (permite volver a ejecutar el script desde cero)
-- ---------------------------------------------------------------------------
DROP TABLE IF EXISTS comentario        CASCADE;
DROP TABLE IF EXISTS denuncia          CASCADE;
DROP TABLE IF EXISTS estado            CASCADE;
DROP TABLE IF EXISTS pais              CASCADE;
DROP TABLE IF EXISTS empresa           CASCADE;
DROP TABLE IF EXISTS estatus_denuncia  CASCADE;
DROP TABLE IF EXISTS usuario           CASCADE;
DROP SEQUENCE IF EXISTS seq_folio_denuncia;


-- ---------------------------------------------------------------------------
-- CATALOGO: Empresa / Organizacion
-- ---------------------------------------------------------------------------
CREATE TABLE empresa (
    id_empresa   SERIAL       PRIMARY KEY,
    nombre       VARCHAR(100) NOT NULL,
    activo       BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_empresa_nombre UNIQUE (nombre)
);

COMMENT ON TABLE empresa IS 'Empresas del grupo sobre las que se puede levantar una denuncia';


-- ---------------------------------------------------------------------------
-- CATALOGO: Pais
-- ---------------------------------------------------------------------------
CREATE TABLE pais (
    id_pais      SERIAL       PRIMARY KEY,
    nombre       VARCHAR(100) NOT NULL,
    codigo_iso   VARCHAR(3)   NOT NULL,
    activo       BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_pais_nombre UNIQUE (nombre),
    CONSTRAINT uq_pais_codigo UNIQUE (codigo_iso)
);


-- ---------------------------------------------------------------------------
-- CATALOGO: Estado (dependiente de Pais)
-- ---------------------------------------------------------------------------
CREATE TABLE estado (
    id_estado    SERIAL       PRIMARY KEY,
    id_pais      INTEGER      NOT NULL,
    nombre       VARCHAR(100) NOT NULL,
    activo       BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_estado_pais  FOREIGN KEY (id_pais) REFERENCES pais (id_pais),
    CONSTRAINT uq_estado_pais  UNIQUE (id_pais, nombre)
);

CREATE INDEX idx_estado_pais ON estado (id_pais);


-- ---------------------------------------------------------------------------
-- CATALOGO: Estatus de la denuncia
-- ---------------------------------------------------------------------------
CREATE TABLE estatus_denuncia (
    id_estatus   SERIAL       PRIMARY KEY,
    codigo       VARCHAR(20)  NOT NULL,
    nombre       VARCHAR(50)  NOT NULL,
    es_final     BOOLEAN      NOT NULL DEFAULT FALSE,
    CONSTRAINT uq_estatus_codigo UNIQUE (codigo)
);

COMMENT ON COLUMN estatus_denuncia.es_final IS 'TRUE = estatus de cierre, ya no admite mas cambios';


-- ---------------------------------------------------------------------------
-- Usuarios del portal administrativo
-- ---------------------------------------------------------------------------
CREATE TABLE usuario (
    id_usuario       SERIAL       PRIMARY KEY,
    usuario          VARCHAR(50)  NOT NULL,
    nombre_completo  VARCHAR(150) NOT NULL,
    password_hash    VARCHAR(100) NOT NULL,
    rol              VARCHAR(20)  NOT NULL DEFAULT 'ADMINISTRADOR',
    activo           BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_creacion   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_usuario_usuario UNIQUE (usuario),
    CONSTRAINT chk_usuario_rol    CHECK (rol IN ('ADMINISTRADOR'))
);

COMMENT ON COLUMN usuario.password_hash IS 'Hash BCrypt, nunca se almacena la contrasena en claro';


-- ---------------------------------------------------------------------------
-- Secuencia del folio: garantiza siempre 5 digitos (10000 - 99999)
-- ---------------------------------------------------------------------------
CREATE SEQUENCE seq_folio_denuncia
    START WITH 10000
    INCREMENT BY 1
    MINVALUE 10000
    MAXVALUE 99999
    NO CYCLE;


-- ---------------------------------------------------------------------------
-- Denuncia
-- ---------------------------------------------------------------------------
CREATE TABLE denuncia (
    id_denuncia          BIGSERIAL    PRIMARY KEY,
    folio                VARCHAR(5)   NOT NULL,
    id_empresa           INTEGER      NOT NULL,
    id_pais              INTEGER      NOT NULL,
    id_estado            INTEGER      NOT NULL,
    numero_centro        INTEGER      NOT NULL,
    anonimo              BOOLEAN      NOT NULL,
    nombre_completo      VARCHAR(150),
    correo               VARCHAR(150),
    telefono             VARCHAR(20),
    detalle              VARCHAR(5000) NOT NULL,
    fecha_hechos         DATE         NOT NULL,
    password_hash        VARCHAR(100) NOT NULL,
    id_estatus           INTEGER      NOT NULL,
    fecha_registro       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion  TIMESTAMP,

    CONSTRAINT uq_denuncia_folio    UNIQUE (folio),
    CONSTRAINT fk_denuncia_empresa  FOREIGN KEY (id_empresa) REFERENCES empresa (id_empresa),
    CONSTRAINT fk_denuncia_pais     FOREIGN KEY (id_pais)    REFERENCES pais (id_pais),
    CONSTRAINT fk_denuncia_estado   FOREIGN KEY (id_estado)  REFERENCES estado (id_estado),
    CONSTRAINT fk_denuncia_estatus  FOREIGN KEY (id_estatus) REFERENCES estatus_denuncia (id_estatus),


    CONSTRAINT chk_denuncia_folio   CHECK (folio ~ '^[0-9]{5}$'),
   
    CONSTRAINT chk_denuncia_centro  CHECK (numero_centro > 0),
    -- Si la denuncia NO es anonima, los datos de contacto son obligatorios
    CONSTRAINT chk_denuncia_contacto CHECK (
        anonimo = TRUE
        OR (nombre_completo IS NOT NULL AND correo IS NOT NULL AND telefono IS NOT NULL)
    )
);

CREATE INDEX idx_denuncia_estatus  ON denuncia (id_estatus);
CREATE INDEX idx_denuncia_empresa  ON denuncia (id_empresa);
CREATE INDEX idx_denuncia_fecha    ON denuncia (fecha_registro DESC);

COMMENT ON COLUMN denuncia.password_hash IS 'Hash BCrypt de la contrasena de seguimiento capturada por el denunciante';


-- ---------------------------------------------------------------------------
-- Comentarios / bitacora de la denuncia
-- ---------------------------------------------------------------------------
CREATE TABLE comentario (
    id_comentario         BIGSERIAL   PRIMARY KEY,
    id_denuncia           BIGINT      NOT NULL,
    id_usuario            INTEGER,
    comentario            VARCHAR(2000) NOT NULL,
    id_estatus_resultante INTEGER,
    fecha_registro        TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_comentario_denuncia FOREIGN KEY (id_denuncia) REFERENCES denuncia (id_denuncia) ON DELETE CASCADE,
    CONSTRAINT fk_comentario_usuario  FOREIGN KEY (id_usuario)  REFERENCES usuario (id_usuario),
    CONSTRAINT fk_comentario_estatus  FOREIGN KEY (id_estatus_resultante) REFERENCES estatus_denuncia (id_estatus)
);

CREATE INDEX idx_comentario_denuncia ON comentario (id_denuncia, fecha_registro);

COMMENT ON COLUMN comentario.id_estatus_resultante IS 'Se llena solo cuando el comentario acompana un cambio de estatus (trazabilidad legal)';
