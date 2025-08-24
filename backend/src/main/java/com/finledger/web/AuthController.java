package com.finledger.web;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Date;

@RestController
@RequestMapping("/auth")
@Validated
public class AuthController {

    // fallback padrão com 32+ chars evita erro se a propriedade não existir
    @Value("${finledger.jwt.secret:0123456789abcdef0123456789abcdef}")
    String secret;

    public record AuthRequest(@NotBlank String username) {}
    public record AuthResponse(String token) {}

    @PostMapping("/token")
    public ResponseEntity<AuthResponse> token(@RequestBody AuthRequest req) throws JOSEException {
        var now = Instant.now();
        var claims = new JWTClaimsSet.Builder()
                .subject(req.username())
                .claim("scope", "api")
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plusSeconds(60*60*8)))
                .build();
        var signed = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
        signed.sign(new MACSigner(secret.getBytes()));
        return ResponseEntity.ok(new AuthResponse(signed.serialize()));
    }
}
