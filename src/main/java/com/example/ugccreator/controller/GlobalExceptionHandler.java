package com.example.ugccreator.controller;

// ============================================
// EXCEPTION HANDLER - GlobalExceptionHandler
// ============================================
// Централизованная обработка всех ошибок приложения.
// Без этого класса Spring вернул бы клиенту страшный HTML со стектрейсом.
// @ControllerAdvice - перехватывает исключения из ВСЕХ контроллеров.
// @ExceptionHandler - указывает какой тип исключения обрабатывает метод.

import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
// @RestControllerAdvice = @ControllerAdvice + @ResponseBody (ответ всегда в JSON)
@RestControllerAdvice
public class GlobalExceptionHandler {

    // -----------------------------------------------
    // 404 Not Found — сущность не найдена в БД
    // -----------------------------------------------
    // Срабатывает когда сервис выбрасывает EntityNotFoundException
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleEntityNotFound(EntityNotFoundException ex) {
        log.warn("Сущность не найдена: {}", ex.getMessage());
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    // -----------------------------------------------
    // 400 Bad Request — нарушение бизнес-правил
    // -----------------------------------------------
    // Срабатывает когда сервис выбрасывает IllegalArgumentException
    // (недостаточно подписчиков, дубликат никнейма и т.д.)
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        log.warn("Ошибка бизнес-логики: {}", ex.getMessage());
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    // -----------------------------------------------
    // 400 Bad Request — ошибки валидации @Valid
    // -----------------------------------------------
    // Срабатывает когда входящий DTO не прошёл валидацию (@NotBlank, @Email и т.д.)
    // Собираем все ошибки по полям в один ответ
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        log.warn("Ошибка валидации: {}", ex.getMessage());
        // Собираем ошибки: имя поля → сообщение об ошибке
        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Ошибка валидации");
        body.put("fields", fieldErrors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // -----------------------------------------------
    // 500 Internal Server Error — непредвиденные ошибки
    // -----------------------------------------------
    // Перехватывает все остальные исключения, чтобы клиент не видел стектрейс
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneral(Exception ex) {
        log.error("Непредвиденная ошибка: {}", ex.getMessage(), ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Внутренняя ошибка сервера");
    }

    // -----------------------------------------------
    // Вспомогательный метод: формирование тела ответа
    // -----------------------------------------------
    /** Создаёт стандартный JSON-ответ с ошибкой */
    private ResponseEntity<Map<String, Object>> buildResponse(HttpStatus status, String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("error", message);
        return ResponseEntity.status(status).body(body);
    }
}
