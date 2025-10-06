package controle.estoque.CEE.domain.fornecedor;

public record DadosDetalhamentoFornecedor(Long id, String nomeFornecedor, String cnpj, String telefone, String gmail) {
    public DadosDetalhamentoFornecedor ( Fornecedor fornecedor){
        this(fornecedor.getId(), fornecedor.getNomeFornecedor(), fornecedor.getCnpj(), fornecedor.getTelefone(), fornecedor.getGmail());
    }
}
