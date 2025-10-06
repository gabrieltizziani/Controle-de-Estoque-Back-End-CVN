-- Tabela de Entradas
CREATE TABLE entradas (
                          id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                          data_entrada DATE NOT NULL,
                          quantidade INT NOT NULL,
                          tipo_produto VARCHAR(255) NOT NULL,
                          nota_fiscal VARCHAR(255),
                          valor_total DECIMAL(10, 2),
                          produto_id BIGINT,
                          fornecedor_id BIGINT,
                          FOREIGN KEY (produto_id) REFERENCES produtos(id),
                          FOREIGN KEY (fornecedor_id) REFERENCES fornecedores(id)
);
