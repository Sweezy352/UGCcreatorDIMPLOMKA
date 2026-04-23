package com.example.ugccreator.dto;

// ============================================
// DTO (DATA TRANSFER OBJECT) - BloggerResponseDTO
// ============================================
// Объект для отправки данных блогера клиенту (ответ API).
// Не содержит список откликов (applications) — чтобы не перегружать ответ.
// Маппер преобразует Entity Blogger → BloggerResponseDTO перед отправкой.

// === LOMBOK АННОТАЦИИ ===
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// @Data - геттеры, сеттеры, equals, hashCode, toString
@Data
@NoArgsConstructor
@AllArgsConstructor
// @Builder - удобное создание объекта в маппере: BloggerResponseDTO.builder().id(1L).build()
@Builder
public class BloggerResponseDTO {

    /** Уникальный идентификатор блогера */
    private Long id;

    /** Никнейм блогера */
    private String nickname;

    /** Платформа блогера */
    private String platform;

    /** Количество подписчиков */
    private Integer followerCount;

    /** Биография блогера */
    private String bio;
}
