package fstg.elmouden.demonstration.services;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import fstg.elmouden.demonstration.entities.User;
import fstg.elmouden.demonstration.repositories.UserRepository;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        log.info("Tentative de connexion pour l'utilisateur : {}", username);

        User user = userRepository.findByUsernameWithRoles(username)
                .orElseThrow(() -> {
                    log.warn("Utilisateur introuvable : {}", username);
                    return new UsernameNotFoundException(
                            "Aucun compte trouvé avec le nom d'utilisateur : " + username
                    );
                });

        if (!user.isActive()) {
            log.warn("Compte désactivé pour l'utilisateur : {}", username);
            throw new DisabledException("Le compte de l'utilisateur '" + username + "' est désactivé.");
        }

        List<SimpleGrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.getName()))
                .collect(Collectors.toList());

        log.info("Utilisateur '{}' chargé avec les rôles : {}", username,
                authorities.stream().map(SimpleGrantedAuthority::getAuthority).collect(Collectors.joining(", ")));

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                user.isActive(),   // enabled
                true,              // accountNonExpired
                true,              // credentialsNonExpired
                true,              // accountNonLocked
                authorities
        );
    }
}