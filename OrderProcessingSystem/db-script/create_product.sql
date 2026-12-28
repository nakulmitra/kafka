-- Table: tutorial.products

-- DROP TABLE IF EXISTS tutorial.products;

CREATE TABLE IF NOT EXISTS tutorial.products
(
    product_id bigint NOT NULL,
    product_name character varying(255) COLLATE pg_catalog."default",
    available_quantity integer,
    CONSTRAINT products_pkey PRIMARY KEY (product_id)
)

TABLESPACE pg_default;

ALTER TABLE IF EXISTS tutorial.products
    OWNER to postgres;

GRANT ALL ON TABLE tutorial.products TO postgres;