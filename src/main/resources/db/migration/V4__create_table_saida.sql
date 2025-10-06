CREATE TABLE saidas (
                        id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                        data DATE,
                        funcionario_id BIGINT,
                        produto_id BIGINT,
                        quantidade INT,
                        motivo VARCHAR(255),
                        CONSTRAINT fk_saida_funcionario FOREIGN KEY (funcionario_id) REFERENCES funcionarios(id),
                        CONSTRAINT fk_saida_produto FOREIGN KEY (produto_id) REFERENCES produtos(id)
);
