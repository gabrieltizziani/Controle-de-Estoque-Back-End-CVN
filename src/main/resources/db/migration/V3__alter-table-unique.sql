-- Garantindo que o nome do produto seja único
ALTER TABLE produtos
    ADD CONSTRAINT unique_nome_produto UNIQUE (nome_produto);

-- Garantindo que o nome do funcionário seja único
ALTER TABLE funcionarios
    ADD CONSTRAINT unique_nome_funcionario UNIQUE (nome_funcionario);

-- Garantindo que o nome do fornecedor seja único
ALTER TABLE fornecedores
    ADD CONSTRAINT unique_nome_fornecedor UNIQUE (nome_fornecedor);
