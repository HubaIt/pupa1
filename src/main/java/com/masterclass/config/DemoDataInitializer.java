package com.masterclass.config;

import com.masterclass.entity.Category;
import com.masterclass.entity.CategoryCode;
import com.masterclass.entity.Lesson;
import com.masterclass.entity.User;
import com.masterclass.entity.UserRole;
import com.masterclass.repository.CategoryRepository;
import com.masterclass.repository.LessonRepository;
import com.masterclass.repository.UserRepository;
import com.masterclass.service.RutubeSearchService;
import com.masterclass.util.RutubeUrls;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DemoDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataInitializer.class);

    private record DemoSeed(CategoryCode category, String productName, String rutubeSearchQuery) {}

    private static final List<DemoSeed> DEMO_SEEDS = List.of(

            new DemoSeed(CategoryCode.KNITTING, "вязаная шапка",       "вязание шапка спицами мастер класс"),
            new DemoSeed(CategoryCode.KNITTING, "вязаный шарф",        "вязание шарф крючком начинающих"),
            new DemoSeed(CategoryCode.KNITTING, "носки спицами",        "вязание носки спицами пошагово"),
            new DemoSeed(CategoryCode.KNITTING, "вязаный свитер",       "вязание свитер крючком урок"),
            new DemoSeed(CategoryCode.KNITTING, "детские варежки",      "вязание варежки детям спицами"),
            new DemoSeed(CategoryCode.KNITTING, "ажурный палантин",     "вязание палантин ажурный спицами"),

            new DemoSeed(CategoryCode.ORIGAMI,  "оригами попугай",      "оригами попугай из бумаги"),
            new DemoSeed(CategoryCode.ORIGAMI,  "оригами журавлик",     "оригами журавлик пошагово"),
            new DemoSeed(CategoryCode.ORIGAMI,  "оригами цветок лотос", "оригами цветок лотос бумага"),
            new DemoSeed(CategoryCode.ORIGAMI,  "оригами дракон",       "оригами дракон схема"),
            new DemoSeed(CategoryCode.ORIGAMI,  "оригами кораблик",     "оригами кораблик для детей"),
            new DemoSeed(CategoryCode.ORIGAMI,  "оригами бабочка",      "оригами бабочка из бумаги"),

            new DemoSeed(CategoryCode.DRAWING,  "рисунок собаки",       "рисование собака карандашом урок"),
            new DemoSeed(CategoryCode.DRAWING,  "акварельный пейзаж",   "акварель пейзаж урок начинающих"),
            new DemoSeed(CategoryCode.DRAWING,  "портрет карандашом",   "портрет карандашом урок"),
            new DemoSeed(CategoryCode.DRAWING,  "рисунок кошки",        "рисование кошка карандашом"),
            new DemoSeed(CategoryCode.DRAWING,  "скетч город",          "скетчинг город урок"),
            new DemoSeed(CategoryCode.DRAWING,  "натюрморт акварель",   "акварель натюрморт цветы урок"));

    private final boolean demoEnabled;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final LessonRepository lessonRepository;
    private final PasswordEncoder passwordEncoder;
    private final RutubeSearchService rutubeSearchService;

    public DemoDataInitializer(
            @Value("${app.demo.enabled:true}") boolean demoEnabled,
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            LessonRepository lessonRepository,
            PasswordEncoder passwordEncoder,
            RutubeSearchService rutubeSearchService) {
        this.demoEnabled = demoEnabled;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.lessonRepository = lessonRepository;
        this.passwordEncoder = passwordEncoder;
        this.rutubeSearchService = rutubeSearchService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!demoEnabled) return;

        ensureUser("demo@example.com",  "demo123",  "Демо пользователь", UserRole.USER);
        ensureUser("admin@example.com", "admin123", "Администратор",     UserRole.ADMIN);

        if (lessonRepository.count() == 0) {
            int created = 0;
            for (DemoSeed seed : DEMO_SEEDS) {
                var hit = rutubeSearchService.searchFirstVideo(seed.rutubeSearchQuery());
                if (hit.isEmpty()) {
                    log.warn("Rutube не вернул видео для «{}» — урок пропущен", seed.rutubeSearchQuery());
                    continue;
                }
                Category category = categoryRepository.findByCode(seed.category()).orElseThrow();
                Lesson lesson = new Lesson();
                lesson.setCategory(category);
                lesson.setProductName(seed.productName());
                lesson.setTitle(hit.get().title().isBlank() ? seed.productName() : hit.get().title());
                lesson.setRutubeVideoId(hit.get().videoId());
                lesson.setEmbedUrl(RutubeUrls.buildEmbedUrl(hit.get().videoId()));
                lessonRepository.save(lesson);
                created++;
                log.info("Создан урок: «{}» → videoId={}", lesson.getTitle(), hit.get().videoId());
            }
            log.info("Создано демо-уроков: {} из {}", created, DEMO_SEEDS.size());
        }

        log.info("Демо-аккаунты: demo@example.com/demo123, admin@example.com/admin123");
    }

    private void ensureUser(String email, String password, String name, UserRole role) {
        userRepository.findByEmailIgnoreCase(email).map(existing -> {
            existing.setPasswordHash(passwordEncoder.encode(password));
            existing.setDisplayName(name);
            existing.setRole(role);
            return userRepository.save(existing);
        }).orElseGet(() -> {
            User user = new User();
            user.setEmail(email);
            user.setPasswordHash(passwordEncoder.encode(password));
            user.setDisplayName(name);
            user.setRole(role);
            return userRepository.save(user);
        });
    }
}
