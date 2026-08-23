ALTER TABLE IF EXISTS aprendices
    ADD COLUMN IF NOT EXISTS estado VARCHAR(50) NOT NULL DEFAULT 'SIN ESTADO';

ALTER TABLE IF EXISTS juicios_evaluativos
    ADD COLUMN IF NOT EXISTS funcionario_registro VARCHAR(220);

CREATE INDEX IF NOT EXISTS idx_juicios_funcionario_registro
    ON juicios_evaluativos (funcionario_registro);
