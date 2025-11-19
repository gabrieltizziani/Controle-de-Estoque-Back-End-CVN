package controle.estoque.CEE.controller;

import controle.estoque.CEE.domain.funcionario.Funcionario;
import controle.estoque.CEE.domain.funcionario.FuncionarioRepository;
import controle.estoque.CEE.domain.produto.Produto;
import controle.estoque.CEE.domain.produto.ProdutoRepository;
import controle.estoque.CEE.domain.saida.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Optional;

@RestController
@RequestMapping("/saidas")
public class SaidaController {

    @Autowired
    private SaidaRepository saidaRepository;

    @Autowired
    private FuncionarioRepository funcionarioRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @PostMapping
    @Transactional
    public ResponseEntity<?> registrarSaida(@RequestBody DadosCadastroSaida dados) {
        var funcionarioOpt = funcionarioRepository.findByNomeFuncionario(dados.nomeFuncionario());
        var produtoOpt = produtoRepository.findByNomeProduto(dados.nomeProduto());

        if (funcionarioOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Funcionário com nome '" + dados.nomeFuncionario() + "' não encontrado.");
        }

        if (produtoOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Produto com nome '" + dados.nomeProduto() + "' não encontrado.");
        }

        Produto produto = produtoOpt.get();

        BigDecimal totalEntradas = produtoRepository.totalEntradas(produto.getId());
        BigDecimal totalSaidas = produtoRepository.totalSaidas(produto.getId());
        BigDecimal quantidadeAtual = totalEntradas.subtract(totalSaidas);
        BigDecimal quantidadeSaida = BigDecimal.valueOf(dados.quantidade());

        if (quantidadeAtual.subtract(quantidadeSaida).compareTo(BigDecimal.ZERO) < 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Erro: A saída deixaria o estoque negativo.");
        }

        Saida saida = new Saida();
        saida.setData(dados.data());
        saida.setFuncionario(funcionarioOpt.get());
        saida.setProduto(produto);
        saida.setQuantidade(dados.quantidade());
        saida.setTipoProduto(dados.tipoProduto());
        saida.setMotivo(dados.motivo());
        saida.calcularValorTotal();
        saidaRepository.save(saida);

        BigDecimal quantidadeFinal = quantidadeAtual.subtract(quantidadeSaida);

        if (produto.estaAbaixoDaQuantidadeMinima(quantidadeFinal)) {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Saída registrada com sucesso, mas atenção: o produto está abaixo da quantidade mínima no estoque "+ produto.getQuantidadeMinimaProduto()+ "!");
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Saída registrada com sucesso!");
    }

    @GetMapping
    public ResponseEntity <Page<DadosListagemSaida>> listarSaidas(@PageableDefault(sort = {"data", "id"}, direction = Sort.Direction.DESC) Pageable pageable) {
        var page = saidaRepository.findAll(pageable).map(DadosListagemSaida::new);
        return ResponseEntity.ok(page);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> excluirSaida(@PathVariable Long id) {
        if (!saidaRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Saída não encontrada para exclusão.");
        }
        saidaRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping
    @Transactional
    public ResponseEntity<?> atualizarSaida(@RequestBody @Valid DadosAtualizarSaida dadosAtualizarSaida) {
        if (!saidaRepository.existsById(dadosAtualizarSaida.id())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Saída não encontrada para atualização.");
        }

        var saida = saidaRepository.getReferenceById(dadosAtualizarSaida.id());
        try {
            saida.atualizarSaida(dadosAtualizarSaida, produtoRepository, funcionarioRepository);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
        return ResponseEntity.ok("Saída atualizada com sucesso!");
    }


    @GetMapping("/quantidade")
    public Long getQuantidadeSaida() {
        return saidaRepository.count();
    }



}
