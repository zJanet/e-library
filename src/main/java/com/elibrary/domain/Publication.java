package com.elibrary.domain;

import com.elibrary.exception.BusinessRuleException;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "publications")
public class Publication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String author;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PublicationType type;

    @Column(unique = true)
    private String isbnOrIssn;

    @Column(length = 1000)
    private String description;

    private LocalDate publishedDate;

    @Column(nullable = false)
    private int totalCopies;

    @Column(nullable = false)
    private int availableCopies;

    protected Publication() {}

    public Publication(String title, String author, PublicationType type, String isbnOrIssn,
                       String description, LocalDate publishedDate, int totalCopies) {
        if (totalCopies < 0) {
            throw new IllegalArgumentException("Total copies cannot be negative");
        }
        this.title = title;
        this.author = author;
        this.type = type;
        this.isbnOrIssn = isbnOrIssn;
        this.description = description;
        this.publishedDate = publishedDate;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
    }

    public void borrowCopy() {
        if (this.availableCopies <= 0) {
            throw new BusinessRuleException("No available copies left for publication: " + this.title);
        }
        this.availableCopies--;
    }

    public void returnCopy() {
        if (this.availableCopies >= this.totalCopies) {
            throw new BusinessRuleException("All copies are already returned for publication: " + this.title);
        }
        this.availableCopies++;
    }

    // Getters
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public PublicationType getType() { return type; }
    public String getIsbnOrIssn() { return isbnOrIssn; }
    public String getDescription() { return description; }
    public LocalDate getPublishedDate() { return publishedDate; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }
}
