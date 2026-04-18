package sim.SimTchad.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import sim.SimTchad.model.Personnel;
import sim.SimTchad.repository.PersonnelRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import javax.crypto.spec.SecretKeySpec;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration}")
    private long expirationTime;
    @Autowired
    PersonnelRepository personnelRepository;

    // public String generateToken(String username) {
    //     Map<String, Object> claims = new HashMap<>();
    //     return createToken(claims, username);
    // }
    public String generateToken(Personnel personnel) {
        Personnel ac = personnelRepository.findByEmail(personnel.getEmail());
        Map<String, Object> claims = new HashMap<>();
        claims.put("idPersonnel", ac.getIdPersonnel());
        claims.put("nomPersonnel", ac.getNomPersonnel());
        claims.put("telephone", ac.getTelephone());
        claims.put("whatsApp", ac.getWhatsApp());
        claims.put("adresse", ac.getAdresse());
        claims.put("localite", ac.getLocalite());
        claims.put("role", ac.getRole());
        // System.out.println("Claims generer : " + claims);
        return createToken(claims, personnel.getCodePersonnel());
    }

    private String createToken(Map<String, Object> claims, String subject) {
        // System.out.println("Claims ajoutés : " + claim!s);
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(getSignKey(), SignatureAlgorithm.HS256).compact();

    }

    private Key getSignKey() {
        byte[] keyBytes = secretKey.getBytes();
        return new SecretKeySpec(keyBytes, SignatureAlgorithm.HS256.getJcaName());
    }

    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .setSigningKey(getSignKey())
                .parseClaimsJws(token)
                .getBody();
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    // Extraire les informations personnalisées (nom, téléphone, etc.)
    public Map<String, Object> extractAdditionalInfo(String token) {
        final Claims claims = extractAllClaims(token);
        Map<String, Object> additionalInfo = new HashMap<>();
        additionalInfo.put("idPersonnel", claims.get("idPersonnel"));
        additionalInfo.put("nomPersonnel", claims.get("nomPersonnel"));
        additionalInfo.put("telephone", claims.get("telephone"));
        additionalInfo.put("whatsApp", claims.get("whatsApp"));
        additionalInfo.put("adresse", claims.get("adresse"));
        additionalInfo.put("localite", claims.get("localite"));
        additionalInfo.put("role", claims.get("role"));

        System.out.println("JWT Claims: " + claims);
        System.out.println("Extracted Info: " + additionalInfo);

        return additionalInfo;
    }

}
