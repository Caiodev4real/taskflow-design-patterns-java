package br.com.taskflow.taskflow_api.service;

import br.com.taskflow.taskflow_api.dto.AuthDtos.*;
import br.com.taskflow.taskflow_api.model.UserAccount;
import br.com.taskflow.taskflow_api.repository.UserAccountRepository;
import br.com.taskflow.taskflow_api.security.SecurityConfig;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private static final long EXPIRY_SECONDS=1800;
    private final UserAccountRepository users;
    private final PasswordEncoder passwords;
    private final JwtEncoder jwt;
    private final String dummyHash;

    public AuthService(UserAccountRepository users, PasswordEncoder passwords, JwtEncoder jwt){
        this.users=users;this.passwords=passwords;this.jwt=jwt;
        dummyHash=passwords.encode(UUID.randomUUID().toString());
    }
    private static String email(String input){return input.strip().toLowerCase(Locale.ROOT);}
    private static boolean validBytes(String password){return password.getBytes(StandardCharsets.UTF_8).length<=72;}
    private AuthResponse issue(UserAccount user){
        Instant now=Instant.now();
        var claims=JwtClaimsSet.builder().issuer(SecurityConfig.ISSUER).subject(user.getId())
            .issuedAt(now).expiresAt(now.plusSeconds(EXPIRY_SECONDS)).id(UUID.randomUUID().toString()).build();
        var header=JwsHeader.with(MacAlgorithm.HS256).build();
        return new AuthResponse(jwt.encode(JwtEncoderParameters.from(header,claims)).getTokenValue(),"Bearer",EXPIRY_SECONDS,UserProfile.from(user));
    }
    @Transactional
    public AuthResponse register(RegisterRequest request){
        String normalized=email(request.email());
        if(!validBytes(request.password()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Senha excede o limite de 72 bytes.");
        if(users.existsByEmail(normalized))throw new ResponseStatusException(HttpStatus.CONFLICT,"Não foi possível cadastrar esta conta.");
        try {
            return issue(users.saveAndFlush(new UserAccount(request.displayName().strip(),normalized,passwords.encode(request.password()))));
        } catch(DataIntegrityViolationException e){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Não foi possível cadastrar esta conta.");
        }
    }
    @Transactional(readOnly=true)
    public AuthResponse login(LoginRequest request){
        var account=users.findByEmail(email(request.email()));
        String hash=account.map(UserAccount::getPasswordHash).orElse(dummyHash);
        if(!validBytes(request.password())||!passwords.matches(request.password(),hash)||account.isEmpty())
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Credenciais inválidas.");
        return issue(account.get());
    }
}
