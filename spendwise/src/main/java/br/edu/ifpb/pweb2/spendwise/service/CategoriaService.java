package br.edu.ifpb.pweb2.spendwise.service;

import br.edu.ifpb.pweb2.spendwise.model.Categoria;
import br.edu.ifpb.pweb2.spendwise.repository.CategoriaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    public List<Categoria> listarAtivas() {
        return categoriaRepository.findByAtivoTrueOrderByOrdemAsc();
    }

    public List<Categoria> listar() {
        return categoriaRepository.findAllOrdenadas();
    }

    public Page<Categoria> listarPaginado(Pageable pageable) {
        return categoriaRepository.findAllOrdenadas(pageable);
    }

    public Categoria salvar(Categoria categoria) {
        if (categoria.getNome() != null) {
            categoria.setNome(categoria.getNome().trim());
        }
        if (categoria.getNatureza() != null) {
            categoria.setNatureza(normalizarNatureza(categoria.getNatureza()));
        }
        return categoriaRepository.save(categoria);
    }

    public Categoria buscarPorId(Long id) {

        var categoria = categoriaRepository.findById(id);

        if (categoria.isEmpty()) {
            throw new IllegalArgumentException("Categoria não encontrada.");
        }

        return categoria.get();
    }

    public static String normalizarNatureza(String natureza) {
        if (natureza == null) {
            return null;
        }
        String valor = natureza.trim().toUpperCase();
        if ("SAÍDA".equals(valor) || "S".equals(valor)) {
            return "SAIDA";
        }
        if ("E".equals(valor)) {
            return "ENTRADA";
        }
        if ("I".equals(valor)) {
            return "INVESTIMENTO";
        }
        return valor;
    }
    public Map<String, List<Categoria>> listarAtivasPorNatureza() {
        Map<String, List<Categoria>> grupos = new LinkedHashMap<>();
        grupos.put("Entradas", new ArrayList<>());
        grupos.put("Saídas", new ArrayList<>());
        grupos.put("Investimentos", new ArrayList<>());

        for (Categoria categoria : listarAtivas()) {
            String grupo = switch (normalizarNatureza(categoria.getNatureza())) {
                case "ENTRADA" -> "Entradas";
                case "SAIDA" -> "Saídas";
                case "INVESTIMENTO" -> "Investimentos";
                case null, default -> "Sem classificação";
            };

            grupos.computeIfAbsent(grupo, chave -> new ArrayList<>()).add(categoria);
        }

        return grupos;
    }
}
