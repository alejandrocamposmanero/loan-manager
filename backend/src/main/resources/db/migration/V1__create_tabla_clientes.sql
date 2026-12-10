CREATE TABLE tclientes (
    id UUID PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    primer_apellido VARCHAR(100) NOT NULL,
    segundo_apellido VARCHAR(100),
    fecha_nacimiento DATE NOT NULL,
    tipo_documento VARCHAR(5) NOT NULL,
    numero_documento VARCHAR(20) NOT NULL,
    email VARCHAR(255) NOT NULL,
    telefono VARCHAR(30),
    estado VARCHAR(20) NOT NULL,
    fecha_creacion TIMESTAMP WITH TIME ZONE NOT NULL,
    fecha_actualizacion TIMESTAMP WITH TIME ZONE NOT NULL,
    version BIGINT NOT NULL
);

ALTER TABLE tclientes
ADD CONSTRAINT uk_tclientes_documento 
UNIQUE (tipo_documento, numero_documento);

ALTER TABLE tclientes
ADD CONSTRAINT chk_tclientes_tipo_documento
CHECK (tipo_documento IN ('DNI', 'NIE', 'PASAPORTE'));

ALTER TABLE tclientes
ADD CONSTRAINT chk_tclientes_estado
CHECK (estado IN ('ACTIVO', 'INACTIVO'));