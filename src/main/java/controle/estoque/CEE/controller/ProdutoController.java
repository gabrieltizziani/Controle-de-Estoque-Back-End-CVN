package controle.estoque.CEE.controller;

import controle.estoque.CEE.domain.produto.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("produtos")
public class ProdutoController {
    @Autowired
    private ProdutoRepository produtoRepository;

    @PostMapping
    @Transactional
    public ResponseEntity cadastrarProduto(@RequestBody @Valid DadosCadastroProduto dadosProduto, UriComponentsBuilder uriComponentsBuilder){
        var produtos = new Produto(dadosProduto);
        produtoRepository.save(produtos);
        var uri = uriComponentsBuilder.path("/produtos/{id}").buildAndExpand(produtos.getId()).toUri();
        return ResponseEntity.created(uri).body(new DadosDetalhamentoProduto(produtos));
    }

    @GetMapping
    public ResponseEntity<Page<DadosListagemProduto>> listarProduto(
            @RequestParam(required = false, defaultValue = "nomeProduto") String ordenarPor,
            @RequestParam(required = false, defaultValue = "asc") String direcao,
            @PageableDefault(size = 10) Pageable pageable) {

        Sort sort = direcao.equalsIgnoreCase("desc") ?
                Sort.by(ordenarPor).descending() :
                Sort.by(ordenarPor).ascending();

        Pageable paginaOrdenada = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);

        var page = produtoRepository.findAll(paginaOrdenada).map(DadosListagemProduto::new);
        return ResponseEntity.ok(page);
    }

    @PutMapping
    @Transactional
    public ResponseEntity atualizarProduto(@RequestBody @Valid DadosAtualizarProduto dadosAtualizarProduto){
        var produto = produtoRepository.getReferenceById(dadosAtualizarProduto.id());
        produto.atualizarProduto(dadosAtualizarProduto);

        return ResponseEntity.ok(new DadosDetalhamentoProduto (produto));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity excluirProduto (@PathVariable Long id){
        produtoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/pesquisar")
    public List<DadosPesquisaProduto> pesquisarProduto(@RequestParam String nomeProduto) {
        return produtoRepository.findByNomeProdutoContainingIgnoreCase(nomeProduto)
                .stream()
                .map(DadosPesquisaProduto::new)
                .toList();
    }

    @GetMapping("/estoque")
    public List<DadosProdutoEstoque> listarProdutosComEstoque() {
        List<Produto> produtos = produtoRepository.findAllByOrderByNomeProdutoAsc();
        return produtos.stream()
                .map(produto -> {
                    BigDecimal entradas = produtoRepository.totalEntradas(produto.getId());
                    BigDecimal saidas = produtoRepository.totalSaidas(produto.getId());
                    BigDecimal quantidadeDisponivel = entradas.subtract(saidas);

                    return new DadosProdutoEstoque(produto, quantidadeDisponivel);
                })
                .collect(Collectors.toList());
    }

    @GetMapping("/quantidade")
    public Long getQuantidadeProdutos() {
        return produtoRepository.count();
    }

    @GetMapping("/estoque/critico")
    public List<DadosProdutoCritico> listarProdutosCriticos() {
        List<Produto> produtos = produtoRepository.findAllByOrderByNomeProdutoAsc();

        return produtos.stream()
                .map(produto -> {
                    BigDecimal entradas = produtoRepository.totalEntradas(produto.getId());
                    BigDecimal saidas = produtoRepository.totalSaidas(produto.getId());
                    BigDecimal quantidadeDisponivel = entradas.subtract(saidas);

                    BigDecimal quantidadeMinima = BigDecimal.valueOf(produto.getQuantidadeMinimaProduto());
                    BigDecimal metadeQuantidadeMinima = quantidadeMinima.divide(BigDecimal.valueOf(2));

                    if (quantidadeDisponivel.compareTo(quantidadeMinima) >= 0) {
                        // Estoque ok, não retorna produto
                        return null;
                    }

                    String status;
                    if (quantidadeDisponivel.compareTo(metadeQuantidadeMinima) < 0) {
                        status = "Realizar pedido com urgência";
                    } else {
                        status = "Realizar pedido";
                    }

                    return new DadosProdutoCritico(produto, quantidadeDisponivel, status);
                })
                .filter(p -> p != null)
                .toList();
    }



}
