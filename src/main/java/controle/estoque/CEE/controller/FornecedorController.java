package controle.estoque.CEE.controller;

import controle.estoque.CEE.domain.fornecedor.*;

import controle.estoque.CEE.domain.funcionario.DadosPesquisaFuncionario;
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
@RequestMapping("fornecedores")
public class FornecedorController {
    @Autowired
    private FornecedorRepository fornecedorRepository;

    @PostMapping
    @Transactional
    public ResponseEntity cadastrarFornecedor (@RequestBody @Valid DadosCadastroFornecedor dadosFornecedor, UriComponentsBuilder uriComponentsBuilder){
        var fornecedores = new Fornecedor(dadosFornecedor);
        fornecedorRepository.save(fornecedores);

        var uri = uriComponentsBuilder.path("/fornecedores/{id}").buildAndExpand(fornecedores.getId()).toUri();

        return ResponseEntity.created(uri).body(new DadosDetalhamentoFornecedor(fornecedores));
    }

    @GetMapping
    public ResponseEntity <Page<DadosListagemFornecedor>> listarFornecedor(@PageableDefault(sort = {"nomeFornecedor"}) Pageable pageable){
        var page = fornecedorRepository.findAll(pageable).map(DadosListagemFornecedor::new);
        return ResponseEntity.ok(page);
    }

    @PutMapping
    @Transactional
    public ResponseEntity atualizarFornecedor(@RequestBody @Valid DadosAtualizarFornecedor dadosAtualizarFornecedor){
        var fornecedor = fornecedorRepository.getReferenceById(dadosAtualizarFornecedor.id());
        fornecedor.atualizarInformacao(dadosAtualizarFornecedor);
        return ResponseEntity.ok(new DadosDetalhamentoFornecedor(fornecedor));

    }

    @DeleteMapping("{id}")
    @Transactional
    public ResponseEntity excluirFornecedor(@PathVariable Long id){
        fornecedorRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/pesquisar")
    public List<DadosPesquisaFornecedor> pesquisarFornecedor(@RequestParam String nomeFornecedor) {
        return fornecedorRepository.findByNomeFornecedorContainingIgnoreCase(nomeFornecedor)
                .stream()
                .map(DadosPesquisaFornecedor::new)
                .toList();
    }


    @GetMapping("/quantidade")
    public Long getQuantidadeFornecedor() {
        return fornecedorRepository.count();
    }


}