package controle.estoque.CEE.controller;

import controle.estoque.CEE.domain.entrada.*;

import controle.estoque.CEE.domain.fornecedor.Fornecedor;
import controle.estoque.CEE.domain.fornecedor.FornecedorRepository;
import controle.estoque.CEE.domain.produto.Produto;
import controle.estoque.CEE.domain.produto.ProdutoRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/entradas")
public class EntradaController {

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private FornecedorRepository fornecedorRepository;

    @Autowired
    private EntradaRepository entradaRepository;

    @PostMapping
    @Transactional
    public String registrarEntrada(@RequestBody DadosCadastroEntrada dados) {
        Optional<Produto> produtoOpt = produtoRepository.findByNomeProduto(dados.nomeProduto());
        Optional<Fornecedor> fornecedorOpt = fornecedorRepository.findByNomeFornecedor(dados.nomeFornecedor());

        if (produtoOpt.isEmpty()) {
            return "Produto com nome '" + dados.nomeProduto() + "' não encontrado.";
        }

        if (fornecedorOpt.isEmpty()) {
            return "Fornecedor com nome '" + dados.nomeFornecedor() + "' não encontrado.";
        }

        Entrada entrada = new Entrada(
                dados.dataEntrada(),
                dados.quantidade(),
                dados.tipoProduto(),
                dados.notaFiscal(),
                produtoOpt.get(),
                fornecedorOpt.get()
        );

        entrada.calcularValorTotal();

        entradaRepository.save(entrada);

        return "Entrada registrada com sucesso!";
    }

    @GetMapping
    public ResponseEntity <Page<DadosListagemEntrada>> listarEntradas(@PageableDefault(sort = {"dataEntrada", "id"}, direction = Sort.Direction.DESC) Pageable pageable) {
        var page =  entradaRepository.findAll(pageable).map(DadosListagemEntrada::new);
        return ResponseEntity.ok(page);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity excluirEntrada (@PathVariable Long id){
        entradaRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }


    @PutMapping
    @Transactional
    public void atualizarEntrada(@RequestBody @Valid DadosAtualizarEntrada dadosAtualizarEntrada) {
        var entrada = entradaRepository.getReferenceById(dadosAtualizarEntrada.id());
        entrada.atualizarEntrada(dadosAtualizarEntrada, produtoRepository, fornecedorRepository);

    }

    @GetMapping("/quantidade")
    public Long getQuantidadeEntrada() {
        return entradaRepository.count(); // método pronto do JpaRepository
    }


}
