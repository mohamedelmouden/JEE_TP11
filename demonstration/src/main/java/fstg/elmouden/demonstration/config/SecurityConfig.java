package fstg.elmouden.demonstration.config;



import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import fstg.elmouden.demonstration.services.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Slf4j
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    // 1. Encodeur de mots de passe BCrypt (force 12 recommandée)

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }


    // 2. Pont entre Spring Security et notre UserDetailsService

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        provider.setHideUserNotFoundExceptions(false); // affiche UsernameNotFoundException au lieu de BadCredentialsException
        return provider;
    }


    // 3. Handler personnalisé : succès de connexion

    @Bean
    public AuthenticationSuccessHandler successHandler() {
        return (request, response, authentication) -> {
            String username = authentication.getName();
            String roles = authentication.getAuthorities().toString();
            log.info("Connexion réussie — utilisateur : '{}' | rôles : {}", username, roles);

            // Redirection selon le rôle
            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

            if (isAdmin) {
                response.sendRedirect("/admin/dashboard");
            } else {
                response.sendRedirect("/home");
            }
        };
    }


    // 4. Handler personnalisé : échec de connexion

    @Bean
    public AuthenticationFailureHandler failureHandler() {
        return (request, response, exception) -> {
            log.warn(" Échec de connexion — raison : {}", exception.getMessage());
            response.sendRedirect("/login?error=true");
        };
    }


    // 5. Chaîne de filtres de sécurité principale
    //
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // --- Autorisation des routes ---
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/register", "/css/**", "/js/**", "/images/**").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/user/**").hasAnyRole("USER", "ADMIN")
                        .anyRequest().authenticated()
                )

                // --- Fournisseur d'authentification ---
                .authenticationProvider(authenticationProvider())

                // --- Formulaire de login ---
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("username")
                        .passwordParameter("password")
                        .successHandler(successHandler())
                        .failureHandler(failureHandler())
                        .permitAll()
                )

                // --- Déconnexion ---
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .invalidateHttpSession(true)      // détruit la session
                        .deleteCookies("JSESSIONID")      // supprime le cookie de session
                        .clearAuthentication(true)
                        .permitAll()
                )

                // --- Protection CSRF (activée par défaut, bonne pratique) ---
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/api/**") // désactiver uniquement pour les endpoints REST si nécessaire
                )

                // --- Gestion des erreurs d'accès ---
                .exceptionHandling(ex -> ex
                        .accessDeniedPage("/403")
                );

        return http.build();
    }
}
