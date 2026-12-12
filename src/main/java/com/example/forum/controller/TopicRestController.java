package com.example.forum.controller;

import com.example.forum.dto.JsonPatchOperationDto;
import com.example.forum.dto.PageResponse;
import com.example.forum.dto.PostRequestDto;
import com.example.forum.dto.TopicPatchDto;
import com.example.forum.dto.TopicRequestDto;
import com.example.forum.dto.TopicWithPostRequestDto;
import com.example.forum.model.Post;
import com.example.forum.model.Topic;
import com.example.forum.service.PostService;
import com.example.forum.service.TopicService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/topics")
@Tag(name = "Topics API", description = "RESTful API для управління темами та дописами форуму")
public class TopicRestController {

    private final TopicService topicService;
    private final PostService postService;

    public TopicRestController(TopicService topicService, PostService postService) {
        this.topicService = topicService;
        this.postService = postService;
    }

    @Operation(
            summary = "Отримати список тем із фільтрацією та пагінацією",
            description = "Повертає сторінку тем форуму. Підтримує пошук за ключовим словом у заголовку чи описі, а також розбиття результатів на сторінки."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список тем успішно отримано"),
            @ApiResponse(responseCode = "400", description = "Некоректні параметри пагінації")
    })
    @GetMapping
    public ResponseEntity<PageResponse<Topic>> getAllTopics(
            @Parameter(description = "Пошуковий запит для фільтрації за назвою або описом", example = "Spring")
            @RequestParam(required = false) String search,
            @Parameter(description = "Номер сторінки (починаючи з 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Кількість елементів на сторінці", example = "5")
            @RequestParam(defaultValue = "5") int size) {
        return ResponseEntity.ok(topicService.getAllPaged(search, page, size));
    }

    @Operation(
            summary = "Отримати тему за ідентифікатором",
            description = "Повертає детальну інформацію про конкретну тему форуму за її унікальним ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Тему успішно знайдено"),
            @ApiResponse(responseCode = "404", description = "Тему із вказаним ID не знайдено")
    })
    @GetMapping("/{id}")
    public ResponseEntity<Topic> getTopicById(
            @Parameter(description = "Унікальний ідентифікатор теми", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(topicService.getByIdOrThrow(id));
    }

    @Operation(
            summary = "Створити нову тему",
            description = "Створює нову тему форуму на основі переданих даних у тілі запиту та повертає створений об'єкт зі статусом 201 Created."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Тему успішно створено"),
            @ApiResponse(responseCode = "400", description = "Помилка валідації вхідних даних")
    })
    @PostMapping
    public ResponseEntity<Topic> createTopic(@Valid @RequestBody TopicRequestDto requestDto) {
        Topic created = topicService.create(requestDto.getTitle(), requestDto.getContent());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(
            summary = "Повністю оновити існуючу тему",
            description = "Замінює назву та опис існуючої теми за її ID новими значеннями."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Тему успішно оновлено"),
            @ApiResponse(responseCode = "400", description = "Некоректні вхідні дані"),
            @ApiResponse(responseCode = "404", description = "Тему для оновлення не знайдено")
    })
    @PutMapping("/{id}")
    public ResponseEntity<Topic> updateTopic(
            @Parameter(description = "ID теми для оновлення", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody TopicRequestDto requestDto) {
        return ResponseEntity.ok(topicService.updateFull(id, requestDto.getTitle(), requestDto.getContent()));
    }

    @Operation(
            summary = "Частково оновити тему (RFC 7386 JSON Merge Patch)",
            description = "Оновлює лише ті поля теми (title або content), які були явно передані в JSON-об'єкті, залишаючи інші поля без змін."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Тему частково оновлено"),
            @ApiResponse(responseCode = "400", description = "Помилка валідації полів"),
            @ApiResponse(responseCode = "404", description = "Тему не знайдено")
    })
    @PatchMapping(value = "/{id}", consumes = {"application/json", "application/merge-patch+json"})
    public ResponseEntity<Topic> patchTopicMerge(
            @Parameter(description = "ID теми", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody TopicPatchDto patchDto) {
        return ResponseEntity.ok(topicService.patchMerge(id, patchDto));
    }

    @Operation(
            summary = "Частково оновити тему (RFC 6902 JSON Patch)",
            description = "Застосовує масив інструкцій JSON Patch (replace, remove) до полів /title або /content вказаної теми."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Інструкції JSON Patch успішно застосовано"),
            @ApiResponse(responseCode = "400", description = "Некоректна операція або шлях поля"),
            @ApiResponse(responseCode = "404", description = "Тему не знайдено")
    })
    @PatchMapping(value = "/{id}/json-patch", consumes = {"application/json", "application/json-patch+json"})
    public ResponseEntity<Topic> patchTopicJsonPatch(
            @Parameter(description = "ID теми", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody List<JsonPatchOperationDto> operations) {
        return ResponseEntity.ok(topicService.patchJson(id, operations));
    }

    @Operation(
            summary = "Видалити тему",
            description = "Видаляє тему форуму за її ID разом із усіма пов'язаними дописами."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Тему успішно видалено (тіло відповіді відсутнє)"),
            @ApiResponse(responseCode = "404", description = "Тему не знайдено")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTopic(
            @Parameter(description = "ID теми для видалення", example = "1")
            @PathVariable Long id) {
        topicService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Отримати всі дописи теми",
            description = "Повертає список усіх дописів, що належать до вказаної теми."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список дописів отримано"),
            @ApiResponse(responseCode = "404", description = "Тему не знайдено")
    })
    @GetMapping("/{id}/posts")
    public ResponseEntity<List<Post>> getTopicPosts(
            @Parameter(description = "ID теми", example = "1")
            @PathVariable Long id) {
        topicService.getByIdOrThrow(id);
        return ResponseEntity.ok(postService.findByTopicId(id));
    }

    @Operation(
            summary = "Додати допис до теми",
            description = "Створює новий допис у вказаній темі форуму та повертає його зі статусом 201 Created."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Допис успішно створено"),
            @ApiResponse(responseCode = "400", description = "Помилка валідації даних допису"),
            @ApiResponse(responseCode = "404", description = "Тему не знайдено")
    })
    @PostMapping("/{id}/posts")
    public ResponseEntity<Post> addPostToTopic(
            @Parameter(description = "ID теми", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody PostRequestDto postDto) {
        topicService.getByIdOrThrow(id);
        postService.addPost(id, postDto.getContent(), postDto.getAuthor());
        List<Post> posts = postService.findByTopicId(id);
        Post created = posts.get(posts.size() - 1);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(
            summary = "Транзакційно створити тему зі стартовим дописом",
            description = "Створює тему (через JdbcTemplate) та перший допис (через JdbcClient) у межах однієї транзакції (@Transactional). Якщо simulateError=true, транзакція відкочується."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Тему та стартовий допис успішно створено"),
            @ApiResponse(responseCode = "400", description = "Помилка валідації або відкіт транзакції через simulateError=true")
    })
    @PostMapping("/with-post")
    public ResponseEntity<Topic> createTopicWithPost(
            @Valid @RequestBody TopicWithPostRequestDto dto,
            @Parameter(description = "Прапорець імітації помилки для перевірки rollback транзакції")
            @RequestParam(defaultValue = "false") boolean simulateError
    ) {
        Topic created = topicService.createTopicWithInitialPost(dto, simulateError);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(
            summary = "Знайти всі дописи за ім'ям автора",
            description = "Виконує пошук дописів у PostgreSQL за критерієм автора без урахування регістру за допомогою JdbcClient."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список дописів знайденого автора успішно отримано")
    })
    @GetMapping("/posts/by-author")
    public ResponseEntity<List<Post>> getPostsByAuthor(
            @Parameter(description = "Ім'я автора допису", example = "Влада")
            @RequestParam String author
    ) {
        return ResponseEntity.ok(postService.getByAuthor(author));
    }
    @Operation(
            summary = "Отримати теми, у яких є хоча б один допис (@NamedQuery)",
            description = "Виконує іменований JPQL-запит Topic.findTopicsWithPostsNamed через Spring Data CrudRepository."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список тем із дописами успішно отримано")
    })
    @GetMapping("/with-posts")
    public ResponseEntity<List<Topic>> getTopicsWithPosts() {
        return ResponseEntity.ok(topicService.getTopicsWithPosts());
    }
}