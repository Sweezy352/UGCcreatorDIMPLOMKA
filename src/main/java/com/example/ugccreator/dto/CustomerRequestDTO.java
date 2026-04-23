package com.example.ugccreator.dto;

// ============================================
// DTO (DATA TRANSFER OBJECT) - CustomerRequestDTO
// ============================================
// Объект для приёма данных от клиента при создании/обновлении заказчика.
// Содержит валидацию: email должен быть корректным, companyName — непустым.

// === LOMBOK АННОТАЦИИ ===
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// === ВАЛИДАЦИЯ ===
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerRequestDTO {

    /** Название компании — обязательное поле */
    @NotBlank(message = "Название компании не может быть пустым")
    private String companyName;

    // @Email - проверяет что строка соответствует формату email (содержит @ и домен)
    /** Email заказчика — обязательное поле, должен быть корректным адресом */
    @NotBlank(message = "Email не может быть пустым")
    @Email(message = "Некорректный формат email")
    private String email;

    /** Описание компании — необязательное поле */
    private String description;
}
