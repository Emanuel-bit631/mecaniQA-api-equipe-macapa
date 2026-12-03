package br.com.mecaniQA.api.repository;

import br.com.mecaniQA.api.model.Peca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PecaRepository extends JpaRepository<Peca, Long> {

    Optional<Peca> findFirstByCodigoBarrasIgnoreCase(String codigoBarras);
}
