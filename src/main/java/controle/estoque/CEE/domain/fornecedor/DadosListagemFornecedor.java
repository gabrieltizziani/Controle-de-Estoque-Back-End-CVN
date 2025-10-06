package controle.estoque.CEE.domain.fornecedor;

public record DadosListagemFornecedor(Long id,String nomeFornecedor,String cnpj,String telefone,String gmail) {
    public DadosListagemFornecedor (Fornecedor fornecedor){
        this(fornecedor.getId(), fornecedor.getNomeFornecedor(), fornecedor.getCnpj(), fornecedor.getTelefone(), fornecedor.getGmail());
    }
}
