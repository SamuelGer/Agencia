package org.example.agencia.config;

import org.example.agencia.model.Roles;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtil {
    @Value("${jwt.secret}")
    private String secret;

    private SecretKey secretKey;
    private static final long EXPIRATION_TIME = 3600000; //360000 = 1 Hora de duração do token

    @PostConstruct
    private void init() {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
    }

    //Gera e retorna o token para o cliente.
    public String generateToken(Long id, Roles role){
        return Jwts.builder()
                .subject(String.valueOf(id))
                .claim("role", role)
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(secretKey)
                .compact();
    }
    //chamado em toda requisição protegida para verificar a validade do token.
    public boolean validateToken(String token) {
        try {
            String subject = Jwts.parser().verifyWith(secretKey).build()
                    .parseSignedClaims(token).getPayload().getSubject();
            Long.parseLong(subject);
            return true;
        } catch (JwtException | NumberFormatException e) {
            System.out.println("Erro no token: " + e.getMessage());
            return false;
        }
    }
    //Salva o identificador para quem é o usuario e o tempo que ele permanecerá logado.
    //Ex: Sites onde o cliente acessa a conta e depois que ele retornar para o site antes da expiração do token, ele ficara logado(‘Cookies’)
    public Long extractUserId(String token){
        return  Long.parseLong(Jwts.parser().verifyWith(secretKey)
                .build().parseSignedClaims(token).getPayload()
                .getSubject());
    }

    public String extractRole(String token){
        return Jwts.parser().verifyWith(secretKey)
                .build().parseSignedClaims(token).getPayload()
                .get("role", String.class);
    }
}
