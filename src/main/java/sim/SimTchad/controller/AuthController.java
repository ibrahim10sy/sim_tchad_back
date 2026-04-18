package sim.SimTchad.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sim.SimTchad.model.Personnel;
import sim.SimTchad.repository.PersonnelRepository;
import sim.SimTchad.service.CodeGenerator;
import sim.SimTchad.util.JwtUtil;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final PersonnelRepository personnelRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    @Autowired
    CodeGenerator codeGenerator;

    @PostMapping("/register")
    @Operation(summary = "Création d'Personnel avec jwt")
    public ResponseEntity<?> register(@RequestBody Personnel personnel) {
        if (personnelRepository.findByEmail(personnel.getEmail()) != null) {
            return ResponseEntity.badRequest().body("un Personnel existe déjà avec le même email");
        }

        String codes = codeGenerator.genererCode();
        personnel.setCodePersonnel(codes);
        personnel.setDateAjout(codeGenerator.genereateDate());
        personnel.setPassword(passwordEncoder.encode(personnel.getPassword()));
        return ResponseEntity.ok(personnelRepository.save(personnel));
    }

    @PostMapping("/login")
    @Operation(summary = "Authentification d'Personnel avec jwt")
    public ResponseEntity<?> login(@RequestBody Personnel personnel) {
        try {
            Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(personnel.getEmail(), personnel.getPassword()));
            if (authentication.isAuthenticated()) {
                Map<String, Object> authData = new HashMap<>();
                authData.put("token", jwtUtil.generateToken(personnel));
                authData.put("type", "Bearer");
                // Personnel.toString();
                return ResponseEntity.ok(authData);
            }
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Email ou mot de passe incorrect");
        } catch (AuthenticationException e) {
            log.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Email ou mot de passe incorrect");
        }
    }
}
