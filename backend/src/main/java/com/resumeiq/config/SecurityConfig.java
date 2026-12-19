package com.resumeiq.config;

import com.resumeiq.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

@Configuration
public class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
    @Bean SessionTokens sessionTokens() { return new SessionTokens(); }

    @Bean SecurityFilterChain security(HttpSecurity http, UserRepository users, SessionTokens tokens)
            throws Exception {
        // Bearer auth only: no session cookie or browser-automatically attached credentials.
        return http.cors(org.springframework.security.config.Customizer.withDefaults())
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(e -> e.authenticationEntryPoint((req, res, ex) -> {
                res.setStatus(401); res.setContentType("application/json");
                res.getWriter().write("{\"message\":\"Sign in first.\"}");
            }))
            .addFilterBefore(new OncePerRequestFilter() {
                @Override protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res,
                        FilterChain chain) throws ServletException, IOException {
                    Long id = tokens.resolve(req.getHeader("Authorization"));
                    if (id != null) users.findById(id).ifPresent(u -> {
                        var auth = new UsernamePasswordAuthenticationToken(u.id.toString(), null,
                            List.of(new SimpleGrantedAuthority("ROLE_" + u.role)));
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    });
                    chain.doFilter(req, res);
                }
            }, UsernamePasswordAuthenticationFilter.class)
            .authorizeHttpRequests(a -> a
                .requestMatchers(HttpMethod.GET, "/api/jobs").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/guest-analysis", "/api/auth/register", "/api/auth/login").permitAll()
                .requestMatchers("/api/auth/me", "/api/auth/logout").authenticated()
                .requestMatchers("/api/resumes", "/api/resumes/**", "/api/analysis", "/api/analysis/**").hasRole("CANDIDATE")
                .requestMatchers("/api/jobs", "/api/jobs/**", "/api/dashboard").hasRole("RECRUITER")
                .anyRequest().denyAll()).build();
    }

    /** Short-lived opaque bearer credentials for the single-instance local demo.
     *  Only a digest is retained. Restarting the backend invalidates all sessions.
     */
    public static final class SessionTokens {
        private final SecureRandom random = new SecureRandom();
        private final Map<String, Session> sessions = new ConcurrentHashMap<>();
        private record Session(Long userId, Instant expiresAt) {}

        public String issue(Long id) {
            Instant now = Instant.now();
            sessions.entrySet().removeIf(e -> !e.getValue().expiresAt().isAfter(now));
            byte[] bytes = new byte[32]; random.nextBytes(bytes);
            String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            sessions.put(digest(token), new Session(id, now.plusSeconds(3600)));
            return token;
        }

        public Long resolve(String authorization) {
            String key = key(authorization);
            if (key == null) return null;
            Session session = sessions.get(key);
            if (session == null) return null;
            if (!session.expiresAt().isAfter(Instant.now())) {
                sessions.remove(key, session); return null;
            }
            return session.userId();
        }

        public void revoke(String authorization) {
            String key = key(authorization);
            if (key != null) sessions.remove(key);
        }

        private String key(String authorization) {
            if (authorization == null || !authorization.startsWith("Bearer ")) return null;
            String token = authorization.substring(7);
            return token.matches("[A-Za-z0-9_-]{43}") ? digest(token) : null;
        }

        private String digest(String token) {
            try {
                return Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
            } catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
        }
    }
}
