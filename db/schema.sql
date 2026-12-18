--
-- PostgreSQL database dump
--

\restrict e2mcEiEJGG1oSeS1VHeG1EeV41Tdv2KQddiUbp1eS4IHLdQwCeMmD8lxrJgK4Rz

-- Dumped from database version 18.6
-- Dumped by pg_dump version 18.3 (Homebrew)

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
-- Name: public; Type: SCHEMA; Schema: -; Owner: -
--

CREATE SCHEMA public;


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: categoria; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.categoria (
    id bigint NOT NULL,
    nome text NOT NULL
);


--
-- Name: categoria_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.categoria_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: categoria_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.categoria_id_seq OWNED BY public.categoria.id;


--
-- Name: citta; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.citta (
    id bigint NOT NULL,
    nome text NOT NULL,
    CONSTRAINT citta_maiuscolo_check CHECK ((nome = upper(nome)))
);


--
-- Name: citta_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.citta_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: citta_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.citta_id_seq OWNED BY public.citta.id;


--
-- Name: contributo; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.contributo (
    documento_id bigint NOT NULL,
    persona_id bigint NOT NULL,
    ruolo text NOT NULL
);


--
-- Name: copia; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.copia (
    id bigint NOT NULL,
    collocazione text NOT NULL,
    disponibile boolean DEFAULT true NOT NULL,
    documento_id bigint NOT NULL
);


--
-- Name: copia_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.copia_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: copia_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.copia_id_seq OWNED BY public.copia.id;


--
-- Name: documento; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.documento (
    id bigint NOT NULL,
    titolo text NOT NULL,
    anno smallint,
    isbn text,
    n_pagine integer,
    link_catalogo text,
    abstract text,
    lingua text NOT NULL,
    categoria_id bigint NOT NULL,
    editore_id bigint,
    livello smallint,
    ebp_booleano boolean,
    note text,
    tipologia_id bigint NOT NULL,
    indice text,
    livello_vecchio text,
    ebp smallint,
    ebp_vecchio text,
    CONSTRAINT documento_ebp_check CHECK (((ebp IS NULL) OR (ebp = ANY (ARRAY[1, 2, 3])))),
    CONSTRAINT documento_livello_check CHECK (((livello IS NULL) OR (livello = ANY (ARRAY[1, 2, 3, 4]))))
);


--
-- Name: documento_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.documento_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: documento_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.documento_id_seq OWNED BY public.documento.id;


--
-- Name: documento_sh; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.documento_sh (
    documento_id bigint NOT NULL,
    sh_id bigint NOT NULL
);


--
-- Name: documento_tag; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.documento_tag (
    documento_id bigint NOT NULL,
    tag_id bigint NOT NULL
);


--
-- Name: editore; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.editore (
    id bigint NOT NULL,
    nome text NOT NULL,
    citta text
);


--
-- Name: editore_citta; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.editore_citta (
    editore_id bigint NOT NULL,
    citta_id bigint NOT NULL
);


--
-- Name: editore_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.editore_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: editore_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.editore_id_seq OWNED BY public.editore.id;


--
-- Name: lingua; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.lingua (
    nome text NOT NULL
);


--
-- Name: log_accesso; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.log_accesso (
    id bigint NOT NULL,
    data timestamp with time zone DEFAULT now() NOT NULL,
    utente_id bigint,
    tipo smallint DEFAULT 0 NOT NULL,
    CONSTRAINT log_accesso_tipo_check CHECK ((tipo = ANY (ARRAY[0, 1, 2])))
);


--
-- Name: log_accesso_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.log_accesso_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: log_accesso_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.log_accesso_id_seq OWNED BY public.log_accesso.id;


--
-- Name: log_modifica; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.log_modifica (
    id bigint NOT NULL,
    data timestamp with time zone DEFAULT now() NOT NULL,
    utente_id bigint NOT NULL,
    documento_id bigint,
    azione text NOT NULL,
    oggetto text NOT NULL,
    testo text NOT NULL,
    CONSTRAINT log_modifica_azione_check CHECK ((azione = ANY (ARRAY['Inserimento'::text, 'Modifica'::text, 'Eliminazione'::text])))
);


--
-- Name: log_modifica_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.log_modifica_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: log_modifica_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.log_modifica_id_seq OWNED BY public.log_modifica.id;


--
-- Name: persona; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.persona (
    id bigint NOT NULL,
    matricola text,
    nome text,
    cognome text NOT NULL
);


--
-- Name: persona_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.persona_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: persona_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.persona_id_seq OWNED BY public.persona.id;


--
-- Name: sh; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.sh (
    id bigint NOT NULL,
    intestazione text NOT NULL
);


--
-- Name: sh_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.sh_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: sh_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.sh_id_seq OWNED BY public.sh.id;


--
-- Name: tag; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tag (
    id bigint NOT NULL,
    nome text NOT NULL
);


--
-- Name: tag_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.tag_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: tag_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.tag_id_seq OWNED BY public.tag.id;


--
-- Name: tipologia; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tipologia (
    id bigint NOT NULL,
    nome text NOT NULL
);


--
-- Name: tipologia_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.tipologia_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: tipologia_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.tipologia_id_seq OWNED BY public.tipologia.id;


--
-- Name: utente; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.utente (
    id bigint NOT NULL,
    "user" text NOT NULL,
    password text NOT NULL,
    persona_id bigint,
    ruolo smallint DEFAULT 0 NOT NULL,
    new boolean DEFAULT true NOT NULL,
    CONSTRAINT utente_ruolo_check CHECK ((ruolo = ANY (ARRAY[0, 1])))
);


--
-- Name: utente_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.utente_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: utente_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.utente_id_seq OWNED BY public.utente.id;


--
-- Name: categoria id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.categoria ALTER COLUMN id SET DEFAULT nextval('public.categoria_id_seq'::regclass);


--
-- Name: citta id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.citta ALTER COLUMN id SET DEFAULT nextval('public.citta_id_seq'::regclass);


--
-- Name: copia id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.copia ALTER COLUMN id SET DEFAULT nextval('public.copia_id_seq'::regclass);


--
-- Name: documento id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.documento ALTER COLUMN id SET DEFAULT nextval('public.documento_id_seq'::regclass);


--
-- Name: editore id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.editore ALTER COLUMN id SET DEFAULT nextval('public.editore_id_seq'::regclass);


--
-- Name: log_accesso id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.log_accesso ALTER COLUMN id SET DEFAULT nextval('public.log_accesso_id_seq'::regclass);


--
-- Name: log_modifica id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.log_modifica ALTER COLUMN id SET DEFAULT nextval('public.log_modifica_id_seq'::regclass);


--
-- Name: persona id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.persona ALTER COLUMN id SET DEFAULT nextval('public.persona_id_seq'::regclass);


--
-- Name: sh id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sh ALTER COLUMN id SET DEFAULT nextval('public.sh_id_seq'::regclass);


--
-- Name: tag id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tag ALTER COLUMN id SET DEFAULT nextval('public.tag_id_seq'::regclass);


--
-- Name: tipologia id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tipologia ALTER COLUMN id SET DEFAULT nextval('public.tipologia_id_seq'::regclass);


--
-- Name: utente id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.utente ALTER COLUMN id SET DEFAULT nextval('public.utente_id_seq'::regclass);


--
-- Name: categoria categoria_nome_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.categoria
    ADD CONSTRAINT categoria_nome_key UNIQUE (nome);


--
-- Name: categoria categoria_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.categoria
    ADD CONSTRAINT categoria_pkey PRIMARY KEY (id);


--
-- Name: citta citta_nome_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.citta
    ADD CONSTRAINT citta_nome_key UNIQUE (nome);


--
-- Name: citta citta_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.citta
    ADD CONSTRAINT citta_pkey PRIMARY KEY (id);


--
-- Name: contributo contributo_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.contributo
    ADD CONSTRAINT contributo_pkey PRIMARY KEY (documento_id, persona_id, ruolo);


--
-- Name: contributo contributo_ruolo_check; Type: CHECK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE public.contributo
    ADD CONSTRAINT contributo_ruolo_check CHECK ((ruolo = ANY (ARRAY['Autore'::text, 'Curatore'::text, 'Relatore'::text, 'Tesista'::text]))) NOT VALID;


--
-- Name: copia copia_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.copia
    ADD CONSTRAINT copia_pkey PRIMARY KEY (id);


--
-- Name: documento documento_isbn_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.documento
    ADD CONSTRAINT documento_isbn_key UNIQUE (isbn);


--
-- Name: documento documento_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.documento
    ADD CONSTRAINT documento_pkey PRIMARY KEY (id);


--
-- Name: documento_sh documento_sh_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.documento_sh
    ADD CONSTRAINT documento_sh_pkey PRIMARY KEY (documento_id, sh_id);


--
-- Name: documento_tag documento_tag_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.documento_tag
    ADD CONSTRAINT documento_tag_pkey PRIMARY KEY (documento_id, tag_id);


--
-- Name: editore_citta editore_citta_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.editore_citta
    ADD CONSTRAINT editore_citta_pkey PRIMARY KEY (editore_id, citta_id);


--
-- Name: editore editore_nome_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.editore
    ADD CONSTRAINT editore_nome_key UNIQUE (nome);


--
-- Name: editore editore_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.editore
    ADD CONSTRAINT editore_pkey PRIMARY KEY (id);


--
-- Name: lingua lingua_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.lingua
    ADD CONSTRAINT lingua_pkey PRIMARY KEY (nome);


--
-- Name: log_accesso log_accesso_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.log_accesso
    ADD CONSTRAINT log_accesso_pkey PRIMARY KEY (id);


--
-- Name: log_modifica log_modifica_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.log_modifica
    ADD CONSTRAINT log_modifica_pkey PRIMARY KEY (id);


--
-- Name: persona persona_matricola_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.persona
    ADD CONSTRAINT persona_matricola_key UNIQUE (matricola);


--
-- Name: persona persona_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.persona
    ADD CONSTRAINT persona_pkey PRIMARY KEY (id);


--
-- Name: sh sh_intestazione_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sh
    ADD CONSTRAINT sh_intestazione_key UNIQUE (intestazione);


--
-- Name: sh sh_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sh
    ADD CONSTRAINT sh_pkey PRIMARY KEY (id);


--
-- Name: tag tag_nome_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tag
    ADD CONSTRAINT tag_nome_key UNIQUE (nome);


--
-- Name: tag tag_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tag
    ADD CONSTRAINT tag_pkey PRIMARY KEY (id);


--
-- Name: tipologia tipologia_nome_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tipologia
    ADD CONSTRAINT tipologia_nome_key UNIQUE (nome);


--
-- Name: tipologia tipologia_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tipologia
    ADD CONSTRAINT tipologia_pkey PRIMARY KEY (id);


--
-- Name: utente utente_persona_id_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.utente
    ADD CONSTRAINT utente_persona_id_key UNIQUE (persona_id);


--
-- Name: utente utente_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.utente
    ADD CONSTRAINT utente_pkey PRIMARY KEY (id);


--
-- Name: utente utente_user_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.utente
    ADD CONSTRAINT utente_user_key UNIQUE ("user");


--
-- Name: idx_categoria_nome_trgm; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_categoria_nome_trgm ON public.categoria USING gin (nome public.gin_trgm_ops);


--
-- Name: idx_contributo_documento; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_contributo_documento ON public.contributo USING btree (documento_id);


--
-- Name: idx_contributo_persona; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_contributo_persona ON public.contributo USING btree (persona_id);


--
-- Name: idx_copia_documento; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_copia_documento ON public.copia USING btree (documento_id);


--
-- Name: idx_doc_sh_sh; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_doc_sh_sh ON public.documento_sh USING btree (sh_id);


--
-- Name: idx_doc_tag_tag; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_doc_tag_tag ON public.documento_tag USING btree (tag_id);


--
-- Name: idx_documento_anno_asc; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_documento_anno_asc ON public.documento USING btree (anno, titolo, id);


--
-- Name: idx_documento_anno_desc; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_documento_anno_desc ON public.documento USING btree (anno DESC NULLS LAST, titolo, id);


--
-- Name: idx_documento_categoria; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_documento_categoria ON public.documento USING btree (categoria_id);


--
-- Name: idx_documento_editore; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_documento_editore ON public.documento USING btree (editore_id);


--
-- Name: idx_documento_isbn_norm; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_documento_isbn_norm ON public.documento USING btree (regexp_replace(COALESCE(isbn, ''::text), '[^0-9Xx]'::text, ''::text, 'g'::text));


--
-- Name: idx_documento_tipologia; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_documento_tipologia ON public.documento USING btree (tipologia_id);


--
-- Name: idx_documento_titolo; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_documento_titolo ON public.documento USING btree (titolo);


--
-- Name: idx_documento_titolo_trgm; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_documento_titolo_trgm ON public.documento USING gin (titolo public.gin_trgm_ops);


--
-- Name: idx_editore_citta_citta; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_editore_citta_citta ON public.editore_citta USING btree (citta_id);


--
-- Name: idx_editore_nome_trgm; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_editore_nome_trgm ON public.editore USING gin (nome public.gin_trgm_ops);


--
-- Name: idx_log_accesso_utente; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_log_accesso_utente ON public.log_accesso USING btree (utente_id);


--
-- Name: idx_log_modifica_data; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_log_modifica_data ON public.log_modifica USING btree (data DESC);


--
-- Name: idx_log_modifica_documento; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_log_modifica_documento ON public.log_modifica USING btree (documento_id);


--
-- Name: idx_log_modifica_utente; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_log_modifica_utente ON public.log_modifica USING btree (utente_id);


--
-- Name: idx_persona_cognome_trgm; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_persona_cognome_trgm ON public.persona USING gin (cognome public.gin_trgm_ops);


--
-- Name: idx_persona_nome_trgm; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_persona_nome_trgm ON public.persona USING gin (nome public.gin_trgm_ops);


--
-- Name: idx_sh_intestazione_trgm; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_sh_intestazione_trgm ON public.sh USING gin (intestazione public.gin_trgm_ops);


--
-- Name: idx_tag_nome_trgm; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_tag_nome_trgm ON public.tag USING gin (nome public.gin_trgm_ops);


--
-- Name: idx_utente_persona; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_utente_persona ON public.utente USING btree (persona_id);


--
-- Name: contributo contributo_documento_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.contributo
    ADD CONSTRAINT contributo_documento_id_fkey FOREIGN KEY (documento_id) REFERENCES public.documento(id) ON DELETE CASCADE;


--
-- Name: contributo contributo_persona_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.contributo
    ADD CONSTRAINT contributo_persona_id_fkey FOREIGN KEY (persona_id) REFERENCES public.persona(id);


--
-- Name: copia copia_documento_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.copia
    ADD CONSTRAINT copia_documento_id_fkey FOREIGN KEY (documento_id) REFERENCES public.documento(id) ON DELETE CASCADE;


--
-- Name: documento documento_categoria_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.documento
    ADD CONSTRAINT documento_categoria_id_fkey FOREIGN KEY (categoria_id) REFERENCES public.categoria(id);


--
-- Name: documento documento_editore_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.documento
    ADD CONSTRAINT documento_editore_id_fkey FOREIGN KEY (editore_id) REFERENCES public.editore(id);


--
-- Name: documento documento_lingua_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.documento
    ADD CONSTRAINT documento_lingua_fkey FOREIGN KEY (lingua) REFERENCES public.lingua(nome);


--
-- Name: documento_sh documento_sh_documento_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.documento_sh
    ADD CONSTRAINT documento_sh_documento_id_fkey FOREIGN KEY (documento_id) REFERENCES public.documento(id) ON DELETE CASCADE;


--
-- Name: documento_sh documento_sh_sh_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.documento_sh
    ADD CONSTRAINT documento_sh_sh_id_fkey FOREIGN KEY (sh_id) REFERENCES public.sh(id) ON DELETE CASCADE;


--
-- Name: documento_tag documento_tag_documento_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.documento_tag
    ADD CONSTRAINT documento_tag_documento_id_fkey FOREIGN KEY (documento_id) REFERENCES public.documento(id) ON DELETE CASCADE;


--
-- Name: documento_tag documento_tag_tag_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.documento_tag
    ADD CONSTRAINT documento_tag_tag_id_fkey FOREIGN KEY (tag_id) REFERENCES public.tag(id) ON DELETE CASCADE;


--
-- Name: documento documento_tipologia_fk; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.documento
    ADD CONSTRAINT documento_tipologia_fk FOREIGN KEY (tipologia_id) REFERENCES public.tipologia(id);


--
-- Name: editore_citta editore_citta_citta_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.editore_citta
    ADD CONSTRAINT editore_citta_citta_id_fkey FOREIGN KEY (citta_id) REFERENCES public.citta(id);


--
-- Name: editore_citta editore_citta_editore_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.editore_citta
    ADD CONSTRAINT editore_citta_editore_id_fkey FOREIGN KEY (editore_id) REFERENCES public.editore(id) ON DELETE CASCADE;


--
-- Name: log_accesso log_accesso_utente_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.log_accesso
    ADD CONSTRAINT log_accesso_utente_id_fkey FOREIGN KEY (utente_id) REFERENCES public.utente(id);


--
-- Name: log_modifica log_modifica_utente_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.log_modifica
    ADD CONSTRAINT log_modifica_utente_id_fkey FOREIGN KEY (utente_id) REFERENCES public.utente(id);


--
-- Name: utente utente_persona_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.utente
    ADD CONSTRAINT utente_persona_id_fkey FOREIGN KEY (persona_id) REFERENCES public.persona(id);


--
-- PostgreSQL database dump complete
--

\unrestrict e2mcEiEJGG1oSeS1VHeG1EeV41Tdv2KQddiUbp1eS4IHLdQwCeMmD8lxrJgK4Rz

