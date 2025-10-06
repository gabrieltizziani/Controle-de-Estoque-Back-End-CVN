package controle.estoque.CEE.controller;

import controle.estoque.CEE.domain.funcionario.*;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("funcionarios")
public class FuncionarioController {
    @Autowired
    private FuncionarioRepository funcionarioRepository;

    @PostMapping
    @Transactional
    public ResponseEntity cadastrarFuncionario (@RequestBody @Valid DadosCadastroFuncionario dadosCadastroFuncionario, UriComponentsBuilder uriComponentsBuilder){
        var funcionarios =  new Funcionario(dadosCadastroFuncionario);
        funcionarioRepository.save(funcionarios);
        var uri = uriComponentsBuilder.path("/funcionarios/{id}").buildAndExpand(funcionarios.getId()).toUri();
        return ResponseEntity.created(uri).body(new DadosDetalhamentoFuncionario(funcionarios));
    }

    @GetMapping
    public ResponseEntity <Page<DadosListagemFuncionario>> listarFuncionario(@PageableDefault(sort = {"nomeFuncionario"}) Pageable pageable){
        var page = funcionarioRepository.findAll(pageable).map(DadosListagemFuncionario::new);
        return ResponseEntity.ok(page);
    }

    @PutMapping
    @Transactional
    public ResponseEntity atualizarFuncionario(@RequestBody @Valid DadosAtualizarFuncionario dadosAtualizarFuncionario){
        var funcionario = funcionarioRepository.getReferenceById(dadosAtualizarFuncionario.id());
        funcionario.atualizarFuncionario(dadosAtualizarFuncionario);
        return ResponseEntity.ok(new DadosDetalhamentoFuncionario(funcionario));
    }

    @DeleteMapping("{id}")
    @Transactional
    public ResponseEntity excluirFuncionario(@PathVariable Long id){
        funcionarioRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/pesquisar")
    public List<DadosPesquisaFuncionario> pesquisarFuncionario(@RequestParam String nomeFuncionario) {
        return funcionarioRepository.findByNomeFuncionarioContainingIgnoreCase(nomeFuncionario)
                .stream()
                .map(DadosPesquisaFuncionario::new)
                .toList();
    }

    @GetMapping("/quantidade")
    public Long getQuantidadeFuncionarios() {
        return funcionarioRepository.count(); // método pronto do JpaRepository
    }

}
