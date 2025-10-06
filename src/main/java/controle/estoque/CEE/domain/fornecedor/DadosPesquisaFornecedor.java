package controle.estoque.CEE.domain.fornecedor;

import controle.estoque.CEE.domain.funcionario.Funcionario;

public record DadosPesquisaFornecedor(Long id, String nomeFornecedor, String cnpj, String telefone, String gmail) {
    public DadosPesquisaFornecedor(Fornecedor fornecedor) {
        this(fornecedor.getId(), fornecedor.getNomeFornecedor(), fornecedor.getCnpj(), fornecedor.getTelefone(), fornecedor.getGmail());
    }

}
