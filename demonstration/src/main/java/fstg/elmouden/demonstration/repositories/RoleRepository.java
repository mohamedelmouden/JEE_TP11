package fstg.elmouden.demonstration.repositories;



import fstg.elmouden.demonstration.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    // Chercher un rôle par son nom (ex: "ROLE_ADMIN")
    Optional<Role> findByName(String name);

    // Vérifier si un rôle existe déjà
    boolean existsByName(String name);

    // Chercher plusieurs rôles par leurs noms (utile pour assigner plusieurs rôles d'un coup)
    List<Role> findByNameIn(List<String> names);
}
