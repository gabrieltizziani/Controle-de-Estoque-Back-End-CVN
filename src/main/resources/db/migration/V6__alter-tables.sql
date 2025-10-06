ALTER TABLE produtos
    ADD quantidadeMinimaProduto FLOAT NOT NULL;

ALTER TABLE entradas
    MODIFY quantidade FLOAT NOT NULL;

ALTER TABLE saidas
    MODIFY quantidade FLOAT NOT NULL;
