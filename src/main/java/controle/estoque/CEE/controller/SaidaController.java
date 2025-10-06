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
    public String registrarSaida(@RequestBody DadosCadastroSaida dados) {
        Optional<Funcionario> funcionarioOpt = funcionarioRepository.findByNomeFuncionario(dados.nomeFuncionario());
        Optional<Produto> produtoOpt = produtoRepository.findByNomeProduto(dados.nomeProduto());

        if (funcionarioOpt.isEmpty()) {
            return "Funcionário com nome '" + dados.nomeFuncionario() + "' não encontrado.";
        }

        if (produtoOpt.isEmpty()) {
            return "Produto com nome '" + dados.nomeProduto() + "' não encontrado.";
        }

        Produto produto = produtoOpt.get();

        // Busca total de entradas e saídas no estoque
        BigDecimal totalEntradas = produtoRepository.totalEntradas(produto.getId());
        BigDecimal totalSaidas = produtoRepository.totalSaidas(produto.getId());

        BigDecimal quantidadeAtual = totalEntradas.subtract(totalSaidas);
        BigDecimal quantidadeSaida = BigDecimal.valueOf(dados.quantidade());

        // 1. Não permitir estoque negativo
        if (quantidadeAtual.subtract(quantidadeSaida).compareTo(BigDecimal.ZERO) < 0) {
            return "Erro: A saída deixaria o estoque negativo.";
        }

        // 2. Registrar saída normalmente
        Saida saida = new Saida();
        saida.setData(dados.data());
        saida.setFuncionario(funcionarioOpt.get());
        saida.setProduto(produto);
        saida.setQuantidade(dados.quantidade());
        saida.setMotivo(dados.motivo());
        saida.calcularValorTotal();
        saidaRepository.save(saida);

        // 3. Verificar se quantidade final está abaixo do mínimo
        BigDecimal quantidadeFinal = quantidadeAtual.subtract(quantidadeSaida);

        if (produto.estaAbaixoDaQuantidadeMinima(quantidadeFinal)) {
            return "Saída registrada com sucesso, mas atenção: o produto está abaixo da quantidade mínima no estoque "+ produto.getQuantidadeMinimaProduto()+ "!";
        }

        return "Saída registrada com sucesso!";
    }


    @GetMapping
    public ResponseEntity <Page<DadosListagemSaida>> listarSaidas(@PageableDefault(sort = {"data", "id"}, direction = Sort.Direction.DESC) Pageable pageable) {
        var page = saidaRepository.findAll(pageable).map(DadosListagemSaida::new);
        return ResponseEntity.ok(page);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity excluirSaida (@PathVariable Long id){
        saidaRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping
    @Transactional
    public void atualizarSaida(@RequestBody @Valid DadosAtualizarSaida dadosAtualizarSaida) {
        var entrada = saidaRepository.getReferenceById(dadosAtualizarSaida.id());
        entrada.atualizarSaida(dadosAtualizarSaida, produtoRepository, funcionarioRepository);

    }

    @GetMapping("/quantidade")
    public Long getQuantidadeSaida() {
        return saidaRepository.count(); // método pronto do JpaRepository
    }



}
