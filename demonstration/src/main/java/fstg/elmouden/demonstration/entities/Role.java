package fstg.elmouden.demonstration.entities;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "roles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    // Constructeur pratique pour créer un rôle juste avec le nom
    public Role(String name) {
        this.name = name;
    }
}