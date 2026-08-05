-- ============================================================================
--  PORTAL DE DENUNCIAS - GRUPO COPPEL
--  Script 2 de 2: datos iniciales (catalogos + usuario administrador)
--
--  Ejecutar DESPUES de 01_schema.sql:
--     psql -U postgres -d portal_denuncias -f 02_seed.sql
-- ============================================================================

-- ---------------------------------------------------------------------------
-- Empresas / Organizaciones
-- ---------------------------------------------------------------------------
INSERT INTO empresa (nombre) VALUES
    ('Afore Coppel'),
    ('BanCoppel'),
    ('Coppel');


-- ---------------------------------------------------------------------------
-- Paises
-- ---------------------------------------------------------------------------
INSERT INTO pais (nombre, codigo_iso) VALUES
    ('Argentina',      'ARG'),
    ('Estados Unidos', 'USA'),
    ('Mexico',         'MEX');


-- ---------------------------------------------------------------------------
-- Estados por pais
-- ---------------------------------------------------------------------------
INSERT INTO estado (id_pais, nombre)
SELECT id_pais, 'Buenos Aires'   FROM pais WHERE codigo_iso = 'ARG';

INSERT INTO estado (id_pais, nombre)
SELECT id_pais, 'California'     FROM pais WHERE codigo_iso = 'USA';

INSERT INTO estado (id_pais, nombre)
SELECT id_pais, 'Aguascalientes' FROM pais WHERE codigo_iso = 'MEX';

INSERT INTO estado (id_pais, nombre)
SELECT id_pais, 'Campeche'       FROM pais WHERE codigo_iso = 'MEX';

INSERT INTO estado (id_pais, nombre)
SELECT id_pais, 'CDMX'           FROM pais WHERE codigo_iso = 'MEX';


-- ---------------------------------------------------------------------------
-- Estatus de denuncia
--   EN_PROCESO se asigna automaticamente al registrar.
--   FINALIZADA y CANCELADA son los unicos que puede aplicar el administrador.
-- ---------------------------------------------------------------------------
INSERT INTO estatus_denuncia (codigo, nombre, es_final) VALUES
    ('EN_PROCESO', 'En proceso', FALSE),
    ('FINALIZADA', 'Finalizada', TRUE),
    ('CANCELADA',  'Cancelada',  TRUE);


-- ---------------------------------------------------------------------------
-- Usuario administrador
--   Usuario:    admin
--   Contrasena: Admin123*
--   El valor almacenado es el hash BCrypt, no la contrasena en claro.
-- ---------------------------------------------------------------------------
INSERT INTO usuario (usuario, nombre_completo, password_hash, rol) VALUES
    ('admin',
     'Administrador del Portal',
     '$2a$10$3E70eIHPtP5zW6zvwn7eOOImmKxBDApHYa3sBSGOiqxHP7sxN3GJS',
     'ADMINISTRADOR');

-- Segundo usuario de ejemplo
--   Usuario:    supervisor
--   Contrasena: Coppel2024*
INSERT INTO usuario (usuario, nombre_completo, password_hash, rol) VALUES
    ('supervisor',
     'Supervisor de Cumplimiento',
     '$2a$10$UD7GWbDPzRyhOY/i6dueTOmDI21Ra40z9d/gqsbX6SAnZC3D.VpXG',
     'ADMINISTRADOR');
