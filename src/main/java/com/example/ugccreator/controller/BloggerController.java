package com.example.ugccreator.controller;

// ============================================
// CONTROLLER (КОНТРОЛЛЕР) - BloggerController
// ============================================
// REST API для работы с блогерами.
// Принимает HTTP-запросы, делегирует логику сервису, возвращает DTO.
// @RestController = @Controller + @ResponseBody (все методы возвращают JSON).
// @RequestMapping - базовый путь для всех эндпоинтов этого контроллера.

import com.example.ugccreator.dto.BloggerRequestDTO;
import com.example.ugccreator.dto.BloggerResponseDTO;
import com.example.ugccreator.service.BloggerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// @RestController - контроллер, все методы возвращают JSON
@RestController
// @RequestMapping - все эндпоинты начинаются с /api/bloggers
@RequestMapping("/api/bloggers")
@RequiredArgsConstructor
public class BloggerController {

    private final BloggerService bloggerService;

    // -----------------------------------------------
    // GET /api/bloggers — получение всех блогеров
    // -----------------------------------------------
    // Параметры пагинации передаются в URL: ?page=0&size=10&sort=nickname,asc
    // @PageableDefault - значения по умолчанию если параметры не переданы
    /**
     * Получение списка блогеров с пагинацией и сортировкой.
     * Параметры фильтрации (необязательные): nickname, platform, minFollowers.
     * Пример: GET /api/bloggers?nickname=alex&page=0&size=5&sort=followerCount,desc
     */
    @GetMapping
    public ResponseEntity<Page<BloggerResponseDTO>> getAll(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable,
            @RequestParam(required = false) String nickname,
            @RequestParam(required = false) String platform,
            @RequestParam(required = false) Integer minFollowers) {

        // Если передан параметр фильтрации — используем соответствующий метод сервиса
        if (nickname != null) {
            return ResponseEntity.ok(bloggerService.findByNickname(nickname, pageable));
        }
        if (platform != null) {
            return ResponseEntity.ok(bloggerService.findByPlatform(platform, pageable));
        }
        if (minFollowers != null) {
            return ResponseEntity.ok(bloggerService.findByMinFollowers(minFollowers, pageable));
        }
        return ResponseEntity.ok(bloggerService.findAll(pageable));
    }

    // -----------------------------------------------
    // GET /api/bloggers/{id} — получение блогера по ID
    // -----------------------------------------------
    // @PathVariable - извлекает {id} из URL
    /**
     * Получение блогера по ID.
     * Пример: GET /api/bloggers/1
     */
    @GetMapping("/{id}")
    public ResponseEntity<BloggerResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(bloggerService.findById(id));
    }

    // -----------------------------------------------
    // POST /api/bloggers — создание блогера
    // -----------------------------------------------
    // @RequestBody - десериализует JSON из тела запроса в DTO
    // @Valid - запускает валидацию полей DTO (аннотации @NotBlank, @Min и т.д.)
    /**
     * Создание нового блогера.
     * Пример тела запроса: {"nickname": "alex", "platform": "YouTube", "followerCount": 50000}
     */
    @PostMapping
    public ResponseEntity<BloggerResponseDTO> create(@Valid @RequestBody BloggerRequestDTO dto) {
        // 201 Created — стандартный HTTP-статус для успешного создания ресурса
        return ResponseEntity.status(HttpStatus.CREATED).body(bloggerService.create(dto));
    }

    // -----------------------------------------------
    // PUT /api/bloggers/{id} — обновление блогера
    // -----------------------------------------------
    /**
     * Полное обновление данных блогера по ID.
     * Пример: PUT /api/bloggers/1
     */
    @PutMapping("/{id}")
    public ResponseEntity<BloggerResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody BloggerRequestDTO dto) {
        return ResponseEntity.ok(bloggerService.update(id, dto));
    }

    // -----------------------------------------------
    // DELETE /api/bloggers/{id} — удаление блогера
    // -----------------------------------------------
    /**
     * Удаление блогера по ID.
     * Пример: DELETE /api/bloggers/1
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        bloggerService.delete(id);
        // 204 No Content — стандартный HTTP-статус для успешного удаления (тело пустое)
        return ResponseEntity.noContent().build();
    }
}
