--
-- PostgreSQL database dump
--

\restrict 2iIeHfSWJ2EsrPlqdGSlqpdZQULMCzpsQLrK1cur3e3p9rfg9I26OWYsazbVGNK

-- Dumped from database version 18.4
-- Dumped by pg_dump version 18.4

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Name: auditoria; Type: SCHEMA; Schema: -; Owner: postgres
--

CREATE SCHEMA auditoria;


ALTER SCHEMA auditoria OWNER TO postgres;

--
-- Name: evaluacion; Type: SCHEMA; Schema: -; Owner: postgres
--

CREATE SCHEMA evaluacion;


ALTER SCHEMA evaluacion OWNER TO postgres;

--
-- Name: organizacion; Type: SCHEMA; Schema: -; Owner: postgres
--

CREATE SCHEMA organizacion;


ALTER SCHEMA organizacion OWNER TO postgres;

--
-- Name: seguridad; Type: SCHEMA; Schema: -; Owner: postgres
--

CREATE SCHEMA seguridad;


ALTER SCHEMA seguridad OWNER TO postgres;

--
-- Name: trg_auditar_empleados_fn(); Type: FUNCTION; Schema: auditoria; Owner: postgres
--

CREATE FUNCTION auditoria.trg_auditar_empleados_fn() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
BEGIN
    IF (TG_OP = 'UPDATE') THEN
        INSERT INTO auditoria.auditoria_empleados (empleado_id, dni_afectado, accion_realizada, valores_anteriores, valores_nuevos)
        VALUES (OLD.empleado_id, OLD.dni, 'UPDATE', to_jsonb(OLD), to_jsonb(NEW));
        RETURN NEW;
    ELSIF (TG_OP = 'DELETE') THEN
        INSERT INTO auditoria.auditoria_empleados (empleado_id, dni_afectado, accion_realizada, valores_anteriores, valores_nuevos)
        VALUES (OLD.empleado_id, OLD.dni, 'DELETE', to_jsonb(OLD), NULL);
        RETURN OLD;
    END IF;
    RETURN NULL;
END;
$$;


ALTER FUNCTION auditoria.trg_auditar_empleados_fn() OWNER TO postgres;

--
-- Name: fn_calcular_tasa_participacion(integer, integer); Type: FUNCTION; Schema: evaluacion; Owner: postgres
--

CREATE FUNCTION evaluacion.fn_calcular_tasa_participacion(p_total integer, p_respondidos integer) RETURNS numeric
    LANGUAGE plpgsql
    AS $$
BEGIN
    IF p_total = 0 THEN
        RETURN 0.00;
    END IF;
    RETURN ROUND(((p_respondidos::DECIMAL / p_total::DECIMAL) * 100), 2);
END;
$$;


ALTER FUNCTION evaluacion.fn_calcular_tasa_participacion(p_total integer, p_respondidos integer) OWNER TO postgres;

--
-- Name: sp_registrar_y_notificar_encuesta(integer, character varying, character varying, integer); Type: PROCEDURE; Schema: evaluacion; Owner: postgres
--

CREATE PROCEDURE evaluacion.sp_registrar_y_notificar_encuesta(IN p_area_destino_id integer, IN p_nombre_encuesta character varying, IN p_enlace_forms character varying, IN p_enviado_por integer)
    LANGUAGE plpgsql
    AS $$
DECLARE
    v_encuesta_id INT;
    v_total_empleados INT;
BEGIN
    -- Contar empleados activos asignados a esa área (o globales)
    SELECT COUNT(*) INTO v_total_empleados 
    FROM organizacion.empleados 
    WHERE (area_id = p_area_destino_id OR p_area_destino_id IS NULL) AND activo = TRUE;

    -- Insertar Encuesta Principal
    INSERT INTO evaluacion.encuestas (area_destino_id, nombre_encuesta, enlace_forms, total_empleados_notificados, enviado_por_id)
    VALUES (p_area_destino_id, p_nombre_encuesta, p_enlace_forms, v_total_empleados, p_enviado_por)
    RETURNING encuesta_id INTO v_encuesta_id;

    -- Registrar a cada empleado en la tabla de asignación/participantes
    INSERT INTO evaluacion.encuesta_participants (encuesta_id, empleado_id, respondido)
    SELECT v_encuesta_id, empleado_id, FALSE
    FROM organizacion.empleados
    WHERE (area_id = p_area_destino_id OR p_area_destino_id IS NULL) AND activo = TRUE;

    -- Confirmar Transacción de manera explícita (Manejo solicitado por requerimientos)
    COMMIT;
    
EXCEPTION WHEN OTHERS THEN
    ROLLBACK;
    RAISE EXCEPTION 'Error crítico en la transacción: %', SQLERRM;
END;
$$;


ALTER PROCEDURE evaluacion.sp_registrar_y_notificar_encuesta(IN p_area_destino_id integer, IN p_nombre_encuesta character varying, IN p_enlace_forms character varying, IN p_enviado_por integer) OWNER TO postgres;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: auditoria_empleados; Type: TABLE; Schema: auditoria; Owner: postgres
--

CREATE TABLE auditoria.auditoria_empleados (
    auditoria_id integer NOT NULL,
    empleado_id integer NOT NULL,
    dni_afectado character(8) NOT NULL,
    accion_realizada character varying(100) NOT NULL,
    valores_anteriores jsonb,
    valores_nuevos jsonb,
    fecha_cambio timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    ejecutado_por_usuario_id integer
);


ALTER TABLE auditoria.auditoria_empleados OWNER TO postgres;

--
-- Name: auditoria_empleados_auditoria_id_seq; Type: SEQUENCE; Schema: auditoria; Owner: postgres
--

ALTER TABLE auditoria.auditoria_empleados ALTER COLUMN auditoria_id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME auditoria.auditoria_empleados_auditoria_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: alertas; Type: TABLE; Schema: evaluacion; Owner: postgres
--

CREATE TABLE evaluacion.alertas (
    alerta_id integer NOT NULL,
    fecha_generada timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    tipo_incidencia character varying(50) NOT NULL,
    origen character varying(100) NOT NULL,
    descripcion text NOT NULL,
    area_afectada_id integer
);


ALTER TABLE evaluacion.alertas OWNER TO postgres;

--
-- Name: alertas_alerta_id_seq; Type: SEQUENCE; Schema: evaluacion; Owner: postgres
--

ALTER TABLE evaluacion.alertas ALTER COLUMN alerta_id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME evaluacion.alertas_alerta_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: alertas_encuestas; Type: TABLE; Schema: evaluacion; Owner: postgres
--

CREATE TABLE evaluacion.alertas_encuestas (
    alerta_id integer NOT NULL,
    encuesta_id integer NOT NULL,
    fecha_alerta date DEFAULT CURRENT_DATE,
    dias_retraso integer DEFAULT 0,
    nivel_severidad character varying(15) NOT NULL,
    estado_alerta character varying(15) DEFAULT 'ACTIVO'::character varying
);


ALTER TABLE evaluacion.alertas_encuestas OWNER TO postgres;

--
-- Name: encuesta_participants; Type: TABLE; Schema: evaluacion; Owner: postgres
--

CREATE TABLE evaluacion.encuesta_participants (
    encuesta_id integer NOT NULL,
    empleado_id integer NOT NULL,
    fecha_respuesta date,
    respondido boolean DEFAULT false
);


ALTER TABLE evaluacion.encuesta_participants OWNER TO postgres;

--
-- Name: encuestas; Type: TABLE; Schema: evaluacion; Owner: postgres
--

CREATE TABLE evaluacion.encuestas (
    encuesta_id integer NOT NULL,
    area_destino_id integer,
    nombre_encuesta character varying(255) NOT NULL,
    enlace_forms character varying(255) NOT NULL,
    total_empleados_notificados integer DEFAULT 0,
    enviado_por_id integer NOT NULL,
    fecha_envio date DEFAULT CURRENT_DATE,
    activo boolean DEFAULT true
);


ALTER TABLE evaluacion.encuestas OWNER TO postgres;

--
-- Name: encuestas_encuesta_id_seq; Type: SEQUENCE; Schema: evaluacion; Owner: postgres
--

ALTER TABLE evaluacion.encuestas ALTER COLUMN encuesta_id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME evaluacion.encuestas_encuesta_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: resultados_metricas; Type: TABLE; Schema: evaluacion; Owner: postgres
--

CREATE TABLE evaluacion.resultados_metricas (
    resultado_id integer NOT NULL,
    encuesta_id integer NOT NULL,
    area_id integer,
    total_empleados integer NOT NULL,
    total_respondidos integer NOT NULL,
    tasa_participacion numeric(5,2) NOT NULL,
    puntuacion_promedio numeric(5,2) NOT NULL,
    ultima_actualizacion timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE evaluacion.resultados_metricas OWNER TO postgres;

--
-- Name: resultados_metricas_resultado_id_seq; Type: SEQUENCE; Schema: evaluacion; Owner: postgres
--

ALTER TABLE evaluacion.resultados_metricas ALTER COLUMN resultado_id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME evaluacion.resultados_metricas_resultado_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: areas; Type: TABLE; Schema: organizacion; Owner: postgres
--

CREATE TABLE organizacion.areas (
    area_id integer NOT NULL,
    nombre character varying(100) NOT NULL,
    numero_interno integer NOT NULL,
    gerente_id integer,
    creado_en timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE organizacion.areas OWNER TO postgres;

--
-- Name: v_reporte_participacion_consolidado; Type: VIEW; Schema: evaluacion; Owner: postgres
--

CREATE VIEW evaluacion.v_reporte_participacion_consolidado AS
 SELECT a.nombre AS nombre_area,
    e.nombre_encuesta,
    e.fecha_envio,
    rm.total_empleados,
    rm.total_respondidos,
    (rm.tasa_participacion || '%'::text) AS porcentaje_asistencia,
        CASE
            WHEN (rm.tasa_participacion >= 80.00) THEN 'Óptimo'::text
            WHEN ((rm.tasa_participacion >= 50.00) AND (rm.tasa_participacion <= 79.99)) THEN 'Regular'::text
            ELSE 'Crítico'::text
        END AS estado_participacion
   FROM ((evaluacion.resultados_metricas rm
     JOIN evaluacion.encuestas e ON ((rm.encuesta_id = e.encuesta_id)))
     LEFT JOIN organizacion.areas a ON ((rm.area_id = a.area_id)));


ALTER VIEW evaluacion.v_reporte_participacion_consolidado OWNER TO postgres;

--
-- Name: areas_area_id_seq; Type: SEQUENCE; Schema: organizacion; Owner: postgres
--

ALTER TABLE organizacion.areas ALTER COLUMN area_id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME organizacion.areas_area_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: empleado_direcciones; Type: TABLE; Schema: organizacion; Owner: postgres
--

CREATE TABLE organizacion.empleado_direcciones (
    empleado_id integer NOT NULL,
    tipo_direccion_id integer NOT NULL,
    direccion character varying(255) NOT NULL,
    distrito character varying(100) NOT NULL,
    provincia character varying(100) NOT NULL,
    departamento character varying(100) NOT NULL
);


ALTER TABLE organizacion.empleado_direcciones OWNER TO postgres;

--
-- Name: empleados; Type: TABLE; Schema: organizacion; Owner: postgres
--

CREATE TABLE organizacion.empleados (
    empleado_id integer NOT NULL,
    dni character(8) NOT NULL,
    primer_nombre character varying(75) NOT NULL,
    apellido character varying(75) NOT NULL,
    correo_electronico character varying(150) NOT NULL,
    ocupacion character varying(100) NOT NULL,
    fecha_nacimiento date NOT NULL,
    genero character varying(25) NOT NULL,
    area_id integer,
    activo boolean DEFAULT true,
    creado_en timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE organizacion.empleados OWNER TO postgres;

--
-- Name: empleados_empleado_id_seq; Type: SEQUENCE; Schema: organizacion; Owner: postgres
--

ALTER TABLE organizacion.empleados ALTER COLUMN empleado_id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME organizacion.empleados_empleado_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: historial_sesiones; Type: TABLE; Schema: seguridad; Owner: postgres
--

CREATE TABLE seguridad.historial_sesiones (
    historial_id integer NOT NULL,
    usuario_id integer NOT NULL,
    fecha_hora timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    direccion_ip character varying(45) NOT NULL,
    dispositivo character varying(100) NOT NULL,
    estado_sesion character varying(20) NOT NULL
);


ALTER TABLE seguridad.historial_sesiones OWNER TO postgres;

--
-- Name: historial_sesiones_historial_id_seq; Type: SEQUENCE; Schema: seguridad; Owner: postgres
--

ALTER TABLE seguridad.historial_sesiones ALTER COLUMN historial_id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME seguridad.historial_sesiones_historial_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: usuarios; Type: TABLE; Schema: seguridad; Owner: postgres
--

CREATE TABLE seguridad.usuarios (
    usuario_id integer NOT NULL,
    username character varying(50) NOT NULL,
    password_hash character varying(255) NOT NULL,
    empleado_id integer NOT NULL,
    rol_id integer NOT NULL,
    ultimo_login timestamp without time zone,
    activo boolean DEFAULT true
);


ALTER TABLE seguridad.usuarios OWNER TO postgres;

--
-- Name: usuarios_usuario_id_seq; Type: SEQUENCE; Schema: seguridad; Owner: postgres
--

ALTER TABLE seguridad.usuarios ALTER COLUMN usuario_id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME seguridad.usuarios_usuario_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Data for Name: auditoria_empleados; Type: TABLE DATA; Schema: auditoria; Owner: postgres
--

INSERT INTO auditoria.auditoria_empleados OVERRIDING SYSTEM VALUE VALUES (1, 9, '75597118', 'UPDATE', '{"dni": "75597118", "activo": true, "genero": "Femenino", "area_id": 2, "apellido": "Huere", "creado_en": "2026-06-24T11:00:15.341913", "ocupacion": "Estudiante", "empleado_id": 9, "primer_nombre": "Manfred", "fecha_nacimiento": "2000-01-01", "correo_electronico": "manfred@gmail.com"}', '{"dni": "75597118", "activo": false, "genero": "Femenino", "area_id": 2, "apellido": "Huere", "creado_en": "2026-06-24T11:00:15.341913", "ocupacion": "Estudiante", "empleado_id": 9, "primer_nombre": "Manfred", "fecha_nacimiento": "2000-01-01", "correo_electronico": "manfred@gmail.com"}', '2026-06-24 11:04:48.165518', NULL);


--
-- Data for Name: alertas; Type: TABLE DATA; Schema: evaluacion; Owner: postgres
--



--
-- Data for Name: alertas_encuestas; Type: TABLE DATA; Schema: evaluacion; Owner: postgres
--



--
-- Data for Name: encuesta_participants; Type: TABLE DATA; Schema: evaluacion; Owner: postgres
--



--
-- Data for Name: encuestas; Type: TABLE DATA; Schema: evaluacion; Owner: postgres
--



--
-- Data for Name: resultados_metricas; Type: TABLE DATA; Schema: evaluacion; Owner: postgres
--



--
-- Data for Name: areas; Type: TABLE DATA; Schema: organizacion; Owner: postgres
--

INSERT INTO organizacion.areas OVERRIDING SYSTEM VALUE VALUES (3, 'Operaciones Clínicas', 103, NULL, '2026-06-23 23:43:52.022017');
INSERT INTO organizacion.areas OVERRIDING SYSTEM VALUE VALUES (1, 'Recursos Humanos', 101, 1, '2026-06-23 23:43:52.022017');
INSERT INTO organizacion.areas OVERRIDING SYSTEM VALUE VALUES (2, 'Tecnología de la Información', 102, 2, '2026-06-23 23:43:52.022017');


--
-- Data for Name: empleado_direcciones; Type: TABLE DATA; Schema: organizacion; Owner: postgres
--

INSERT INTO organizacion.empleado_direcciones VALUES (9, 1, 'Tel: 921052136', 'Lima', 'Lima', 'Lima');


--
-- Data for Name: empleados; Type: TABLE DATA; Schema: organizacion; Owner: postgres
--

INSERT INTO organizacion.empleados OVERRIDING SYSTEM VALUE VALUES (1, '71234567', 'Juan', 'Pérez', 'juan.perez@empresa.com', 'Analista de Clima', '1990-05-15', 'Masculino', 1, true, '2026-06-23 23:43:52.022017');
INSERT INTO organizacion.empleados OVERRIDING SYSTEM VALUE VALUES (2, '72345678', 'Ana', 'Gómez', 'ana.gomez@empresa.com', 'Lead Developer', '1988-11-23', 'Femenino', 2, true, '2026-06-23 23:43:52.022017');
INSERT INTO organizacion.empleados OVERRIDING SYSTEM VALUE VALUES (3, '73456789', 'Carlos', 'Mendoza', 'carlos.mendoza@empresa.com', 'Psicólogo Ocupacional', '1985-04-02', 'Masculino', 3, true, '2026-06-23 23:43:52.022017');
INSERT INTO organizacion.empleados OVERRIDING SYSTEM VALUE VALUES (4, '74567890', 'Sofía', 'Castro', 'sofia@mail.com', 'Recursos Humanos', '1993-04-12', 'Femenino', 1, true, '2026-06-24 08:27:04.278004');
INSERT INTO organizacion.empleados OVERRIDING SYSTEM VALUE VALUES (5, '75678901', 'Diego', 'López', 'diego@mail.com', 'Técnico', '1987-09-22', 'Masculino', 1, true, '2026-06-24 08:27:04.278004');
INSERT INTO organizacion.empleados OVERRIDING SYSTEM VALUE VALUES (6, '76789012', 'María', 'Ruiz', 'maria@mail.com', 'Ventas', '1995-11-05', 'Femenino', 1, true, '2026-06-24 08:27:04.278004');
INSERT INTO organizacion.empleados OVERRIDING SYSTEM VALUE VALUES (7, '77890123', 'Alejandro', 'Ortega', 'alejandro@mail.com', 'IT', '1991-07-18', 'Masculino', 1, true, '2026-06-24 08:27:04.278004');
INSERT INTO organizacion.empleados OVERRIDING SYSTEM VALUE VALUES (8, '78901234', 'Claudia', 'Vargas', 'claudia@mail.com', 'Gerente', '1982-02-28', 'Femenino', 1, true, '2026-06-24 08:27:04.278004');
INSERT INTO organizacion.empleados OVERRIDING SYSTEM VALUE VALUES (9, '75597118', 'Manfred', 'Huere', 'manfred@gmail.com', 'Estudiante', '2000-01-01', 'Femenino', 2, false, '2026-06-24 11:00:15.341913');


--
-- Data for Name: historial_sesiones; Type: TABLE DATA; Schema: seguridad; Owner: postgres
--



--
-- Data for Name: usuarios; Type: TABLE DATA; Schema: seguridad; Owner: postgres
--

INSERT INTO seguridad.usuarios OVERRIDING SYSTEM VALUE VALUES (1, 'jperez', '$2b$12$K39pX8g...', 1, 1, NULL, true);
INSERT INTO seguridad.usuarios OVERRIDING SYSTEM VALUE VALUES (2, 'agomez', '$2b$12$M19lY2f...', 2, 2, NULL, true);
INSERT INTO seguridad.usuarios OVERRIDING SYSTEM VALUE VALUES (3, 'mhuere', '$2b$10$tyy.rNBZ6Gzft3ZuYJSd6u1UlbLEPL890ThEOwmeHEWIqk4Nm2pyu', 9, 2, NULL, true);


--
-- Name: auditoria_empleados_auditoria_id_seq; Type: SEQUENCE SET; Schema: auditoria; Owner: postgres
--

SELECT pg_catalog.setval('auditoria.auditoria_empleados_auditoria_id_seq', 1, true);


--
-- Name: alertas_alerta_id_seq; Type: SEQUENCE SET; Schema: evaluacion; Owner: postgres
--

SELECT pg_catalog.setval('evaluacion.alertas_alerta_id_seq', 1, false);


--
-- Name: encuestas_encuesta_id_seq; Type: SEQUENCE SET; Schema: evaluacion; Owner: postgres
--

SELECT pg_catalog.setval('evaluacion.encuestas_encuesta_id_seq', 6, true);


--
-- Name: resultados_metricas_resultado_id_seq; Type: SEQUENCE SET; Schema: evaluacion; Owner: postgres
--

SELECT pg_catalog.setval('evaluacion.resultados_metricas_resultado_id_seq', 1, false);


--
-- Name: areas_area_id_seq; Type: SEQUENCE SET; Schema: organizacion; Owner: postgres
--

SELECT pg_catalog.setval('organizacion.areas_area_id_seq', 3, true);


--
-- Name: empleados_empleado_id_seq; Type: SEQUENCE SET; Schema: organizacion; Owner: postgres
--

SELECT pg_catalog.setval('organizacion.empleados_empleado_id_seq', 9, true);


--
-- Name: historial_sesiones_historial_id_seq; Type: SEQUENCE SET; Schema: seguridad; Owner: postgres
--

SELECT pg_catalog.setval('seguridad.historial_sesiones_historial_id_seq', 1, false);


--
-- Name: usuarios_usuario_id_seq; Type: SEQUENCE SET; Schema: seguridad; Owner: postgres
--

SELECT pg_catalog.setval('seguridad.usuarios_usuario_id_seq', 3, true);


--
-- Name: auditoria_empleados pk_auditoria_empleados; Type: CONSTRAINT; Schema: auditoria; Owner: postgres
--

ALTER TABLE ONLY auditoria.auditoria_empleados
    ADD CONSTRAINT pk_auditoria_empleados PRIMARY KEY (auditoria_id);


--
-- Name: alertas pk_alertas; Type: CONSTRAINT; Schema: evaluacion; Owner: postgres
--

ALTER TABLE ONLY evaluacion.alertas
    ADD CONSTRAINT pk_alertas PRIMARY KEY (alerta_id);


--
-- Name: alertas_encuestas pk_alertas_encuestas; Type: CONSTRAINT; Schema: evaluacion; Owner: postgres
--

ALTER TABLE ONLY evaluacion.alertas_encuestas
    ADD CONSTRAINT pk_alertas_encuestas PRIMARY KEY (alerta_id, encuesta_id);


--
-- Name: encuesta_participants pk_encuesta_participantes; Type: CONSTRAINT; Schema: evaluacion; Owner: postgres
--

ALTER TABLE ONLY evaluacion.encuesta_participants
    ADD CONSTRAINT pk_encuesta_participantes PRIMARY KEY (encuesta_id, empleado_id);


--
-- Name: encuestas pk_encuestas; Type: CONSTRAINT; Schema: evaluacion; Owner: postgres
--

ALTER TABLE ONLY evaluacion.encuestas
    ADD CONSTRAINT pk_encuestas PRIMARY KEY (encuesta_id);


--
-- Name: resultados_metricas pk_resultados_metricas; Type: CONSTRAINT; Schema: evaluacion; Owner: postgres
--

ALTER TABLE ONLY evaluacion.resultados_metricas
    ADD CONSTRAINT pk_resultados_metricas PRIMARY KEY (resultado_id);


--
-- Name: areas pk_areas; Type: CONSTRAINT; Schema: organizacion; Owner: postgres
--

ALTER TABLE ONLY organizacion.areas
    ADD CONSTRAINT pk_areas PRIMARY KEY (area_id);


--
-- Name: empleado_direcciones pk_empleado_direcciones; Type: CONSTRAINT; Schema: organizacion; Owner: postgres
--

ALTER TABLE ONLY organizacion.empleado_direcciones
    ADD CONSTRAINT pk_empleado_direcciones PRIMARY KEY (empleado_id, tipo_direccion_id);


--
-- Name: empleados pk_empleados; Type: CONSTRAINT; Schema: organizacion; Owner: postgres
--

ALTER TABLE ONLY organizacion.empleados
    ADD CONSTRAINT pk_empleados PRIMARY KEY (empleado_id);


--
-- Name: areas uk_areas_nombre; Type: CONSTRAINT; Schema: organizacion; Owner: postgres
--

ALTER TABLE ONLY organizacion.areas
    ADD CONSTRAINT uk_areas_nombre UNIQUE (nombre);


--
-- Name: areas uk_areas_numero; Type: CONSTRAINT; Schema: organizacion; Owner: postgres
--

ALTER TABLE ONLY organizacion.areas
    ADD CONSTRAINT uk_areas_numero UNIQUE (numero_interno);


--
-- Name: empleados uk_empleados_correo; Type: CONSTRAINT; Schema: organizacion; Owner: postgres
--

ALTER TABLE ONLY organizacion.empleados
    ADD CONSTRAINT uk_empleados_correo UNIQUE (correo_electronico);


--
-- Name: empleados uk_empleados_dni; Type: CONSTRAINT; Schema: organizacion; Owner: postgres
--

ALTER TABLE ONLY organizacion.empleados
    ADD CONSTRAINT uk_empleados_dni UNIQUE (dni);


--
-- Name: historial_sesiones pk_historial_sesiones; Type: CONSTRAINT; Schema: seguridad; Owner: postgres
--

ALTER TABLE ONLY seguridad.historial_sesiones
    ADD CONSTRAINT pk_historial_sesiones PRIMARY KEY (historial_id);


--
-- Name: usuarios pk_usuarios; Type: CONSTRAINT; Schema: seguridad; Owner: postgres
--

ALTER TABLE ONLY seguridad.usuarios
    ADD CONSTRAINT pk_usuarios PRIMARY KEY (usuario_id);


--
-- Name: usuarios uk_usuarios_empleado; Type: CONSTRAINT; Schema: seguridad; Owner: postgres
--

ALTER TABLE ONLY seguridad.usuarios
    ADD CONSTRAINT uk_usuarios_empleado UNIQUE (empleado_id);


--
-- Name: usuarios uk_usuarios_username; Type: CONSTRAINT; Schema: seguridad; Owner: postgres
--

ALTER TABLE ONLY seguridad.usuarios
    ADD CONSTRAINT uk_usuarios_username UNIQUE (username);


--
-- Name: idx_encuestas_fecha; Type: INDEX; Schema: evaluacion; Owner: postgres
--

CREATE INDEX idx_encuestas_fecha ON evaluacion.encuestas USING btree (fecha_envio);


--
-- Name: idx_participantes_estado; Type: INDEX; Schema: evaluacion; Owner: postgres
--

CREATE INDEX idx_participantes_estado ON evaluacion.encuesta_participants USING btree (respondido) WHERE (respondido = false);


--
-- Name: idx_empleados_area; Type: INDEX; Schema: organizacion; Owner: postgres
--

CREATE INDEX idx_empleados_area ON organizacion.empleados USING btree (area_id);


--
-- Name: empleados trg_auditoria_empleados; Type: TRIGGER; Schema: organizacion; Owner: postgres
--

CREATE TRIGGER trg_auditoria_empleados AFTER DELETE OR UPDATE ON organizacion.empleados FOR EACH ROW EXECUTE FUNCTION auditoria.trg_auditar_empleados_fn();


--
-- Name: alertas_encuestas fk_ae_alertas; Type: FK CONSTRAINT; Schema: evaluacion; Owner: postgres
--

ALTER TABLE ONLY evaluacion.alertas_encuestas
    ADD CONSTRAINT fk_ae_alertas FOREIGN KEY (alerta_id) REFERENCES evaluacion.alertas(alerta_id) ON DELETE CASCADE;


--
-- Name: alertas_encuestas fk_ae_encuestas; Type: FK CONSTRAINT; Schema: evaluacion; Owner: postgres
--

ALTER TABLE ONLY evaluacion.alertas_encuestas
    ADD CONSTRAINT fk_ae_encuestas FOREIGN KEY (encuesta_id) REFERENCES evaluacion.encuestas(encuesta_id) ON DELETE CASCADE;


--
-- Name: alertas fk_alertas_areas; Type: FK CONSTRAINT; Schema: evaluacion; Owner: postgres
--

ALTER TABLE ONLY evaluacion.alertas
    ADD CONSTRAINT fk_alertas_areas FOREIGN KEY (area_afectada_id) REFERENCES organizacion.areas(area_id) ON DELETE SET NULL;


--
-- Name: encuestas fk_encuestas_areas; Type: FK CONSTRAINT; Schema: evaluacion; Owner: postgres
--

ALTER TABLE ONLY evaluacion.encuestas
    ADD CONSTRAINT fk_encuestas_areas FOREIGN KEY (area_destino_id) REFERENCES organizacion.areas(area_id) ON DELETE SET NULL;


--
-- Name: encuestas fk_encuestas_empleados; Type: FK CONSTRAINT; Schema: evaluacion; Owner: postgres
--

ALTER TABLE ONLY evaluacion.encuestas
    ADD CONSTRAINT fk_encuestas_empleados FOREIGN KEY (enviado_por_id) REFERENCES organizacion.empleados(empleado_id) ON DELETE RESTRICT;


--
-- Name: encuesta_participants fk_participantes_empleados; Type: FK CONSTRAINT; Schema: evaluacion; Owner: postgres
--

ALTER TABLE ONLY evaluacion.encuesta_participants
    ADD CONSTRAINT fk_participantes_empleados FOREIGN KEY (empleado_id) REFERENCES organizacion.empleados(empleado_id) ON DELETE CASCADE;


--
-- Name: encuesta_participants fk_participantes_encuestas; Type: FK CONSTRAINT; Schema: evaluacion; Owner: postgres
--

ALTER TABLE ONLY evaluacion.encuesta_participants
    ADD CONSTRAINT fk_participantes_encuestas FOREIGN KEY (encuesta_id) REFERENCES evaluacion.encuestas(encuesta_id) ON DELETE CASCADE;


--
-- Name: resultados_metricas fk_rm_areas; Type: FK CONSTRAINT; Schema: evaluacion; Owner: postgres
--

ALTER TABLE ONLY evaluacion.resultados_metricas
    ADD CONSTRAINT fk_rm_areas FOREIGN KEY (area_id) REFERENCES organizacion.areas(area_id) ON DELETE SET NULL;


--
-- Name: resultados_metricas fk_rm_encuestas; Type: FK CONSTRAINT; Schema: evaluacion; Owner: postgres
--

ALTER TABLE ONLY evaluacion.resultados_metricas
    ADD CONSTRAINT fk_rm_encuestas FOREIGN KEY (encuesta_id) REFERENCES evaluacion.encuestas(encuesta_id) ON DELETE CASCADE;


--
-- Name: areas fk_areas_empleado_gerente; Type: FK CONSTRAINT; Schema: organizacion; Owner: postgres
--

ALTER TABLE ONLY organizacion.areas
    ADD CONSTRAINT fk_areas_empleado_gerente FOREIGN KEY (gerente_id) REFERENCES organizacion.empleados(empleado_id) ON DELETE SET NULL;


--
-- Name: empleado_direcciones fk_direcciones_empleados; Type: FK CONSTRAINT; Schema: organizacion; Owner: postgres
--

ALTER TABLE ONLY organizacion.empleado_direcciones
    ADD CONSTRAINT fk_direcciones_empleados FOREIGN KEY (empleado_id) REFERENCES organizacion.empleados(empleado_id) ON DELETE CASCADE;


--
-- Name: empleados fk_empleados_areas; Type: FK CONSTRAINT; Schema: organizacion; Owner: postgres
--

ALTER TABLE ONLY organizacion.empleados
    ADD CONSTRAINT fk_empleados_areas FOREIGN KEY (area_id) REFERENCES organizacion.areas(area_id) ON DELETE SET NULL;


--
-- Name: historial_sesiones fk_historial_usuarios; Type: FK CONSTRAINT; Schema: seguridad; Owner: postgres
--

ALTER TABLE ONLY seguridad.historial_sesiones
    ADD CONSTRAINT fk_historial_usuarios FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(usuario_id) ON DELETE CASCADE;


--
-- Name: usuarios fk_usuarios_empleados; Type: FK CONSTRAINT; Schema: seguridad; Owner: postgres
--

ALTER TABLE ONLY seguridad.usuarios
    ADD CONSTRAINT fk_usuarios_empleados FOREIGN KEY (empleado_id) REFERENCES organizacion.empleados(empleado_id) ON DELETE CASCADE;


--
-- PostgreSQL database dump complete
--

\unrestrict 2iIeHfSWJ2EsrPlqdGSlqpdZQULMCzpsQLrK1cur3e3p9rfg9I26OWYsazbVGNK

