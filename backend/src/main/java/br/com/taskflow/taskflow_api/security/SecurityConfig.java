package br.com.taskflow.taskflow_api.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    public static final String ISSUER="taskflow-api";

    @Bean PasswordEncoder passwordEncoder(){ return new BCryptPasswordEncoder(12); }

    @Bean SecretKey jwtKey(@Value("${taskflow.jwt.secret:}") String configured){
        byte[] bytes;
        if(configured.isBlank()){
            // Chave efêmera para desenvolvimento local. Nunca é escrita em disco.
            bytes=new byte[32];
            new SecureRandom().nextBytes(bytes);
        }else{
            bytes=Base64.getDecoder().decode(configured);
            if(bytes.length<32)throw new IllegalArgumentException("TASKFLOW_JWT_SECRET precisa ter pelo menos 32 bytes.");
        }
        return new SecretKeySpec(bytes,"HmacSHA256");
    }
    @Bean JwtEncoder jwtEncoder(SecretKey key){
        return new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }
    @Bean JwtDecoder jwtDecoder(SecretKey key){
        var decoder=NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(ISSUER));
        return decoder;
    }
    @Bean SecurityFilterChain securityFilterChain(HttpSecurity http)throws Exception{
        // A API só aceita Bearer explícito, sem cookies de autenticação.
        http.csrf(csrf->csrf.disable())
            .sessionManagement(sm->sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .requestCache(cache->cache.disable())
            .authorizeHttpRequests(auth->auth
                .requestMatchers(HttpMethod.POST,"/api/auth/register","/api/auth/login").permitAll()
                .anyRequest().authenticated())
            .oauth2ResourceServer(oauth->oauth.jwt(Customizer.withDefaults()));
        return http.build();
    }
}
