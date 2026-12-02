package br.edu.ifpb.pweb2.spendwise.service;

import br.edu.ifpb.pweb2.spendwise.model.Comentario;
import br.edu.ifpb.pweb2.spendwise.model.Transacao;
import br.edu.ifpb.pweb2.spendwise.model.dto.ExtratoDTO;
import br.edu.ifpb.pweb2.spendwise.model.dto.ItemExtratoDTO;
import br.edu.ifpb.pweb2.spendwise.repository.TransacaoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class TransacaoService {

    private final TransacaoRepository transacaoRepository;
    private final ComentarioService comentarioService;

    public TransacaoService(TransacaoRepository transacaoRepository, ComentarioService comentarioService) {
        this.transacaoRepository = transacaoRepository;
        this.comentarioService = comentarioService;
    }

    public Transacao salvar(Transacao transacao) {
        return transacaoRepository.save(transacao);
    }

    public List<Transacao> listarPorConta(Long contaId) {
        return transacaoRepository.findByContaId(contaId);
    }

    public Transacao buscarPorId(Long id) {
        var transacao = transacaoRepository.findById(id);

        if (transacao.isEmpty()) {
            throw new IllegalArgumentException("Transação não encontrada.");
        }

        return transacao.get();
    }

    public ExtratoDTO gerarExtrato(Long contaId, LocalDate dataInicio, LocalDate dataFim, Pageable pageable) {
        BigDecimal saldoInicial = valorOuZero(transacaoRepository.calcularSaldoAnterior(contaId, dataInicio));
        BigDecimal totalEntradas = valorOuZero(
                transacaoRepository.somarPorContaPeriodoEMovimento(contaId, dataInicio, dataFim, "ENTRADA"));
        BigDecimal totalSaidas = valorOuZero(
                transacaoRepository.somarPorContaPeriodoEMovimento(contaId, dataInicio, dataFim, "SAIDA"));
        BigDecimal saldoFinal = saldoInicial.add(totalEntradas).subtract(totalSaidas);

        Page<Transacao> pagina = transacaoRepository.findByContaIdAndDataBetweenOrderByDataAscIdAsc(
                contaId, dataInicio, dataFim, pageable);

        List<Transacao> transacoes = pagina.getContent();
        List<Long> ids = transacoes.stream().map(Transacao::getId).toList();
        Map<Long, Comentario> comentariosPorTransacao = comentarioService.buscarMapaPorTransacoes(ids);

        BigDecimal saldoCorrente = saldoInicial;
        if (!transacoes.isEmpty() && pagina.getNumber() > 0) {
            Transacao primeira = transacoes.get(0);
            BigDecimal acumuladoAnterior = valorOuZero(transacaoRepository.calcularSaldoNoPeriodoAntesDe(
                    contaId, dataInicio, primeira.getData(), primeira.getId()));
            saldoCorrente = saldoInicial.add(acumuladoAnterior);
        }

        List<ItemExtratoDTO> itens = new ArrayList<>();
        for (Transacao transacao : transacoes) {
            BigDecimal valor = valorOuZero(transacao.getValor());
            if ("ENTRADA".equalsIgnoreCase(transacao.getMovimento())) {
                saldoCorrente = saldoCorrente.add(valor);
            } else {
                saldoCorrente = saldoCorrente.subtract(valor);
            }
            itens.add(new ItemExtratoDTO(transacao, saldoCorrente, comentariosPorTransacao.get(transacao.getId())));
        }

        return new ExtratoDTO(
                dataInicio,
                dataFim,
                saldoInicial,
                totalEntradas,
                totalSaidas,
                saldoFinal,
                pagina,
                itens);
    }

    private BigDecimal valorOuZero(BigDecimal valor) {
        return valor != null ? valor : BigDecimal.ZERO;
    }
}
