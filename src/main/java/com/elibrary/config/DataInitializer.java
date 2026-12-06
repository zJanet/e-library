package com.elibrary.config;

import com.elibrary.domain.Publication;
import com.elibrary.domain.PublicationType;
import com.elibrary.repository.PublicationRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedDatabase(PublicationRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.saveAll(List.of(
                        new Publication("Clean Architecture", "Robert C. Martin", PublicationType.BOOK,
                                "978-0134494166", "A Craftsman's Guide to Software Structure and Design.",
                                LocalDate.of(2017, 9, 20), 3),
                        new Publication("Designing Data-Intensive Applications", "Martin Kleppmann", PublicationType.BOOK,
                                "978-1449373320", "The Big Ideas Behind Reliable, Scalable, and Maintainable Systems.",
                                LocalDate.of(2017, 3, 16), 1),
                        new Publication("IEEE Software - Vol. 41", "IEEE Computer Society", PublicationType.JOURNAL,
                                "0740-7459", "Peer-reviewed articles on modern software engineering practices.",
                                LocalDate.of(2024, 1, 15), 5)
                ));
            }
        };
    }
}
