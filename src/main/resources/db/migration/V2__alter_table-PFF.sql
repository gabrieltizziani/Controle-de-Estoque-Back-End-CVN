-- Tabela produtos
ALTER TABLE produtos
    CHANGE nomeProduto nome_produto VARCHAR(255),
    CHANGE precoProduto preco_produto NUMERIC(10, 2);

-- Tabela funcionarios
ALTER TABLE funcionarios
    CHANGE nomeFuncionario nome_funcionario VARCHAR(255);

-- Tabela fornecedores
ALTER TABLE fornecedores
    CHANGE nomeFornecedor nome_fornecedor VARCHAR(255);
