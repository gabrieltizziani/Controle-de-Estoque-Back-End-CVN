package controle.estoque.CEE.controller;

import controle.estoque.CEE.domain.fornecedor.*;

import controle.estoque.CEE.domain.funcionario.DadosPesquisaFuncionario;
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
@RequestMapping("fornecedores")
public class FornecedorController {
    @Autowired
    private FornecedorRepository fornecedorRepository;

    @PostMapping
    @Transactional
    public ResponseEntity<?> cadastrarFornecedor(@RequestBody @Valid DadosCadastroFornecedor dados,
                                                 UriComponentsBuilder uriComponentsBuilder) {
        if (fornecedorRepository.existsByNomeFornecedorIgnoreCase(dados.nomeFornecedor())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ErroResponse("erro", "Já existe um fornecedor com este nome.", null));
        }

        var fornecedor = new Fornecedor(dados);
        fornecedorRepository.save(fornecedor);

        var uri = uriComponentsBuilder.path("/fornecedores/{id}")
                .buildAndExpand(fornecedor.getId()).toUri();

        return ResponseEntity.created(uri).body(new DadosDetalhamentoFornecedor(fornecedor));
    }

    @GetMapping
    public ResponseEntity<Page<DadosListagemFornecedor>> listarFornecedor(
            @PageableDefault(sort = {"nomeFornecedor"}) Pageable pageable) {

        var page = fornecedorRepository.findAll(pageable)
                .map(DadosListagemFornecedor::new);
        return ResponseEntity.ok(page);
    }


    @PutMapping
    @Transactional
    public ResponseEntity<?> atualizarFornecedor(@RequestBody @Valid DadosAtualizarFornecedor dados) {
        if (!fornecedorRepository.existsById(dados.id())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErroResponse("erro", "Fornecedor não encontrado para atualização.", null));
        }

        var fornecedor = fornecedorRepository.getReferenceById(dados.id());

        if (dados.nomeFornecedor() != null &&
                fornecedorRepository.existsByNomeFornecedorIgnoreCase(dados.nomeFornecedor()) &&
                !fornecedor.getNomeFornecedor().equalsIgnoreCase(dados.nomeFornecedor())) {

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ErroResponse("erro", "Já existe um fornecedor com este nome.", null));
        }

        fornecedor.atualizarInformacao(dados);

        return ResponseEntity.ok(new DadosDetalhamentoFornecedor(fornecedor));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> excluirFornecedor(@PathVariable Long id) {
        if (!fornecedorRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErroResponse("erro", "Fornecedor não encontrado para exclusão.", null));
        }

        fornecedorRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/pesquisar")
    public ResponseEntity<?> pesquisarFornecedor(@RequestParam String nomeFornecedor) {
        List<DadosPesquisaFornecedor> fornecedores = fornecedorRepository
                .findByNomeFornecedorContainingIgnoreCase(nomeFornecedor)
                .stream()
                .map(DadosPesquisaFornecedor::new)
                .toList();

        if (fornecedores.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Nenhum fornecedor encontrado com o nome: " + nomeFornecedor);
        }

        return ResponseEntity.ok(fornecedores);
    }

    @GetMapping("/quantidade")
    public Long getQuantidadeFornecedor() {
        return fornecedorRepository.count();
    }


}