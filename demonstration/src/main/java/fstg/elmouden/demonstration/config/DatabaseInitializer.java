package fstg.elmouden.demonstration.config;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import fstg.elmouden.demonstration.entities.Role;
import fstg.elmouden.demonstration.entities.User;
import fstg.elmouden.demonstration.repositories.RoleRepository;
import fstg.elmouden.demonstration.repositories.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DatabaseInitializer {

    private final RoleRepository roleRepo;
    private final UserRepository userRepo;
    private final BCryptPasswordEncoder encoder;

    @Bean
    CommandLineRunner init() {
        return args -> {

            
            // 1. Initialisation des rôles (seulement s'ils n'existent pas)
            
            Role adminRole = createRoleIfNotExists("ROLE_ADMIN");
            Role userRole  = createRoleIfNotExists("ROLE_USER");
            Role modRole   = createRoleIfNotExists("ROLE_MODERATOR");

            
            // 2. Initialisation des utilisateurs (seulement s'ils n'existent pas)
            
            createUserIfNotExists("admin",     "Admin@2024!",  true,  List.of(adminRole, userRole));
            createUserIfNotExists("moderator", "Modo@2024!",   true,  List.of(modRole, userRole));
            createUserIfNotExists("user",      "User@2024!",   true,  List.of(userRole));
            createUserIfNotExists("inactive",  "Inactive@123", false, List.of(userRole)); // compte désactivé

            log.info(" Initialisation de la base de données terminée.");
        };
    }

    
    // Méthode utilitaire : créer un rôle seulement s'il n'existe pas
    
    private Role createRoleIfNotExists(String name) {
        return roleRepo.findByName(name).orElseGet(() -> {
            Role role = roleRepo.save(new Role(name));
            log.info(" Rôle créé : {}", name);
            return role;
        });
    }

    
    // Méthode utilitaire : créer un utilisateur seulement s'il n'existe pas
    
    private void createUserIfNotExists(String username, String rawPassword,
                                       boolean active, List<Role> roles) {
        if (userRepo.existsByUsername(username)) {
            log.info("  Utilisateur '{}' déjà existant, ignoré.", username);
            return;
        }

        User user = User.builder()
                .username(username)
                .password(encoder.encode(rawPassword))
                .active(active)
                .roles(roles)
                .build();

        userRepo.save(user);
        log.info("Utilisateur créé : '{}' | actif : {} | rôles : {}",
                username, active,
                roles.stream().map(Role::getName).toList());
    }
}
