package br.edu.ifpb.pweb2.spendwise.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.springframework.stereotype.Service;

import br.edu.ifpb.pweb2.spendwise.model.Categoria;
import br.edu.ifpb.pweb2.spendwise.model.dto.LinhaOrcamentoDTO;
import br.edu.ifpb.pweb2.spendwise.model.dto.OrcamentoAnualDTO;
import br.edu.ifpb.pweb2.spendwise.model.dto.SecaoOrcamentoDTO;
import br.edu.ifpb.pweb2.spendwise.repository.CategoriaRepository;
import br.edu.ifpb.pweb2.spendwise.repository.TransacaoRepository;

@Service
public class OrcamentoService {

    private final CategoriaRepository categoriaRepository;
    private final TransacaoRepository transacaoRepository;

    public OrcamentoService(CategoriaRepository categoriaRepository, TransacaoRepository transacaoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.transacaoRepository = transacaoRepository;
    }

    public OrcamentoAnualDTO gerarOrcamentoAnual(Long correntistaId, int ano, Long contaId) {
        List<Object[]> registros = contaId == null
                ? transacaoRepository.somarPorCategoriaEMes(correntistaId, ano)
                : transacaoRepository.somarPorCategoriaEMesDaConta(correntistaId, ano, contaId);

        Map<Long, BigDecimal[]> valoresPorCategoria = new HashMap<>();
        for (Object[] linha : registros) {
            if (linha[0] == null || linha[1] == null) {
                continue;
            }
            Long categoriaId = ((Number) linha[0]).longValue();
            int mes = ((Number) linha[1]).intValue();
            BigDecimal soma = linha[2] == null
                    ? BigDecimal.ZERO
                    : (linha[2] instanceof BigDecimal bd ? bd : new BigDecimal(linha[2].toString()));

            if (mes >= 1 && mes <= 12) {
                BigDecimal[] meses = valoresPorCategoria.computeIfAbsent(categoriaId, k -> mesesZerados());
                meses[mes - 1] = meses[mes - 1].add(soma);
            }
        }

        List<Categoria> todasCategorias = categoriaRepository.findAllOrdenadas();
        List<Categoria> categoriasEntrada = new ArrayList<>();
        List<Categoria> categoriasSaida = new ArrayList<>();
        List<Categoria> categoriasInvestimento = new ArrayList<>();

        for (Categoria categoria : todasCategorias) {
            boolean possuiMovimento = valoresPorCategoria.containsKey(categoria.getId());
            if (!categoria.isAtivo() && !possuiMovimento) {
                continue;
            }

            String natureza = CategoriaService.normalizarNatureza(categoria.getNatureza());
            if ("ENTRADA".equals(natureza)) {
                categoriasEntrada.add(categoria);
            } else if ("SAIDA".equals(natureza)) {
                categoriasSaida.add(categoria);
            } else if ("INVESTIMENTO".equals(natureza)) {
                categoriasInvestimento.add(categoria);
            }
        }

        SecaoOrcamentoDTO entradas = montarSecao("Entradas", "ENTRADA", categoriasEntrada, valoresPorCategoria);
        SecaoOrcamentoDTO saidas = montarSecao("Saídas", "SAIDA", categoriasSaida, valoresPorCategoria);
        SecaoOrcamentoDTO investimentos = montarSecao("Investimentos", "INVESTIMENTO", categoriasInvestimento, valoresPorCategoria);

        BigDecimal saldoAnual = entradas.getTotalGeral()
                .subtract(saidas.getTotalGeral())
                .subtract(investimentos.getTotalGeral());

        List<Integer> anosDisponiveis = listarAnosDisponiveis(correntistaId, ano);

        return new OrcamentoAnualDTO(ano, anosDisponiveis, entradas, saidas, investimentos, saldoAnual);
    }

    private SecaoOrcamentoDTO montarSecao(String titulo, String natureza, List<Categoria> categorias,
            Map<Long, BigDecimal[]> valoresPorCategoria) {
        List<LinhaOrcamentoDTO> linhas = new ArrayList<>();
        BigDecimal[] totaisMes = mesesZerados();
        BigDecimal totalGeral = BigDecimal.ZERO;

        for (Categoria categoria : categorias) {
            BigDecimal[] valores = valoresPorCategoria.getOrDefault(categoria.getId(), mesesZerados());
            BigDecimal totalLinha = BigDecimal.ZERO;

            for (int i = 0; i < 12; i++) {
                totalLinha = totalLinha.add(valores[i]);
                totaisMes[i] = totaisMes[i].add(valores[i]);
            }

            totalGeral = totalGeral.add(totalLinha);
            linhas.add(new LinhaOrcamentoDTO(categoria, Arrays.asList(valores), totalLinha));
        }

        return new SecaoOrcamentoDTO(titulo, natureza, linhas, Arrays.asList(totaisMes), totalGeral);
    }

    private BigDecimal[] mesesZerados() {
        BigDecimal[] meses = new BigDecimal[12];
        Arrays.fill(meses, BigDecimal.ZERO);
        return meses;
    }

    private List<Integer> listarAnosDisponiveis(Long correntistaId, int anoSelecionado) {
        int anoAtual = LocalDate.now().getYear();
        Set<Integer> anos = new TreeSet<>(Comparator.reverseOrder());

        anos.add(anoSelecionado);
        for (int a = anoAtual - 2; a <= anoAtual + 1; a++) {
            anos.add(a);
        }

        List<Integer> anosBanco = transacaoRepository.listarAnosComTransacoes(correntistaId);
        if (anosBanco != null) {
            anos.addAll(anosBanco);
        }

        return new ArrayList<>(anos);
    }
}
