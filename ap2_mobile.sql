CREATE DATABASE IF NOT EXISTS ap2_mobile
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE ap2_mobile;

CREATE TABLE IF NOT EXISTS avaliacao (
  id BIGINT NOT NULL AUTO_INCREMENT,
  nome VARCHAR(255) NOT NULL,
  idade INT NOT NULL,
  objetivo VARCHAR(255) NOT NULL,
  nivel_atividade VARCHAR(255) NOT NULL,
  tempo_disponivel INT NOT NULL,
  treina_em_casa BIT NOT NULL,
  peso DECIMAL(10,2),
  altura DECIMAL(10,2),
  frequencia_semanal INT,
  restricoes TEXT,
  interesses VARCHAR(255) NOT NULL,
  resultado VARCHAR(255),
  recomendacao VARCHAR(2000),
  treino TEXT,
  treino_automatico TEXT,
  nome_treino VARCHAR(255),
  dia_semana VARCHAR(255),
  divisao_semanal VARCHAR(255),
  grupo_muscular VARCHAR(255),
  exercicios TEXT,
  series VARCHAR(255),
  repeticoes VARCHAR(255),
  descanso VARCHAR(255),
  observacoes TEXT,
  treino_personalizado BIT DEFAULT b'0',
  status_treino VARCHAR(255),
  data_criacao DATETIME,
  data_atualizacao DATETIME,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

ALTER TABLE avaliacao
  MODIFY COLUMN recomendacao VARCHAR(2000);

ALTER TABLE avaliacao
  MODIFY COLUMN treino TEXT;

ALTER TABLE avaliacao
  MODIFY COLUMN exercicios TEXT;

ALTER TABLE avaliacao
  MODIFY COLUMN observacoes TEXT;

DROP PROCEDURE IF EXISTS add_column_if_missing;

DELIMITER //

CREATE PROCEDURE add_column_if_missing(
  IN column_name_param VARCHAR(64),
  IN column_definition_param VARCHAR(255)
)
BEGIN
  IF NOT EXISTS (
    SELECT 1
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = 'ap2_mobile'
      AND TABLE_NAME = 'avaliacao'
      AND COLUMN_NAME = column_name_param
  ) THEN
    SET @add_column_sql = CONCAT('ALTER TABLE avaliacao ADD COLUMN ', column_definition_param);
    PREPARE add_column_stmt FROM @add_column_sql;
    EXECUTE add_column_stmt;
    DEALLOCATE PREPARE add_column_stmt;
  END IF;
END//

DELIMITER ;

CALL add_column_if_missing('peso', 'peso DECIMAL(10,2)');
CALL add_column_if_missing('altura', 'altura DECIMAL(10,2)');
CALL add_column_if_missing('frequencia_semanal', 'frequencia_semanal INT');
CALL add_column_if_missing('restricoes', 'restricoes TEXT');
CALL add_column_if_missing('treino', 'treino TEXT');
CALL add_column_if_missing('treino_automatico', 'treino_automatico TEXT');
CALL add_column_if_missing('nome_treino', 'nome_treino VARCHAR(255)');
CALL add_column_if_missing('dia_semana', 'dia_semana VARCHAR(255)');
CALL add_column_if_missing('divisao_semanal', 'divisao_semanal VARCHAR(255)');
CALL add_column_if_missing('grupo_muscular', 'grupo_muscular VARCHAR(255)');
CALL add_column_if_missing('exercicios', 'exercicios TEXT');
CALL add_column_if_missing('series', 'series VARCHAR(255)');
CALL add_column_if_missing('repeticoes', 'repeticoes VARCHAR(255)');
CALL add_column_if_missing('descanso', 'descanso VARCHAR(255)');
CALL add_column_if_missing('observacoes', 'observacoes TEXT');
CALL add_column_if_missing('treino_personalizado', 'treino_personalizado BIT DEFAULT b''0''');
CALL add_column_if_missing('status_treino', 'status_treino VARCHAR(255)');
CALL add_column_if_missing('data_criacao', 'data_criacao DATETIME');
CALL add_column_if_missing('data_atualizacao', 'data_atualizacao DATETIME');

DROP PROCEDURE add_column_if_missing;

INSERT INTO avaliacao (
  nome,
  idade,
  objetivo,
  nivel_atividade,
  tempo_disponivel,
  treina_em_casa,
  peso,
  altura,
  frequencia_semanal,
  restricoes,
  interesses,
  resultado,
  recomendacao,
  treino,
  treino_automatico,
  nome_treino,
  dia_semana,
  divisao_semanal,
  grupo_muscular,
  exercicios,
  series,
  repeticoes,
  descanso,
  observacoes,
  treino_personalizado,
  status_treino,
  data_criacao,
  data_atualizacao
) VALUES (
  'Breno',
  22,
  'Condicionamento',
  'Intermediário',
  40,
  b'1',
  78.50,
  1.76,
  3,
  'Sem restrições informadas',
  'Força, Cardio',
  'Plano equilibrado',
  'Objetivo: Condicionamento. Foco em Força, Cardio. Sugestão: treinar em casa por 40 minutos, 3 vezes por semana, com progressão gradual.',
  'Nome do treino: Treino de Condicionamento - Plano equilibrado
Dia da semana: Segunda-feira, quarta-feira e sexta-feira
Divisão semanal: 3 treinos por semana, alternando esforço e recuperação.
Grupo muscular: Cardiorrespiratório e core
Exercícios: Corrida parada, burpee adaptado, afundo, escalador e prancha lateral.
Séries: 3 blocos de 6 minutos
Repetições: Ritmo moderado a forte
Descanso: 45s
Observações: Foque em constância, postura correta e controle da respiração.',
  'Nome do treino: Treino de Condicionamento - Plano equilibrado
Dia da semana: Segunda-feira, quarta-feira e sexta-feira
Divisão semanal: 3 treinos por semana, alternando esforço e recuperação.
Grupo muscular: Cardiorrespiratório e core
Exercícios: Corrida parada, burpee adaptado, afundo, escalador e prancha lateral.
Séries: 3 blocos de 6 minutos
Repetições: Ritmo moderado a forte
Descanso: 45s
Observações: Foque em constância, postura correta e controle da respiração.',
  'Treino de Condicionamento - Plano equilibrado',
  'Segunda-feira, quarta-feira e sexta-feira',
  '3 treinos por semana, alternando esforço e recuperação.',
  'Cardiorrespiratório e core',
  'Corrida parada, burpee adaptado, afundo, escalador e prancha lateral.',
  '3 blocos de 6 minutos',
  'Ritmo moderado a forte',
  '45s',
  'Foque em constância, postura correta e controle da respiração.',
  b'0',
  'Gerado automaticamente',
  NOW(),
  NOW()
);
