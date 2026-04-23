package com.example.ugccreator.repository;

// ============================================
// REPOSITORY (РЕПОЗИТОРИЙ) - BloggerRepository
// ============================================
// Интерфейс для работы с таблицей "bloggers" в базе данных.
// Spring Data JPA автоматически создаёт реализацию этого интерфейса —
// нам не нужно писать SQL вручную для стандартных операций.
// JpaRepository<Blogger, Long> даёт нам "из коробки":
//   save(), findById(), findAll(), deleteById(), count() и др.

import com.example.ugccreator.entity.Blogger;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

// @Repository - помечает интерфейс как компонент слоя доступа к данным
@Repository
public interface BloggerRepository extends JpaRepository<Blogger, Long> {

    // Spring Data JPA генерирует SQL по имени метода:
    // findBy + Nickname + ContainingIgnoreCase → WHERE LOWER(nickname) LIKE LOWER('%value%')
    /** Поиск блогеров по никнейму (без учёта регистра, частичное совпадение) */
    Page<Blogger> findByNicknameContainingIgnoreCase(String nickname, Pageable pageable);

    // findBy + Platform + IgnoreCase → WHERE LOWER(platform) = LOWER('value')
    /** Поиск блогеров по платформе (YouTube, Instagram, TikTok и т.д.) */
    Page<Blogger> findByPlatformIgnoreCase(String platform, Pageable pageable);

    // @Query - кастомный JPQL-запрос (JPQL работает с классами Java, а не с таблицами SQL)
    // :minFollowers - именованный параметр, передаётся через @Param
    /** Поиск блогеров с количеством подписчиков не меньше указанного */
    @Query("SELECT b FROM Blogger b WHERE b.followerCount >= :minFollowers")
    Page<Blogger> findByFollowerCountGreaterThanEqual(@Param("minFollowers") Integer minFollowers, Pageable pageable);

    /** Проверка существования блогера с таким никнеймом (для валидации уникальности) */
    boolean existsByNickname(String nickname);
}
