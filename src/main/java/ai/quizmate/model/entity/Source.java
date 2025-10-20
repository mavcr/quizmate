package ai.quizmate.model.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity representing a source document that has been ingested into the system.
 * Tracks which sources are available in Qdrant for filtering.
 */
@Entity
@Table(name = "sources")
public class Source {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String name;
    
    @Column(nullable = false)
    private LocalDateTime ingestedAt;
    
    private String originalFilename;
    
    private String fileType; // pdf, md
    
    // Constructors
    public Source() {
    }
    
    public Source(String name, String originalFilename, String fileType) {
        this.name = name;
        this.originalFilename = originalFilename;
        this.fileType = fileType;
        this.ingestedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public LocalDateTime getIngestedAt() {
        return ingestedAt;
    }
    
    public void setIngestedAt(LocalDateTime ingestedAt) {
        this.ingestedAt = ingestedAt;
    }
    
    public String getOriginalFilename() {
        return originalFilename;
    }
    
    public void setOriginalFilename(String originalFilename) {
        this.originalFilename = originalFilename;
    }
    
    public String getFileType() {
        return fileType;
    }
    
    public void setFileType(String fileType) {
        this.fileType = fileType;
    }
}
