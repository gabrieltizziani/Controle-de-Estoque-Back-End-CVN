package controle.estoque.CEE.controller;

import controle.estoque.CEE.domain.relatorio.FiltroRelatorio;
import controle.estoque.CEE.domain.relatorio.LinhaRelatorio;
import controle.estoque.CEE.domain.entrada.EntradaRepository;
import controle.estoque.CEE.domain.saida.SaidaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.*;
import java.math.BigDecimal;

@RestController
@RequestMapping("/relatorios")
public class RelatorioController {

    @Autowired
    private EntradaRepository entradaRepository;

    @Autowired
    private SaidaRepository saidaRepository;

    @PostMapping
    public Map<String, Object> gerarRelatorio(@RequestBody FiltroRelatorio filtro) {
        List<LinhaRelatorio> linhas = new ArrayList<>();
        BigDecimal valorTotalFinal = BigDecimal.ZERO;

        if (filtro.tipoRelatorio().equalsIgnoreCase("entrada")) {
            linhas = entradaRepository.gerarRelatorioEntrada(
                    filtro.dataInicial(), filtro.dataFinal(), filtro.nomeFornecedorOuFuncionario());
        } else if (filtro.tipoRelatorio().equalsIgnoreCase("saida")) {
            linhas = saidaRepository.gerarRelatorioSaida(
                    filtro.dataInicial(), filtro.dataFinal(), filtro.nomeFornecedorOuFuncionario());
        }

        for (LinhaRelatorio linha : linhas) {
            valorTotalFinal = valorTotalFinal.add(linha.valorTotal());
        }

        Map<String, Object> resultado = new HashMap<>();
        resultado.put("linhas", linhas);
        resultado.put("valorTotalFinal", valorTotalFinal);

        return resultado;
    }

    @GetMapping("/semana")
    public Map<String, Object> relatorioSemana() {
        LocalDate inicioSemana = LocalDate.now().with(DayOfWeek.MONDAY);
        LocalDate fimSemana = LocalDate.now().with(DayOfWeek.SUNDAY);

        List<Object[]> entradasDB = entradaRepository.contarEntradasPorDia(inicioSemana, fimSemana);
        List<Object[]> saidasDB = saidaRepository.contarSaidasPorDia(inicioSemana, fimSemana);

        // Converte para Map<Data, Quantidade>
        Map<LocalDate, Double> entradasMap = new HashMap<>();
        for (Object[] obj : entradasDB) {
            LocalDate data = null;
            if (obj[0] instanceof java.sql.Date) {
                data = ((java.sql.Date) obj[0]).toLocalDate();
            } else if (obj[0] instanceof LocalDate) {
                data = (LocalDate) obj[0];
            }
            entradasMap.put(data, ((Number) obj[1]).doubleValue());
        }

        Map<LocalDate, Double> saidasMap = new HashMap<>();
        for (Object[] obj : saidasDB) {
            LocalDate data = null;
            if (obj[0] instanceof java.sql.Date) {
                data = ((java.sql.Date) obj[0]).toLocalDate();
            } else if (obj[0] instanceof LocalDate) {
                data = (LocalDate) obj[0];
            }
            saidasMap.put(data, ((Number) obj[1]).doubleValue());
        }

        List<Map<String, Object>> entradasFinal = new ArrayList<>();
        List<Map<String, Object>> saidasFinal = new ArrayList<>();

        LocalDate dia = inicioSemana;
        while (!dia.isAfter(fimSemana)) {
            Map<String, Object> entradaDia = new HashMap<>();
            entradaDia.put("data", dia);
            entradaDia.put("quantidade", entradasMap.getOrDefault(dia, 0.0));
            entradasFinal.add(entradaDia);

            Map<String, Object> saidaDia = new HashMap<>();
            saidaDia.put("data", dia);
            saidaDia.put("quantidade", saidasMap.getOrDefault(dia, 0.0));
            saidasFinal.add(saidaDia);

            dia = dia.plusDays(1);
        }

        Map<String, Object> resultado = new HashMap<>();
        resultado.put("entradas", entradasFinal);
        resultado.put("saidas", saidasFinal);

        return resultado;
    }


    @GetMapping("/meses/{ano}")
    public Map<String, Object> relatorioMeses(@PathVariable int ano) {
        List<Object[]> entradasDB = entradaRepository.contarEntradasPorMes(ano);
        List<Object[]> saidasDB = saidaRepository.contarSaidasPorMes(ano);

        Map<Integer, Double> entradasMap = new HashMap<>();
        for (Object[] obj : entradasDB) {
            int mes = ((Number) obj[0]).intValue();
            entradasMap.put(mes, ((Number) obj[1]).doubleValue());
        }

        Map<Integer, Double> saidasMap = new HashMap<>();
        for (Object[] obj : saidasDB) {
            int mes = ((Number) obj[0]).intValue();
            saidasMap.put(mes, ((Number) obj[1]).doubleValue());
        }

        List<Map<String, Object>> entradasFinal = new ArrayList<>();
        List<Map<String, Object>> saidasFinal = new ArrayList<>();

        for (int mes = 1; mes <= 12; mes++) {
            String nomeMes = Month.of(mes)
                    .getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));
            nomeMes = nomeMes.substring(0,1).toUpperCase() + nomeMes.substring(1);

            Map<String, Object> entradaMes = new HashMap<>();
            entradaMes.put("mes", nomeMes);
            entradaMes.put("quantidade", entradasMap.getOrDefault(mes, 0.0));
            entradasFinal.add(entradaMes);

            Map<String, Object> saidaMes = new HashMap<>();
            saidaMes.put("mes", nomeMes);
            saidaMes.put("quantidade", saidasMap.getOrDefault(mes, 0.0));
            saidasFinal.add(saidaMes);
        }

        Map<String, Object> resultado = new HashMap<>();
        resultado.put("ano", ano);
        resultado.put("entradas", entradasFinal);
        resultado.put("saidas", saidasFinal);

        return resultado;
    }


    @GetMapping("/anos")
    public Map<String, Object> relatorioAnos() {
        List<Object[]> entradasDB = entradaRepository.contarEntradasPorAno();
        List<Object[]> saidasDB = saidaRepository.contarSaidasPorAno();

        Map<Integer, Double> entradasMap = new HashMap<>();
        for (Object[] obj : entradasDB) {
            int ano = ((Number) obj[0]).intValue();
            entradasMap.put(ano, ((Number) obj[1]).doubleValue());
        }

        Map<Integer, Double> saidasMap = new HashMap<>();
        for (Object[] obj : saidasDB) {
            int ano = ((Number) obj[0]).intValue();
            saidasMap.put(ano, ((Number) obj[1]).doubleValue());
        }

        Set<Integer> anos = new HashSet<>();
        anos.addAll(entradasMap.keySet());
        anos.addAll(saidasMap.keySet());

        List<Map<String, Object>> entradasFinal = new ArrayList<>();
        List<Map<String, Object>> saidasFinal = new ArrayList<>();

        for (int ano : anos.stream().sorted().toList()) {
            Map<String, Object> entradaAno = new HashMap<>();
            entradaAno.put("ano", "Ano: " + ano);
            entradaAno.put("quantidade", entradasMap.getOrDefault(ano, 0.0));
            entradasFinal.add(entradaAno);

            Map<String, Object> saidaAno = new HashMap<>();
            saidaAno.put("ano", "Ano: " + ano);
            saidaAno.put("quantidade", saidasMap.getOrDefault(ano, 0.0));
            saidasFinal.add(saidaAno);
        }

        Map<String, Object> resultado = new HashMap<>();
        resultado.put("entradas", entradasFinal);
        resultado.put("saidas", saidasFinal);

        return resultado;
    }
}
