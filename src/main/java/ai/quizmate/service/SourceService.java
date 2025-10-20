package ai.quizmate.service;

import ai.quizmate.model.entity.Source;
import ai.quizmate.repository.SourceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service for managing document sources.
 * Tracks which sources have been ingested into the system.
 */
@Service
public class SourceService {

    private final SourceRepository sourceRepository;

    public SourceService(SourceRepository sourceRepository) {
        this.sourceRepository = sourceRepository;
    }

    /**
     * Get all source names, sorted alphabetically.
     * Used to populate dropdowns in the UI.
     */
    public List<String> getAllSourceNames() {
        return sourceRepository.findAllSourceNames();
    }

    /**
     * Register a new source after successful ingestion.
     * Only saves if the source doesn't already exist.
     * 
     * @param name The source name
     * @param originalFilename The original file name
     * @param fileType The file type (pdf, md)
     */
    @Transactional
    public void registerSource(String name, String originalFilename, String fileType) {
        if (!sourceRepository.existsByName(name)) {
            Source source = new Source(name, originalFilename, fileType);
            sourceRepository.save(source);
        }
    }

    /**
     * Check if a source exists.
     */
    public boolean sourceExists(String name) {
        return sourceRepository.existsByName(name);
    }

    /**
     * Find a source by name.
     */
    public Optional<Source> findByName(String name) {
        return sourceRepository.findByName(name);
    }

    /**
     * Get all sources with full details.
     */
    public List<Source> getAllSources() {
        return sourceRepository.findAll();
    }

    /**
     * Delete a source.
     * Note: This only removes from the database, not from Qdrant.
     */
    @Transactional
    public void deleteSource(String name) {
        sourceRepository.findByName(name).ifPresent(sourceRepository::delete);
    }
}
