package br.edu.ifpb.pweb2.spendwise.service;

import br.edu.ifpb.pweb2.spendwise.model.Comentario;
import br.edu.ifpb.pweb2.spendwise.model.Transacao;
import br.edu.ifpb.pweb2.spendwise.repository.ComentarioRepository;
import br.edu.ifpb.pweb2.spendwise.repository.TransacaoRepository;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ComentarioService {

    private final ComentarioRepository comentarioRepository;
    private final TransacaoRepository transacaoRepository;

    public ComentarioService(ComentarioRepository comentarioRepository, TransacaoRepository transacaoRepository) {
        this.comentarioRepository = comentarioRepository;
        this.transacaoRepository = transacaoRepository;
    }

    
    public Comentario salvar(Long transacaoId, String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("O comentário não pode ser vazio.");
        }

        String textoLimpo = texto.trim();
        if (textoLimpo.length() > 255) {
            throw new IllegalArgumentException("O comentário deve ter no máximo 255 caracteres.");
        }

        Transacao transacao = transacaoRepository.findById(transacaoId)
                .orElseThrow(() -> new IllegalArgumentException("Transação não encontrada."));

        
        Optional<Comentario> comentarioExistente = comentarioRepository.findByTransacaoId(transacaoId);
        if (comentarioExistente.isPresent()) {
            throw new IllegalStateException("Esta transação já possui um comentário. Use a edição.");
        }

        Comentario novoComentario = Comentario.builder()
                .texto(textoLimpo)
                .transacao(transacao)
                .build();

        return comentarioRepository.save(novoComentario);
    }


    public Comentario atualizar(Long comentarioId, String novoTexto) {
        if (novoTexto == null || novoTexto.isBlank()) {
            throw new IllegalArgumentException("O comentário não pode ser vazio.");
        }

        String textoLimpo = novoTexto.trim();
        if (textoLimpo.length() > 255) {
            throw new IllegalArgumentException("O comentário deve ter no máximo 255 caracteres.");
        }

        Comentario comentario = comentarioRepository.findById(comentarioId)
                .orElseThrow(() -> new IllegalArgumentException("Comentário não encontrado."));

        comentario.setTexto(textoLimpo);

        return comentarioRepository.save(comentario);
    }


    public void deletar(Long comentarioId) {
        Comentario comentario = comentarioRepository.findById(comentarioId)
                .orElseThrow(() -> new IllegalArgumentException("Comentário não encontrado."));

        comentarioRepository.delete(comentario);
    }


    public Optional<Comentario> buscarPorTransacao(Long transacaoId) {
        return comentarioRepository.findByTransacaoId(transacaoId);
    }

    public Map<Long, Comentario> buscarMapaPorTransacoes(List<Long> transacaoIds) {
        if (transacaoIds == null || transacaoIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return comentarioRepository.findByTransacaoIdIn(transacaoIds).stream()
                .filter(c -> c.getTransacao() != null && c.getTransacao().getId() != null)
                .collect(Collectors.toMap(
                        c -> c.getTransacao().getId(),
                        Function.identity(),
                        (primeiro, segundo) -> primeiro));
    }
}