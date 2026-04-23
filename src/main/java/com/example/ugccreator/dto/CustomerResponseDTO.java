package com.example.ugccreator.dto;

// ============================================
// DTO (DATA TRANSFER OBJECT) - CustomerResponseDTO
// ============================================
// Объект для отправки данных заказчика клиенту (ответ API).
// Не содержит список кампаний — чтобы не перегружать ответ.

// === LOMBOK АННОТАЦИИ ===
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerResponseDTO {

    /** Уникальный идентификатор заказчика */
    private Long id;

    /** Название компании */
    private String companyName;

    /** Email заказчика */
    private String email;

    /** Описание компании */
    private String description;
}
