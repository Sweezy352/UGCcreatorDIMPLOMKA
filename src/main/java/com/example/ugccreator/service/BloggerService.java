package com.example.ugccreator.service;

// ============================================
// SERVICE (СЕРВИС) - BloggerService
// ============================================
// Содержит бизнес-логику для работы с блогерами.
// Слой между Controller и Repository:
//   Controller → BloggerService → BloggerRepository
// @Service - регистрирует класс как Spring-бин сервисного слоя.
// @Transactional - все методы выполняются в транзакции БД:
//   если что-то пошло не так — все изменения откатываются.

import com.example.ugccreator.dto.BloggerRequestDTO;
import com.example.ugccreator.dto.BloggerResponseDTO;
import com.example.ugccreator.entity.Blogger;
import com.example.ugccreator.mapper.BloggerMapper;
import com.example.ugccreator.repository.BloggerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// @Slf4j - Lombok генерирует поле log для логирования: log.info(...), log.error(...)
@Slf4j
// @Service - помечает класс как сервисный компонент Spring
@Service
// @RequiredArgsConstructor - Lombok генерирует конструктор для всех final-полей (внедрение зависимостей)
@RequiredArgsConstructor
// @Transactional(readOnly = true) - все методы по умолчанию только читают данные (оптимизация)
// Методы записи переопределяют это аннотацией @Transactional без readOnly
@Transactional(readOnly = true)
public class BloggerService {

    // final - поля инициализируются через конструктор (благодаря @RequiredArgsConstructor)
    private final BloggerRepository bloggerRepository;
    private final BloggerMapper bloggerMapper;

    // -----------------------------------------------
    // Получение всех блогеров с пагинацией и сортировкой
    // -----------------------------------------------
    /** Возвращает страницу блогеров. Pageable содержит номер страницы, размер и сортировку */
    public Page<BloggerResponseDTO> findAll(Pageable pageable) {
        log.info("Получение списка блогеров, страница: {}, размер: {}", pageable.getPageNumber(), pageable.getPageSize());
        // map() преобразует каждый элемент Page<Blogger> в BloggerResponseDTO
        return bloggerRepository.findAll(pageable).map(bloggerMapper::toResponseDTO);
    }

    // -----------------------------------------------
    // Получение блогера по ID
    // -----------------------------------------------
    /** Возвращает блогера по ID или выбрасывает исключение если не найден */
    public BloggerResponseDTO findById(Long id) {
        log.info("Поиск блогера по ID: {}", id);
        return bloggerMapper.toResponseDTO(getEntityById(id));
    }

    // -----------------------------------------------
    // Поиск по никнейму
    // -----------------------------------------------
    /** Поиск блогеров по никнейму (частичное совпадение, без учёта регистра) */
    public Page<BloggerResponseDTO> findByNickname(String nickname, Pageable pageable) {
        log.info("Поиск блогеров по никнейму: {}", nickname);
        return bloggerRepository.findByNicknameContainingIgnoreCase(nickname, pageable)
                .map(bloggerMapper::toResponseDTO);
    }

    // -----------------------------------------------
    // Поиск по платформе
    // -----------------------------------------------
    /** Поиск блогеров по платформе */
    public Page<BloggerResponseDTO> findByPlatform(String platform, Pageable pageable) {
        log.info("Поиск блогеров по платформе: {}", platform);
        return bloggerRepository.findByPlatformIgnoreCase(platform, pageable)
                .map(bloggerMapper::toResponseDTO);
    }

    // -----------------------------------------------
    // Поиск по минимальному количеству подписчиков
    // -----------------------------------------------
    /** Поиск блогеров с количеством подписчиков не меньше указанного */
    public Page<BloggerResponseDTO> findByMinFollowers(Integer minFollowers, Pageable pageable) {
        log.info("Поиск блогеров с подписчиками >= {}", minFollowers);
        return bloggerRepository.findByFollowerCountGreaterThanEqual(minFollowers, pageable)
                .map(bloggerMapper::toResponseDTO);
    }

    // -----------------------------------------------
    // Создание блогера
    // -----------------------------------------------
    /** Создаёт нового блогера. Проверяет уникальность никнейма */
    @Transactional
    public BloggerResponseDTO create(BloggerRequestDTO dto) {
        log.info("Создание блогера с никнеймом: {}", dto.getNickname());
        // Бизнес-правило: никнейм должен быть уникальным
        if (bloggerRepository.existsByNickname(dto.getNickname())) {
            throw new IllegalArgumentException("Блогер с никнеймом '" + dto.getNickname() + "' уже существует");
        }
        Blogger blogger = bloggerMapper.toEntity(dto);
        Blogger saved = bloggerRepository.save(blogger);
        log.info("Блогер создан с ID: {}", saved.getId());
        return bloggerMapper.toResponseDTO(saved);
    }

    // -----------------------------------------------
    // Обновление блогера
    // -----------------------------------------------
    /** Обновляет данные блогера по ID */
    @Transactional
    public BloggerResponseDTO update(Long id, BloggerRequestDTO dto) {
        log.info("Обновление блогера с ID: {}", id);
        Blogger blogger = getEntityById(id);
        // Проверяем уникальность никнейма только если он изменился
        if (!blogger.getNickname().equals(dto.getNickname()) && bloggerRepository.existsByNickname(dto.getNickname())) {
            throw new IllegalArgumentException("Блогер с никнеймом '" + dto.getNickname() + "' уже существует");
        }
        bloggerMapper.updateEntity(blogger, dto);
        return bloggerMapper.toResponseDTO(bloggerRepository.save(blogger));
    }

    // -----------------------------------------------
    // Удаление блогера
    // -----------------------------------------------
    /** Удаляет блогера по ID */
    @Transactional
    public void delete(Long id) {
        log.info("Удаление блогера с ID: {}", id);
        // Проверяем существование перед удалением, чтобы вернуть понятную ошибку
        getEntityById(id);
        bloggerRepository.deleteById(id);
    }

    // -----------------------------------------------
    // Вспомогательный метод: получение Entity по ID
    // -----------------------------------------------
    // Используется внутри сервиса и другими сервисами (package-private).
    // Централизует обработку "не найдено" — не дублируем код в каждом методе.
    /** Возвращает Entity Blogger по ID или выбрасывает исключение */
    public Blogger getEntityById(Long id) {
        return bloggerRepository.findById(id)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Блогер с ID " + id + " не найден"));
    }
}
