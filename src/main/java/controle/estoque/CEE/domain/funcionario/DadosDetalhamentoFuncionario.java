package controle.estoque.CEE.domain.funcionario;

public record DadosDetalhamentoFuncionario(Long id, String nomeFuncionario, String telefone, String cargo) {
    public DadosDetalhamentoFuncionario (Funcionario funcionario){
        this(funcionario.getId(), funcionario.getNomeFuncionario(), funcionario.getTelefone(), funcionario.getCargo());
    }
}
