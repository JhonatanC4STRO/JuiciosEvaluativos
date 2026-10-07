ALTER TABLE IF EXISTS aprendices
    ADD COLUMN IF NOT EXISTS estado VARCHAR(50) NOT NULL DEFAULT 'SIN ESTADO';

ALTER TABLE IF EXISTS juicios_evaluativos
    ADD COLUMN IF NOT EXISTS funcionario_registro VARCHAR(220);

CREATE INDEX IF NOT EXISTS idx_juicios_funcionario_registro
    ON juicios_evaluativos (funcionario_registro);

CREATE TABLE IF NOT EXISTS actividad_resultado (
    actividad_id BIGINT NOT NULL,
    resultado_aprendizaje_id BIGINT NOT NULL,
    PRIMARY KEY (actividad_id, resultado_aprendizaje_id)
);

CREATE INDEX IF NOT EXISTS idx_actividad_resultado_resultado
    ON actividad_resultado (resultado_aprendizaje_id);
