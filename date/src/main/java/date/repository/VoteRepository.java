package date.repository;

import date.model.Vote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VoteRepository extends JpaRepository<Vote, Long> {
    // Busca si existe algún voto para este hueco (Option)
    boolean existsByOptionId(Long optionId);
}