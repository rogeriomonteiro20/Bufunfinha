package br.edu.ifpb.pweb2.spendwise.config;

import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import br.edu.ifpb.pweb2.spendwise.model.Categoria;
import br.edu.ifpb.pweb2.spendwise.repository.CategoriaRepository;

@Component
public class CategoriaDataInitializer implements ApplicationRunner {

    private final CategoriaRepository categoriaRepository;
    private final JdbcTemplate jdbcTemplate;

    public CategoriaDataInitializer(CategoriaRepository categoriaRepository, JdbcTemplate jdbcTemplate) {
        this.categoriaRepository = categoriaRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        corrigirColunaDiaFechamento();
        inicializarCategoriasPredefinidas();
    }

    private void corrigirColunaDiaFechamento() {
        try {
            jdbcTemplate.execute("ALTER TABLE IF EXISTS contas ALTER COLUMN dia_fechamento DROP NOT NULL");
        } catch (Exception ignored) {
        }
    }

    private void inicializarCategoriasPredefinidas() {
        boolean jaInicializadas = categoriaRepository.existsByNomeIgnoreCase("Salário")
                || categoriaRepository.existsByNomeIgnoreCase("Saúde e Remédios")
                || categoriaRepository.existsByNomeIgnoreCase("Aporte Renda Fixa");

        if (jaInicializadas) {
            return;
        }

        List<Categoria> predefinidas = List.of(
                criar("Salário", "ENTRADA", 1),
                criar("Cashback", "ENTRADA", 2),
                criar("Resgate Investimento", "ENTRADA", 3),
                criar("Outras Entradas", "ENTRADA", 4),
                criar("Saúde e Remédios", "SAIDA", 1),
                criar("Academia e Personal", "SAIDA", 2),
                criar("Carros e Uber", "SAIDA", 3),
                criar("Educação e Cursos", "SAIDA", 4),
                criar("Lazer e Turismo", "SAIDA", 5),
                criar("Condomínio", "SAIDA", 6),
                criar("Energia", "SAIDA", 7),
                criar("Celular", "SAIDA", 8),
                criar("Internet", "SAIDA", 9),
                criar("Itens Pessoais", "SAIDA", 10),
                criar("Feira", "SAIDA", 11),
                criar("Casa", "SAIDA", 12),
                criar("Impostos", "SAIDA", 13),
                criar("Outros gastos", "SAIDA", 14),
                criar("Aporte Renda Fixa", "INVESTIMENTO", 1),
                criar("Aporte Renda Variável", "INVESTIMENTO", 2),
                criar("Aporte Reserva Emergencia", "INVESTIMENTO", 3),
                criar("Aporte Previdência", "INVESTIMENTO", 4)
        );

        for (Categoria categoria : predefinidas) {
            if (!categoriaRepository.existsByNomeIgnoreCase(categoria.getNome())) {
                categoriaRepository.save(categoria);
            }
        }
    }

    private Categoria criar(String nome, String natureza, int ordem) {
        return Categoria.builder()
                .nome(nome)
                .natureza(natureza)
                .ordem(ordem)
                .ativo(true)
                .build();
    }
}
