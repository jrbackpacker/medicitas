package date.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import date.model.Option;

@Repository
public interface OptionRepository extends JpaRepository<Option, Long> {
    // Al extender de JpaRepository<Option, Long>, 
    // Spring ya sabe que gestiona "Options" y que la ID es de tipo "Long".
}