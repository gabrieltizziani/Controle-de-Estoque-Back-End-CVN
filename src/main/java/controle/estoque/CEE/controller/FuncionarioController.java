package controle.estoque.CEE.controller;

import controle.estoque.CEE.domain.funcionario.*;

import controle.estoque.CEE.infra.exception.ErroResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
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
    public ResponseEntity<?> cadastrarFuncionario(@RequestBody @Valid DadosCadastroFuncionario dados,
                                                  UriComponentsBuilder uriComponentsBuilder) {
        if (funcionarioRepository.existsByNomeFuncionarioIgnoreCase(dados.nomeFuncionario())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ErroResponse("erro", "Já existe um funcionário com este nome.", null));
        }

        var funcionario = new Funcionario(dados);
        funcionarioRepository.save(funcionario);

        var uri = uriComponentsBuilder.path("/funcionarios/{id}")
                .buildAndExpand(funcionario.getId()).toUri();

        return ResponseEntity.created(uri).body(new DadosDetalhamentoFuncionario(funcionario));
    }

    @GetMapping
    public ResponseEntity<Page<DadosListagemFuncionario>> listarFuncionario(
            @PageableDefault(sort = {"nomeFuncionario"}) Pageable pageable) {

        var page = funcionarioRepository.findAll(pageable).map(DadosListagemFuncionario::new);
        return ResponseEntity.ok(page);
    }

    @PutMapping
    @Transactional
    public ResponseEntity<?> atualizarFuncionario(@RequestBody @Valid DadosAtualizarFuncionario dados) {

        if (!funcionarioRepository.existsById(dados.id())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErroResponse("erro", "Funcionário não encontrado para atualização.", null));
        }

        var funcionario = funcionarioRepository.getReferenceById(dados.id());

        if (dados.nomeFuncionario() != null &&
                funcionarioRepository.existsByNomeFuncionarioIgnoreCase(dados.nomeFuncionario()) &&
                !funcionario.getNomeFuncionario().equalsIgnoreCase(dados.nomeFuncionario())) {

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ErroResponse("erro", "Já existe um funcionário com este nome.", null));
        }

        funcionario.atualizarFuncionario(dados);

        return ResponseEntity.ok(new DadosDetalhamentoFuncionario(funcionario));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> excluirFuncionario(@PathVariable Long id) {
        if (!funcionarioRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErroResponse("erro", "Funcionário não encontrado para exclusão.", null));
        }

        funcionarioRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/pesquisar")
    public ResponseEntity<?> pesquisarFuncionario(@RequestParam String nomeFuncionario) {
        List<DadosPesquisaFuncionario> funcionarios = funcionarioRepository
                .findByNomeFuncionarioContainingIgnoreCase(nomeFuncionario)
                .stream()
                .map(DadosPesquisaFuncionario::new)
                .toList();

        if (funcionarios.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Nenhum funcionário encontrado com o nome: " + nomeFuncionario);
        }

        return ResponseEntity.ok(funcionarios);
    }

    @GetMapping("/quantidade")
    public Long getQuantidadeFuncionarios() {
        return funcionarioRepository.count();
    }

}
