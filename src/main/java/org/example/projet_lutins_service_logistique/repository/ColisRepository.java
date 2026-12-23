package org.example.projet_lutins_service_logistique.repository;

import org.example.projet_lutins_service_logistique.entite.Colis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ColisRepository extends JpaRepository<Colis, Long> {

    Optional<Colis> findByIdCommande(Long idCommande);

    boolean existsByIdCommande(Long idCommande);
}
