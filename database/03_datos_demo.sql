-- ============================================================================
--  PORTAL DE DENUNCIAS - GRUPO COPPEL
--  Script OPCIONAL: denuncias de ejemplo para probar el portal administrativo
--  sin tener que capturarlas a mano.
--
--  La contrasena de seguimiento de las tres denuncias es: Denuncia123
--
--     psql -U postgres -d portal_denuncias -f 03_datos_demo.sql
-- ============================================================================

-- Denuncia 1 - anonima, en proceso
INSERT INTO denuncia (
    folio, id_empresa, id_pais, id_estado, numero_centro, anonimo,
    detalle, fecha_hechos, password_hash, id_estatus
)
SELECT
    LPAD(nextval('seq_folio_denuncia')::TEXT, 5, '0'),
    (SELECT id_empresa FROM empresa WHERE nombre = 'Coppel'),
    (SELECT id_pais    FROM pais    WHERE codigo_iso = 'MEX'),
    (SELECT e.id_estado FROM estado e JOIN pais p ON p.id_pais = e.id_pais
      WHERE p.codigo_iso = 'MEX' AND e.nombre = 'CDMX'),
    1420,
    TRUE,
    'Se detectaron faltantes recurrentes en el corte de caja del turno vespertino sin que se levante el reporte correspondiente.',
    DATE '2026-06-12',
    '$2a$10$zDwLoxwxGJW4DBXtRRqfXu52JLUVq4liSYDHAfA0Xsel0DZz/L3ti',
    (SELECT id_estatus FROM estatus_denuncia WHERE codigo = 'EN_PROCESO');

-- Denuncia 2 - identificada, en proceso
INSERT INTO denuncia (
    folio, id_empresa, id_pais, id_estado, numero_centro, anonimo,
    nombre_completo, correo, telefono,
    detalle, fecha_hechos, password_hash, id_estatus
)
SELECT
    LPAD(nextval('seq_folio_denuncia')::TEXT, 5, '0'),
    (SELECT id_empresa FROM empresa WHERE nombre = 'BanCoppel'),
    (SELECT id_pais    FROM pais    WHERE codigo_iso = 'MEX'),
    (SELECT e.id_estado FROM estado e JOIN pais p ON p.id_pais = e.id_pais
      WHERE p.codigo_iso = 'MEX' AND e.nombre = 'Aguascalientes'),
    308,
    FALSE,
    'Maria Fernanda Rios',
    'mf.rios@example.com',
    '4491234567',
    'Un companero solicita comisiones no autorizadas a los clientes por agilizar tramites de apertura de cuenta.',
    DATE '2026-07-03',
    '$2a$10$zDwLoxwxGJW4DBXtRRqfXu52JLUVq4liSYDHAfA0Xsel0DZz/L3ti',
    (SELECT id_estatus FROM estatus_denuncia WHERE codigo = 'EN_PROCESO');

-- Denuncia 3 - anonima, ya finalizada y con bitacora
INSERT INTO denuncia (
    folio, id_empresa, id_pais, id_estado, numero_centro, anonimo,
    detalle, fecha_hechos, password_hash, id_estatus, fecha_actualizacion
)
SELECT
    LPAD(nextval('seq_folio_denuncia')::TEXT, 5, '0'),
    (SELECT id_empresa FROM empresa WHERE nombre = 'Afore Coppel'),
    (SELECT id_pais    FROM pais    WHERE codigo_iso = 'ARG'),
    (SELECT e.id_estado FROM estado e JOIN pais p ON p.id_pais = e.id_pais
      WHERE p.codigo_iso = 'ARG' AND e.nombre = 'Buenos Aires'),
    77,
    TRUE,
    'Presion al personal para registrar afiliaciones sin el consentimiento firmado del trabajador.',
    DATE '2026-05-28',
    '$2a$10$zDwLoxwxGJW4DBXtRRqfXu52JLUVq4liSYDHAfA0Xsel0DZz/L3ti',
    (SELECT id_estatus FROM estatus_denuncia WHERE codigo = 'FINALIZADA'),
    CURRENT_TIMESTAMP;

-- Bitacora de la denuncia 3
INSERT INTO comentario (id_denuncia, id_usuario, comentario, id_estatus_resultante)
SELECT
    d.id_denuncia,
    (SELECT id_usuario FROM usuario WHERE usuario = 'admin'),
    'Se turna el caso al area de Cumplimiento para su investigacion.',
    NULL
FROM denuncia d
WHERE d.detalle LIKE 'Presion al personal%';

INSERT INTO comentario (id_denuncia, id_usuario, comentario, id_estatus_resultante)
SELECT
    d.id_denuncia,
    (SELECT id_usuario FROM usuario WHERE usuario = 'admin'),
    'Investigacion concluida. Se aplicaron las medidas disciplinarias correspondientes.',
    (SELECT id_estatus FROM estatus_denuncia WHERE codigo = 'FINALIZADA')
FROM denuncia d
WHERE d.detalle LIKE 'Presion al personal%';
