package com.bomberman.persistencia;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;


public class RankingRepositorio {

    private static final String PASTA = "dados";
    private static final String ARQUIVO = "ranking.json";
    private static final String TEMPORARIO = "ranking.tmp";


    private static final ObjectMapper mapeamento = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(SerializationFeature.INDENT_OUTPUT);

    private final Path pasta;
    private final Path arquivo;
    private final Path temporario;

    public RankingRepositorio(Path pasta) {
        this.pasta = pasta;
        this.arquivo = pasta.resolve(ARQUIVO);
        this.temporario = pasta.resolve(TEMPORARIO);
    }

    public static RankingRepositorio padrao() {
        return new RankingRepositorio(pastaBase().resolve(PASTA));
    }

    // descobre de onde o código está rodando: se for um arquivo, é o JAR,
    // e a base é a pasta dele; se for uma pasta (target/classes), usa a pasta de trabalho
    private static Path pastaBase() {
        Path trabalho = Paths.get("").toAbsolutePath();
        try {
            Path local = Paths.get(RankingRepositorio.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            if (Files.isRegularFile(local) && local.getParent() != null) {
                return local.getParent();
            }
        } catch (Exception e) {
            System.err.println("Não foi possível achar a pasta do JAR, usando " + trabalho + ": " + e.getMessage());
        }
        return trabalho;
    }

    // lê o ranking do disco; se não tiver arquivo (primeira vez) ou se ele estiver
    // corrompido, começa com um ranking vazio em vez de derrubar o jogo
    public Ranking carregar() {
        if (!Files.exists(arquivo)) {
            return new Ranking();
        }
        try {
            List<Pontuacao> lista = mapeamento.readValue(arquivo.toFile(),
                    new TypeReference<List<Pontuacao>>() {});
            return new Ranking(lista == null ? List.of() : lista);
        } catch (IOException e) {
            System.err.println("Ranking corrompido em " + arquivo + ", começando vazio: " + e.getMessage());
            return new Ranking();
        }
    }

    // grava de forma segura: primeiro escreve tudo em ranking.tmp e só depois
    // troca pelo ranking.json; se o jogo fechar no meio, o .json antigo continua inteiro
    public void salvar(Ranking ranking) {
        try {
            Files.createDirectories(pasta);
            mapeamento.writeValue(temporario.toFile(), ranking.getTop10());
            try {
                Files.move(temporario, arquivo,
                        StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            System.err.println("Não foi possível salvar o ranking em " + arquivo + ": " + e.getMessage());
        }
    }

    public Path getArquivo() {
        return arquivo;
    }
}
