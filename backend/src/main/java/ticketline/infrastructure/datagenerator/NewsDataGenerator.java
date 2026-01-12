package ticketline.infrastructure.datagenerator;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import ticketline.domain.model.News;
import ticketline.domain.repository.NewsRepository;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Order(3)
@Component
@ConditionalOnProperty(name = "fake-data.enabled", havingValue = "true", matchIfMissing = true)
public class NewsDataGenerator implements CommandLineRunner {

    private final NewsRepository newsRepository;

    public NewsDataGenerator(NewsRepository newsRepository) {
        this.newsRepository = newsRepository;
    }

    @Override
    public void run(String... args) {

        // skip if already populated
        if (newsRepository.count() > 0) {
            return;
        }

        OffsetDateTime now = OffsetDateTime.now();

        List<String> titles = List.of(
            "Modern Art Perspectives Opens This Weekend",
            "Vienna Stage Nights Unveils New Lineup",
            "Cinemotion Festival 2025 Early-Bird Tickets Released",
            "International Photography Expo Returns to Vienna",
            "New Theatre Residency Program Announced",
            "Open-Air Concert Series Lights Up the Summer",
            "Award-Winning Play Extends Its Run",
            "Film Restoration Workshop Comes to Town",
            "Digital Culture Summit Reveals Speakers",
            "Ticketline 4.0 Launches New Experience"
        );

        List<String> summaries = List.of(
            "A curated exhibition showcasing Europe's most influential modern artists.",
            "A week-long celebration of theatre and live performance.",
            "Festival offers premieres, Q&A sessions and industry talks.",
            "Expo highlights leading photographers and interactive galleries.",
            "Residency program supports emerging theatre companies.",
            "Outdoor stages host live music and DJs all summer.",
            "Critically acclaimed production adds extra dates.",
            "Workshop explores restoring classic films for digital screens.",
            "International speakers discuss the future of digital culture.",
            "New UI, faster search and smoother checkout experience."
        );

        List<News> list = new ArrayList<>();

        for (int i = 0; i < titles.size(); i++) {
            String title = titles.get(i);
            String summary = summaries.get(i);

            list.add(new News(
                title,
                "/media/news" + (i + 1) + ".jpg",  // => static.media/news1.jpg, news2.jpg, ...
                now.minusDays(i * 3L),
                summary,
                summary + "\n\nFull article text placeholder for details page."
            ));

        }

        newsRepository.saveAll(list);
    }
}
