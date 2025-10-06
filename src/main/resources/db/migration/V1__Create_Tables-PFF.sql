-- Criação da tabela de produtos
CREATE TABLE produtos (
                          id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                          nomeProduto VARCHAR(255) NOT NULL,
                          precoProduto NUMERIC(10, 2) NOT NULL,
                          categoria VARCHAR(255)
);

-- Criação da tabela de funcionários
CREATE TABLE funcionarios (
                              id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                              nomeFuncionario VARCHAR(255) NOT NULL,
                              telefone VARCHAR(20),
                              cargo VARCHAR(100) NOT NULL
);

-- Criação da tabela de fornecedores
CREATE TABLE fornecedores (
                              id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                              nomeFornecedor VARCHAR(255) NOT NULL,
                              cnpj VARCHAR(18),
                              telefone VARCHAR(20),
                              gmail VARCHAR(255)
);
