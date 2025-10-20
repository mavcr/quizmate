package ai.quizmate.repository;

import ai.quizmate.model.entity.Source;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SourceRepository extends JpaRepository<Source, Long> {
    
    /**
     * Find source by name.
     */
    Optional<Source> findByName(String name);
    
    /**
     * Check if source exists by name.
     */
    boolean existsByName(String name);
    
    /**
     * Get all source names, sorted alphabetically.
     */
    @Query("SELECT s.name FROM Source s ORDER BY s.name")
    List<String> findAllSourceNames();
}
