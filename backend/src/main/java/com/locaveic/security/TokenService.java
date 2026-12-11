package com.locaveic.security;

import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Token assinado (HMAC-SHA256) no formato {@code base64(id:expiracao).base64(assinatura)}.
 * É stateless: o servidor não guarda sessão; a validade e a assinatura bastam para confiar no token.
 */
@Service
public class TokenService {

    private static final String ALGORITMO = "HmacSHA256";

    private final byte[] segredo;
    private final long validadeSegundos;

    public TokenService(@Value("${locaveic.seguranca.segredo}") String segredo,
                        @Value("${locaveic.seguranca.validade-horas:8}") long validadeHoras) {
        this.segredo = segredo.getBytes(StandardCharsets.UTF_8);
        this.validadeSegundos = validadeHoras * 3600;
    }

    public String gerar(Long usuarioId) {
        long expiracao = Instant.now().getEpochSecond() + validadeSegundos;
        String payload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString((usuarioId + ":" + expiracao).getBytes(StandardCharsets.UTF_8));
        return payload + "." + assinar(payload);
    }

    /** Devolve o id do usuário se a assinatura for válida e o token não tiver expirado. */
    public Optional<Long> validar(String token) {
        if (token == null) {
            return Optional.empty();
        }
        String[] partes = token.split("\\.");
        if (partes.length != 2) {
            return Optional.empty();
        }
        byte[] esperado = assinar(partes[0]).getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(esperado, partes[1].getBytes(StandardCharsets.UTF_8))) {
            return Optional.empty();
        }
        try {
            String payload = new String(Base64.getUrlDecoder().decode(partes[0]), StandardCharsets.UTF_8);
            String[] campos = payload.split(":");
            long expiracao = Long.parseLong(campos[1]);
            if (Instant.now().getEpochSecond() > expiracao) {
                return Optional.empty();
            }
            return Optional.of(Long.parseLong(campos[0]));
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    private String assinar(String payload) {
        try {
            Mac mac = Mac.getInstance(ALGORITMO);
            mac.init(new SecretKeySpec(segredo, ALGORITMO));
            return Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException("Não foi possível assinar o token", e);
        }
    }
}
