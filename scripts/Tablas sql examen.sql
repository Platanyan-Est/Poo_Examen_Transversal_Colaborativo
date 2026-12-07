DROP TABLE cliente CASCADE CONSTRAINTS;
DROP TABLE equipo_gamer CASCADE CONSTRAINTS;
DROP TABLE consola CASCADE CONSTRAINTS;
DROP TABLE periferico CASCADE CONSTRAINTS;
DROP TABLE videojuego_fisico CASCADE CONSTRAINTS;



CREATE TABLE cliente (
    rut             VARCHAR2(12)  NOT NULL,
    nombre_completo VARCHAR2(120) NOT NULL,
    contacto        VARCHAR2(120) NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut),
    CONSTRAINT ck_cliente_nombre CHECK (LENGTH(TRIM(nombre_completo)) > 0),
    CONSTRAINT ck_cliente_contacto CHECK (LENGTH(TRIM(contacto)) > 0)
);

CREATE TABLE equipo_gamer (
    codigo_orden         VARCHAR2(10)  NOT NULL,
    tipo_equipo          VARCHAR2(20)  NOT NULL,
    marca                VARCHAR2(30)  NOT NULL,
    modelo               VARCHAR2(80)  NOT NULL,
    precio_base_revision NUMBER(10) NOT NULL,
    estado               VARCHAR2(25)  DEFAULT 'Ingresado' NOT NULL,
    costo_estimado       NUMBER(10) NOT NULL,
    rut_cliente          VARCHAR2(12)  NOT NULL,
    CONSTRAINT pk_equipo_gamer PRIMARY KEY (codigo_orden),
    CONSTRAINT fk_equipo_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
    CONSTRAINT ck_equipo_codigo_formato CHECK (REGEXP_LIKE(codigo_orden, '^GF-(CO|PE|VJ)-[0-9]{4}$')),
    CONSTRAINT ck_equipo_prefijo_tipo CHECK (
        (tipo_equipo = 'Consola'          AND SUBSTR(codigo_orden, 4, 2) = 'CO') OR
        (tipo_equipo = 'Periferico'       AND SUBSTR(codigo_orden, 4, 2) = 'PE') OR
        (tipo_equipo = 'VideojuegoFisico' AND SUBSTR(codigo_orden, 4, 2) = 'VJ')
    ),
    CONSTRAINT ck_equipo_marca CHECK (
        marca IN ('Sony', 'Microsoft', 'Nintendo', 'Logitech', 'Razer', 'Asus', 'Otro')
    ),
    CONSTRAINT ck_equipo_precio_base CHECK (precio_base_revision BETWEEN 5000 AND 150000),
    CONSTRAINT ck_equipo_estado CHECK (
        estado IN ('Ingresado', 'En diagnóstico', 'Listo para retiro', 'Entregado')
    )
);

CREATE TABLE consola (
    codigo_orden        VARCHAR2(10) NOT NULL,
    tipo_almacenamiento VARCHAR2(25) NOT NULL,
    capacidad_gb        NUMBER(4) NOT NULL,
    CONSTRAINT pk_consola PRIMARY KEY (codigo_orden),
    CONSTRAINT fk_consola_equipo FOREIGN KEY (codigo_orden)
        REFERENCES equipo_gamer (codigo_orden) ON DELETE CASCADE,
    CONSTRAINT ck_consola_almacenamiento CHECK (
        tipo_almacenamiento IN ('Lector de discos', 'Solo digital', 'Híbrida')
    ),
    CONSTRAINT ck_consola_capacidad CHECK (capacidad_gb BETWEEN 32 AND 4096)
);

CREATE TABLE periferico (
    codigo_orden  VARCHAR2(10) NOT NULL,
    categoria     VARCHAR2(25) NOT NULL,
    tipo_conexion VARCHAR2(20) NOT NULL,
    CONSTRAINT pk_periferico PRIMARY KEY (codigo_orden),
    CONSTRAINT fk_periferico_equipo FOREIGN KEY (codigo_orden)
        REFERENCES equipo_gamer (codigo_orden) ON DELETE CASCADE,
    CONSTRAINT ck_periferico_categoria CHECK (
        categoria IN ('Control / Mando', 'Audífonos', 'Teclado', 'Mouse')
    ),
    CONSTRAINT ck_periferico_conexion CHECK (tipo_conexion IN ('Cableado', 'Inalámbrico'))
);

CREATE TABLE videojuego_fisico (
    codigo_orden     VARCHAR2(10) NOT NULL,
    plataforma       VARCHAR2(20) NOT NULL,
    anio_lanzamiento NUMBER(4) NOT NULL,
    CONSTRAINT pk_videojuego PRIMARY KEY (codigo_orden),
    CONSTRAINT fk_videojuego_equipo FOREIGN KEY (codigo_orden)
        REFERENCES equipo_gamer (codigo_orden) ON DELETE CASCADE,
    CONSTRAINT ck_videojuego_plataforma CHECK (plataforma IN ('PlayStation', 'Xbox', 'Nintendo')),
    CONSTRAINT ck_videojuego_anio CHECK (anio_lanzamiento BETWEEN 1985 AND 2026)
);

COMMIT;