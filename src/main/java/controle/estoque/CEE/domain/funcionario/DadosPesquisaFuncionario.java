package controle.estoque.CEE.domain.funcionario;

public record DadosPesquisaFuncionario(Long id, String nomeFuncionario, String telefone, String cargo) {
    public DadosPesquisaFuncionario(Funcionario funcionario) {
        this(funcionario.getId(), funcionario.getNomeFuncionario(), funcionario.getTelefone(), funcionario.getCargo());
    }

}
