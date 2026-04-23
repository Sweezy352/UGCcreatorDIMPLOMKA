package com.example.ugccreator.dto;

// ============================================
// DTO (DATA TRANSFER OBJECT) - BloggerRequestDTO
// ============================================
// Объект для приёма данных от клиента при создании/обновлении блогера.
// Содержит валидацию входных данных — если данные некорректны,
// Spring вернёт ошибку 400 Bad Request с описанием проблемы.
// Entity (Blogger) клиенту напрямую не передаётся — только через DTO.

// === LOMBOK АННОТАЦИИ ===
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// === ВАЛИДАЦИЯ ===
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// @Data - геттеры, сеттеры, equals, hashCode, toString
@Data
// @NoArgsConstructor / @AllArgsConstructor - конструкторы без и со всеми аргументами
@NoArgsConstructor
@AllArgsConstructor
// @Builder - позволяет создавать объект через паттерн Builder: BloggerRequestDTO.builder().nickname("...").build()
@Builder
public class BloggerRequestDTO {

    // @NotBlank - поле не может быть null, пустой строкой или строкой из пробелов
    /** Никнейм блогера — обязательное поле */
    @NotBlank(message = "Никнейм не может быть пустым")
    private String nickname;

    /** Платформа блогера (YouTube, Instagram, TikTok и т.д.) — обязательное поле */
    @NotBlank(message = "Платформа не может быть пустой")
    private String platform;

    // @NotNull - поле не может быть null
    // @Min - минимальное значение (подписчиков не может быть отрицательное число)
    /** Количество подписчиков — обязательное поле, минимум 0 */
    @NotNull(message = "Количество подписчиков обязательно")
    @Min(value = 0, message = "Количество подписчиков не может быть отрицательным")
    private Integer followerCount;

    /** Биография блогера — необязательное поле */
    private String bio;
}
