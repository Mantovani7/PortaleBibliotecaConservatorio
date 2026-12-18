CREATE INDEX IF NOT EXISTS idx_documento_tipologia  ON documento(tipologia_id);
CREATE INDEX IF NOT EXISTS idx_documento_categoria  ON documento(categoria_id);
CREATE INDEX IF NOT EXISTS idx_documento_editore    ON documento(editore_id);
CREATE INDEX IF NOT EXISTS idx_contributo_documento ON contributo(documento_id);
CREATE INDEX IF NOT EXISTS idx_contributo_persona   ON contributo(persona_id);
CREATE INDEX IF NOT EXISTS idx_copia_documento      ON copia(documento_id);

CREATE INDEX IF NOT EXISTS idx_doc_tag_tag ON documento_tag(tag_id);
CREATE INDEX IF NOT EXISTS idx_doc_sh_sh   ON documento_sh(sh_id);

CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE INDEX IF NOT EXISTS idx_documento_titolo_trgm ON documento USING gin (titolo gin_trgm_ops);
CREATE INDEX IF NOT EXISTS idx_persona_cognome_trgm  ON persona   USING gin (cognome gin_trgm_ops);
CREATE INDEX IF NOT EXISTS idx_persona_nome_trgm     ON persona   USING gin (nome gin_trgm_ops);
CREATE INDEX IF NOT EXISTS idx_editore_nome_trgm     ON editore   USING gin (nome gin_trgm_ops);
CREATE INDEX IF NOT EXISTS idx_tag_nome_trgm         ON tag       USING gin (nome gin_trgm_ops);
CREATE INDEX IF NOT EXISTS idx_sh_intestazione_trgm  ON sh        USING gin (intestazione gin_trgm_ops);
CREATE INDEX IF NOT EXISTS idx_categoria_nome_trgm   ON categoria USING gin (nome gin_trgm_ops);

CREATE INDEX IF NOT EXISTS idx_documento_isbn_norm
  ON documento (regexp_replace(coalesce(isbn, ''), '[^0-9Xx]', '', 'g'));


CREATE INDEX IF NOT EXISTS idx_documento_titolo ON documento(titolo);

ANALYZE;
