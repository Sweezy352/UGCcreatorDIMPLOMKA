package com.example.ugccreator.mapper;

// ============================================
// MAPPER (МАППЕР) - BloggerMapper
// ============================================
// Отвечает за преобразование между Entity Blogger и DTO.
// Ручной маппер — без MapStruct, всё явно и понятно.
// @Component - Spring создаёт один экземпляр этого класса и управляет им (Singleton).
// Сервисы получают маппер через @Autowired / конструктор.

import com.example.ugccreator.dto.BloggerRequestDTO;
import com.example.ugccreator.dto.BloggerResponseDTO;
import com.example.ugccreator.entity.Blogger;
import org.springframework.stereotype.Component;

// @Component - регистрирует класс как Spring-бин, доступный для внедрения зависимостей
@Component
public class BloggerMapper {

    // -----------------------------------------------
    // toEntity: RequestDTO → Entity
    // -----------------------------------------------
    // Используется при создании нового блогера (POST).
    // ID не устанавливаем — его сгенерирует база данных.
    /** Преобразует входящий DTO в сущность Blogger для сохранения в БД */
    public Blogger toEntity(BloggerRequestDTO dto) {
        Blogger blogger = new Blogger();
        blogger.setNickname(dto.getNickname());
        blogger.setPlatform(dto.getPlatform());
        blogger.setFollowerCount(dto.getFollowerCount());
        blogger.setBio(dto.getBio());
        return blogger;
    }

    // -----------------------------------------------
    // toResponseDTO: Entity → ResponseDTO
    // -----------------------------------------------
    // Используется перед отправкой данных клиенту (GET, POST, PUT).
    // Список applications не включаем — избегаем лишней нагрузки.
    /** Преобразует сущность Blogger в DTO для отправки клиенту */
    public BloggerResponseDTO toResponseDTO(Blogger blogger) {
        return BloggerResponseDTO.builder()
                .id(blogger.getId())
                .nickname(blogger.getNickname())
                .platform(blogger.getPlatform())
                .followerCount(blogger.getFollowerCount())
                .bio(blogger.getBio())
                .build();
    }

    // -----------------------------------------------
    // updateEntity: RequestDTO → существующий Entity
    // -----------------------------------------------
    // Используется при обновлении блогера (PUT).
    // Обновляем поля существующего объекта, не создавая новый —
    // так JPA корректно выполнит UPDATE вместо INSERT.
    /** Обновляет поля существующей сущности Blogger данными из DTO */
    public void updateEntity(Blogger blogger, BloggerRequestDTO dto) {
        blogger.setNickname(dto.getNickname());
        blogger.setPlatform(dto.getPlatform());
        blogger.setFollowerCount(dto.getFollowerCount());
        blogger.setBio(dto.getBio());
    }
}
