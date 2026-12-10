-- ==========================================
-- Esquema Completo de Base de Datos SQLite
-- Proyecto: Fauna - Grupo 3
-- ==========================================

PRAGMA foreign_keys = ON;

-- ------------------------------------------
-- 1. TABLAS PRINCIPALES
-- ------------------------------------------

-- Entidades de Pau
CREATE TABLE IF NOT EXISTS animales (
                                        id_animal INTEGER PRIMARY KEY AUTOINCREMENT,
                                        nombre TEXT NOT NULL,
                                        origen TEXT NOT NULL,
                                        esperanza_vida INTEGER NOT NULL,
                                        peso_medio REAL NOT NULL,
                                        foto TEXT
);

CREATE TABLE IF NOT EXISTS comidas (
                                       id_comida INTEGER PRIMARY KEY AUTOINCREMENT,
                                       nombre TEXT NOT NULL,
                                       descripcion TEXT NOT NULL,
                                       cantidad_unidades INTEGER NOT NULL,
                                       precio_unidad REAL NOT NULL,
                                       foto TEXT
);

-- Entidades de Jonathan
CREATE TABLE IF NOT EXISTS habitats (
                                        id_habitat INTEGER PRIMARY KEY AUTOINCREMENT,
                                        nombre TEXT NOT NULL,
                                        clima TEXT NOT NULL,
                                        altitud_media INTEGER NOT NULL,
                                        temperatura_media REAL NOT NULL,
                                        foto TEXT
);

CREATE TABLE IF NOT EXISTS vegetacion (
                                          id_vegetacion INTEGER PRIMARY KEY AUTOINCREMENT,
                                          nombre TEXT NOT NULL,
                                          tipo TEXT NOT NULL,
                                          altura_media INTEGER NOT NULL,
                                          cobertura_media REAL NOT NULL,
                                          foto TEXT
);

-- Entidades de Izan
CREATE TABLE IF NOT EXISTS cuidadores (
                                          id_cuidador INTEGER PRIMARY KEY AUTOINCREMENT,
                                          nombre TEXT NOT NULL,
                                          especialidad TEXT NOT NULL,
                                          experiencia INTEGER NOT NULL,
                                          tarifa REAL NOT NULL,
                                          foto TEXT
);

CREATE TABLE IF NOT EXISTS herramientas (
                                            id_herramienta INTEGER PRIMARY KEY AUTOINCREMENT,
                                            nombre TEXT NOT NULL,
                                            tipo TEXT NOT NULL,
                                            horas_Disponibles INTEGER NOT NULL,
                                            precio REAL NOT NULL,
                                            foto TEXT
);

-- ------------------------------------------
-- 2. TABLAS INTERMEDIAS (Con dato de relación)
-- ------------------------------------------

-- Tablas intermedias de Pau
CREATE TABLE IF NOT EXISTS animales_comidas (
                                                id_animal INTEGER NOT NULL,
                                                id_comida INTEGER NOT NULL,
                                                cantidad_diaria REAL NOT NULL,      -- Dato de relación (ej. kg o raciones al día)
                                                PRIMARY KEY (id_animal, id_comida),
    FOREIGN KEY (id_animal) REFERENCES animales(id_animal) ON DELETE CASCADE,
    FOREIGN KEY (id_comida) REFERENCES comidas(id_comida) ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS animales_habitats (
                                                 id_animal INTEGER NOT NULL,
                                                 id_habitat INTEGER NOT NULL,
                                                 fecha_ingreso TEXT NOT NULL,        -- Dato de relación (ej. '2026-12-10')
                                                 PRIMARY KEY (id_animal, id_habitat),
    FOREIGN KEY (id_animal) REFERENCES animales(id_animal) ON DELETE CASCADE,
    FOREIGN KEY (id_habitat) REFERENCES habitats(id_habitat) ON DELETE CASCADE
    );

-- Tablas intermedias de Jonathan
CREATE TABLE IF NOT EXISTS habitats_vegetacion (
                                                   id_habitat INTEGER NOT NULL,
                                                   id_vegetacion INTEGER NOT NULL,
                                                   porcentaje_presencia REAL NOT NULL, -- Dato de relación (ej. 45.5 % del hábitat)
                                                   PRIMARY KEY (id_habitat, id_vegetacion),
    FOREIGN KEY (id_habitat) REFERENCES habitats(id_habitat) ON DELETE CASCADE,
    FOREIGN KEY (id_vegetacion) REFERENCES vegetacion(id_vegetacion) ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS habitats_cuidadores (
                                                   id_habitat INTEGER NOT NULL,
                                                   id_cuidador INTEGER NOT NULL,
                                                   turno TEXT NOT NULL,                -- Dato de relación (ej. 'Mañana', 'Tarde', 'Noche')
                                                   PRIMARY KEY (id_habitat, id_cuidador),
    FOREIGN KEY (id_habitat) REFERENCES habitats(id_habitat) ON DELETE CASCADE,
    FOREIGN KEY (id_cuidador) REFERENCES cuidadores(id_cuidador) ON DELETE CASCADE
    );

-- Tablas intermedias de Izan
CREATE TABLE IF NOT EXISTS cuidadores_herramientas (
                                                       id_cuidador INTEGER NOT NULL,
                                                       id_herramienta INTEGER NOT NULL,
                                                       horas_asignadas INTEGER NOT NULL,   -- Dato de relación (ej. horas de uso asignadas)
                                                       PRIMARY KEY (id_cuidador, id_herramienta),
    FOREIGN KEY (id_cuidador) REFERENCES cuidadores(id_cuidador) ON DELETE CASCADE,
    FOREIGN KEY (id_herramienta) REFERENCES herramientas(id_herramienta) ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS cuidadores_animales (
                                                   id_cuidador INTEGER NOT NULL,
                                                   id_animal INTEGER NOT NULL,
                                                   tipo_cuidado TEXT NOT NULL,         -- Dato de relación (ej. 'Alimentación', 'Revisión médica', 'Limpieza')
                                                   PRIMARY KEY (id_cuidador, id_animal),
    FOREIGN KEY (id_cuidador) REFERENCES cuidadores(id_cuidador) ON DELETE CASCADE,
    FOREIGN KEY (id_animal) REFERENCES animales(id_animal) ON DELETE CASCADE
    );