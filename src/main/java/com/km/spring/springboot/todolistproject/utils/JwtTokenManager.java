package com.km.spring.springboot.todolistproject.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.km.spring.springboot.todolistproject.configuration.JwtProperties;
import com.km.spring.springboot.todolistproject.entity.UserEntity;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Date;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtTokenManager {
    private final JwtProperties jwtProperties;

    public String generateToken(UserEntity user) {

        final String username = user.getUsername();

        //@formatter:off
        return JWT.create()
                .withSubject(username)
                .withClaim("userId", user.getId())
                .withClaim("email", user.getEmail())
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + jwtProperties.getExpiration()))
                .sign(Algorithm.HMAC256(jwtProperties.getSecret().getBytes()));
        //@formatter:on
    }

    public String getUsernameFromToken(String token) {
        try{
            final DecodedJWT decodedJWT = getDecodedJWT(token);
            return decodedJWT.getSubject();
        } catch (Exception e) {
            log.error("JWT verification failed: {}", e.getMessage());
            throw new IllegalArgumentException("Invalid JWT");
        }
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        try{
            String username = getUsernameFromToken(token);
            return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isTokenExpired(String token) {
        final Date expirationDateFromToken = getExpirationDateFromToken(token);
        return expirationDateFromToken.before(new Date());
    }

    private Date getExpirationDateFromToken(String token) {
        final DecodedJWT decodedJWT = getDecodedJWT(token);
        return decodedJWT.getExpiresAt();
    }

    private DecodedJWT getDecodedJWT(String token) {
        final JWTVerifier jwtVerifier = JWT.require(Algorithm.HMAC256(jwtProperties
                .getSecret().getBytes())).build();

        return jwtVerifier.verify(token);
    }
}
