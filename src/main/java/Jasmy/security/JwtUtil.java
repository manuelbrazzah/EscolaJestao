
package Jasmy.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Date;

import org.springframework.stereotype.Component;

@Component
public class JwtUtil {

    private final SecretKey chave = Keys.hmacShaKeyFor(
        "JASMY_CHAVE_SECRETA_COM_PELO_MENOS_32_CARACTERES".getBytes()
    );

    public String gerarToken(String email, String perfil) {

        return Jwts.builder()
            .subject(email)
            .claim("perfil", perfil)
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + 86400000))
            .signWith(chave)
            .compact();
    }

    public Claims extrairDados(String token) {

        return Jwts.parser()
            .verifyWith(chave)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    public boolean validarToken(String token) {

        try {
            extrairDados(token);
            return true;

        } catch (Exception e) {
            return false;
        }
    }
}
