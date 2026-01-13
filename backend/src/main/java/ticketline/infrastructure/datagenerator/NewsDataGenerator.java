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


        newsRepository.deleteAll();

        /* skip if already populated
        if (newsRepository.count() > 0) {
            return;
        } */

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

        String TEXT1 = """
The Modern Art Perspectives exhibition returns with an expanded international program, featuring works from emerging and celebrated contemporary artists. This year’s focus highlights the interplay between physical and digital media, inviting audiences to explore kinetic installations, projection mapping, and interactive sculpture.

Through partnerships with major European institutions, the exhibition presents rare archival materials and newly commissioned works side by side. Visitors may attend guided tours, curatorial talks and live performances across the opening weekend.

Modern Art Perspectives continues to evolve as a platform for experimentation at the intersection of visual culture, technology and performance.
""";

        String TEXT2 = """
The Summer Stage Series brings together orchestras, electronic soloists and experimental ensembles across multiple open-air venues. Through its programming, the series seeks to dissolve genre boundaries and build new musical experiences for audiences of all ages.

In addition to headline concerts, guests can participate in informal meet-the-artist sessions, late-night jam programs and acoustic sunset performances. Local culinary partners have joined the initiative to showcase regional food culture.

After more than a decade, Summer Stage has grown into a beloved city-wide festival attracting thousands of visitors each season.
""";

        String TEXT3 = """
The Digital Culture Summit returns with a curated schedule of screenings, discussions and workshops exploring the future of cinematography and virtual production. Industry leaders and independent studios present innovative approaches to storytelling within digital environments.

This year’s summit dedicates special attention to film restoration and media preservation, unveiling reconstruction techniques that revive historical footage for contemporary audiences. Demonstration labs invite attendees to experiment with software used by major film institutions worldwide.

By connecting artists, researchers and enthusiasts, the Summit fosters dialogue across disciplines shaping the next era of moving images.
""";

        String TEXT4 = """
The Photography Expo brings together documentary photographers, experimental lens-based artists and commercial studios from across Europe. The program includes large-scale installations, book fairs and portfolio reviews for emerging creators.

Alongside the exhibition, a week-long masterclass series introduces participants to analogue printing techniques, sustainable darkroom chemistry and digital color workflows. Evening screenings offer insight into the photographic essay as a cinematic form.

The Expo continues to position Vienna as a vibrant hub for contemporary photographic practice and visual research.
""";

        String TEXT5 = """
The Theatre Residency Initiative launches a new season supporting emerging ensembles developing original stage work. Participants receive access to rehearsal studios, dramaturgical mentoring and technical resources for production.

Throughout the residency, showcase evenings allow artists to present work-in-progress formats to invited audiences, fostering dialogue between makers, critics and peers. A final presentation week closes the season, featuring full-length performances and public talks.

The initiative strengthens the city’s performing arts ecosystem by supporting risk-taking and experimentation in early-stage theatre development.
""";

        List<String> fullTexts = List.of(TEXT1, TEXT2, TEXT3, TEXT4, TEXT5);

        List<News> list = new ArrayList<>();

        for (int i = 0; i < titles.size(); i++) {
            String title = titles.get(i);
            String summary = summaries.get(i);
            String fullText = fullTexts.get(i % fullTexts.size());

            list.add(new News(
                title,
                "/media/news" + (i + 1) + ".jpg",
                now.minusDays(i * 3L),
                summary,
                fullText
            ));
        }

        newsRepository.saveAll(list);
    }
}
