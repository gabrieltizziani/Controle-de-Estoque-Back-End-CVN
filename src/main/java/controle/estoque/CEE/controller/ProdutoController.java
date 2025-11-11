package controle.estoque.CEE.controller;

import controle.estoque.CEE.domain.produto.*;
import controle.estoque.CEE.infra.exception.ErroResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("produtos")
public class ProdutoController {
    @Autowired
    private ProdutoRepository produtoRepository;

    @PostMapping
    @Transactional
    public ResponseEntity<?> cadastrarProduto(@RequestBody @Valid DadosCadastroProduto dadosProduto,
                                              UriComponentsBuilder uriComponentsBuilder) {
        if (produtoRepository.existsByNomeProdutoIgnoreCase(dadosProduto.nomeProduto())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ErroResponse("erro", "Já existe um produto com este nome.", null));
        }

        var produto = new Produto(dadosProduto);
        produtoRepository.save(produto);

        var uri = uriComponentsBuilder.path("/produtos/{id}")
                .buildAndExpand(produto.getId()).toUri();

        return ResponseEntity.created(uri).body(new DadosDetalhamentoProduto(produto));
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
    public ResponseEntity<?> atualizarProduto(@RequestBody @Valid DadosAtualizarProduto dadosAtualizarProduto) {
        if (!produtoRepository.existsById(dadosAtualizarProduto.id())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErroResponse("erro", "Produto não encontrado para atualização.", null));
        }

        var produto = produtoRepository.getReferenceById(dadosAtualizarProduto.id());

        if (dadosAtualizarProduto.nomeProduto() != null &&
                produtoRepository.existsByNomeProdutoIgnoreCase(dadosAtualizarProduto.nomeProduto()) &&
                !produto.getNomeProduto().equalsIgnoreCase(dadosAtualizarProduto.nomeProduto())) {

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ErroResponse("erro", "Já existe um produto com este nome.", null));
        }

        produto.atualizarProduto(dadosAtualizarProduto);

        return ResponseEntity.ok(new DadosDetalhamentoProduto(produto));
    }



    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> excluirProduto(@PathVariable Long id) {
        if (!produtoRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErroResponse("erro", "Produto não encontrado para exclusão.", null));
        }

        produtoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/pesquisar")
    public ResponseEntity<?> pesquisarProduto(@RequestParam String nomeProduto) {
        List<DadosPesquisaProduto> produtos = produtoRepository.findByNomeProdutoContainingIgnoreCase(nomeProduto)
                .stream()
                .map(DadosPesquisaProduto::new)
                .toList();
        if (produtos.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Nenhum produto encontrado com o nome: " + nomeProduto);
        }
        return ResponseEntity.ok(produtos);
    }


    @GetMapping("/estoque")
    public List<DadosProdutoEstoque> listarProdutosComEstoque() {
        List<Produto> produtos = produtoRepository.findAllByOrderByNomeProdutoAsc();
        return produtos.stream()
                .map(produto -> {
                    BigDecimal entradas = produtoRepository.totalEntradas(produto.getId());
                    BigDecimal saidas = produtoRepository.totalSaidas(produto.getId());
                    BigDecimal quantidadeDisponivel = entradas.subtract(saidas)
                            .setScale(2, RoundingMode.HALF_UP);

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
                    BigDecimal quantidadeDisponivel = entradas.subtract(saidas)
                            .setScale(2, RoundingMode.HALF_UP);

                    BigDecimal quantidadeMinima = BigDecimal.valueOf(produto.getQuantidadeMinimaProduto());
                    BigDecimal metadeQuantidadeMinima = quantidadeMinima.divide(BigDecimal.valueOf(2));

                    if (quantidadeDisponivel.compareTo(quantidadeMinima) >= 0) {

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
