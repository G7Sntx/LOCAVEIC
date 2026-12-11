package com.locaveic.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.locaveic.dto.ArquivoResponse;
import com.locaveic.exception.RecursoNaoEncontradoException;
import com.locaveic.exception.RegraNegocioException;

/** Armazenamento das fotos de vistoria em disco (volume do contêiner). */
@Service
public class ArquivoService {

    public static final String PREFIXO_URL = "/api/arquivos/";
    private static final Pattern NOME_VALIDO = Pattern.compile("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(jpg|png|webp)$");
    private static final Map<String, String> TIPOS = Map.of(
            "image/jpeg", "jpg", "image/png", "png", "image/webp", "webp");

    private final Path diretorio;

    public ArquivoService(@Value("${locaveic.uploads.diretorio}") String diretorio) throws IOException {
        this.diretorio = Path.of(diretorio).toAbsolutePath().normalize();
        Files.createDirectories(this.diretorio);
    }

    public ArquivoResponse salvar(MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new RegraNegocioException("Selecione um arquivo de imagem.");
        }
        String extensao = TIPOS.get(arquivo.getContentType());
        if (extensao == null) {
            throw new RegraNegocioException("Formato não aceito. Envie imagens JPG, PNG ou WEBP.");
        }
        String nome = UUID.randomUUID() + "." + extensao;
        Path destino = diretorio.resolve(nome).normalize();
        try (InputStream in = arquivo.getInputStream()) {
            Files.copy(in, destino, StandardCopyOption.REPLACE_EXISTING);
            if (!assinaturaCompativel(destino, extensao)) {
                Files.deleteIfExists(destino);
                throw new RegraNegocioException("O conteúdo do arquivo não corresponde a uma imagem válida.");
            }
        } catch (IOException e) {
            throw new IllegalStateException("Falha ao gravar o arquivo", e);
        }
        return new ArquivoResponse(PREFIXO_URL + nome);
    }

    public Resource carregar(String nome) {
        if (!NOME_VALIDO.matcher(nome).matches()) {
            throw new RecursoNaoEncontradoException("Arquivo não encontrado.");
        }
        Path caminho = diretorio.resolve(nome).normalize();
        if (!caminho.startsWith(diretorio) || !Files.isReadable(caminho)) {
            throw new RecursoNaoEncontradoException("Arquivo não encontrado.");
        }
        return new FileSystemResource(caminho);
    }

    public MediaType tipoDe(String nome) {
        if (nome.endsWith(".png")) {
            return MediaType.IMAGE_PNG;
        }
        if (nome.endsWith(".webp")) {
            return MediaType.parseMediaType("image/webp");
        }
        return MediaType.IMAGE_JPEG;
    }

    /** Verdadeiro se a URL aponta para um arquivo enviado anteriormente por este serviço. */
    public boolean urlValida(String url) {
        if (url == null || !url.startsWith(PREFIXO_URL)) {
            return false;
        }
        String nome = url.substring(PREFIXO_URL.length());
        return NOME_VALIDO.matcher(nome).matches() && Files.exists(diretorio.resolve(nome).normalize());
    }

    private boolean assinaturaCompativel(Path arquivo, String extensao) throws IOException {
        byte[] b = new byte[12];
        try (InputStream in = Files.newInputStream(arquivo)) {
            if (in.read(b) < 12) {
                return false;
            }
        }
        return switch (extensao) {
            case "jpg" -> (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8;
            case "png" -> (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G';
            case "webp" -> b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                    && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P';
            default -> false;
        };
    }
}
