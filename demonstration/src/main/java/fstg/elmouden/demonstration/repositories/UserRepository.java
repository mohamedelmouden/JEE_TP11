package fstg.elmouden.demonstration.repositories;



import fstg.elmouden.demonstration.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Chercher un utilisateur par son nom d'utilisateur
    Optional<User> findByUsername(String username);

    // Vérifier si un username existe déjà (utile à l'inscription)
    boolean existsByUsername(String username);

    // Récupérer tous les utilisateurs actifs
    List<User> findByActiveTrue();

    // Récupérer tous les utilisateurs inactifs (comptes désactivés)
    List<User> findByActiveFalse();

    // Recherche personnalisée avec JPQL : charger l'utilisateur avec ses rôles en une seule requête
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.roles WHERE u.username = :username")
    Optional<User> findByUsernameWithRoles(@Param("username") String username);
}
