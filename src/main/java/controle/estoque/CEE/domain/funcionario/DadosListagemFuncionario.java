package controle.estoque.CEE.domain.funcionario;

public record DadosListagemFuncionario( Long id,String nomeFuncionario, String telefone, String cargo) {

    public DadosListagemFuncionario (Funcionario funcionario){
        this(funcionario.getId(), funcionario.getNomeFuncionario(), funcionario.getTelefone(), funcionario.getCargo());
    }
}
