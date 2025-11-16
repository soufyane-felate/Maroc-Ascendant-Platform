package org.example.morocco_ascendant_platform.dto;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@AllArgsConstructor
@NoArgsConstructor
@Data
public class NewsDto {
    private Long id;
    private String title;
    @Column(columnDefinition = "TEXT")
    private String content;
    private String category;
    private LocalDateTime createdAt = LocalDateTime.now();
    private String author;
}
