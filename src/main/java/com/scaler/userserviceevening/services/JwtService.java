package com.scaler.userserviceevening.services;

import com.scaler.userserviceevening.models.User;
import com.scaler.userserviceevening.repositories.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPublicKey;
import java.util.*;

@Service
public class JwtService {

    private final Long expiryInSeconds;
    private final KeyPair keyPair;
    private final String audience;
    private final String keyId= UUID.randomUUID().toString();

    // A new key pair every time the service starts. Tokens from before a restart stop working.
// A real system keeps its keys in a safe place and changes them on a schedule.
    public JwtService(@Value("${jwt.expiry-seconds}") Long expiryInSeconds, @Value("${jwt.audience}") String audience) throws NoSuchAlgorithmException {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(2048);
        this.keyPair = keyPairGenerator.generateKeyPair();
        this.expiryInSeconds = expiryInSeconds;
        this.audience = audience;

        // Storing the key withj the key ID in a vault : {keyId1: keyPair1, keyId2 : keypair2}
    }

    public String generateToken(User user) {
        Date now = new Date();
        return Jwts.builder()
                .header().keyId(keyId).and()
                .subject(String.valueOf(user.getId()))
                .claim("role", user.getRole().name())
                .issuer("userauthservice")
                .audience().add(audience).and()
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expiryInSeconds * 1000))
                .signWith(keyPair.getPrivate(), Jwts.SIG.RS256)
                .compact();
    }

    public Claims validateAndParse(String token) {
        return Jwts.parser()
                .verifyWith(keyPair.getPublic()) // this key can be separate(this key only for validation)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // The public key in the standard JSON form (a JWK). Anyone may read it.
    public Map<String, Object> publicKeyAsJwk() {
        RSAPublicKey key = (RSAPublicKey) keyPair.getPublic();
        Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();
        return Map.of(
                "kty", "RSA",
                "use", "sig",
                "alg", "RS256",
                "kid", keyId,
                "n", encoder.encodeToString(unsignedBytes(key.getModulus())),
                "e", encoder.encodeToString(unsignedBytes(key.getPublicExponent())));
    }

    private static byte[] unsignedBytes(BigInteger value) {
        byte[] bytes = value.toByteArray();
        return bytes[0] == 0 ? Arrays.copyOfRange(bytes, 1, bytes.length) : bytes;
    }

}

