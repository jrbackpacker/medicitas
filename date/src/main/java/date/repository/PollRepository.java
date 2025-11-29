package date.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import date.model.Poll;

@Repository
public interface PollRepository extends JpaRepository<Poll, Long> {
    // Al extender de JpaRepository<Poll, Long>, 
    // Spring ya sabe que gestiona "Polls" y que la ID es de tipo "Long".
}