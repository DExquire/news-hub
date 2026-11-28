package com.portfolio.news.config;

import com.portfolio.news.model.Article;
import com.portfolio.news.model.ArticleStatus;
import com.portfolio.news.model.Category;
import com.portfolio.news.repo.ArticleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/** Seeds demo articles for the in-memory dev profile only.
 *  Under the "postgres" profile the data is seeded by Flyway (V2__seed_articles.sql). */
@Configuration
@Profile("dev")
public class DataSeeder {

    @Bean
    CommandLineRunner seed(ArticleRepository repo) {
        return args -> {
            if (repo.count() > 0) return;
            Instant now = Instant.now();

            repo.save(new Article(
                    "Global leaders convene for climate accord talks",
                    "global-leaders-convene-for-climate-accord-talks",
                    "Delegates from 90 nations gather to hammer out binding emissions targets.",
                    "Negotiators opened a week-long summit aimed at accelerating the transition to clean energy. Early sessions focused on financing commitments for developing economies and a shared framework for measuring progress. Observers say the mood is cautiously optimistic, though sticking points over fossil-fuel subsidies remain.",
                    "Elena Fischer", Category.WORLD, ArticleStatus.PUBLISHED, true,
                    "/covers/climate-summit.svg",
                    now.minus(2, ChronoUnit.HOURS)));

            repo.save(new Article(
                    "Chip makers race to build smaller, cooler processors",
                    "chip-makers-race-to-build-smaller-cooler-processors",
                    "A new fabrication node promises double-digit efficiency gains for mobile devices.",
                    "The latest generation of silicon aims to pack more transistors into less space while slashing power draw. Industry analysts expect the first consumer devices using the process to ship within a year, intensifying competition among the largest foundries.",
                    "Sven Brandt", Category.TECH, ArticleStatus.PUBLISHED, true,
                    "/covers/processors.svg",
                    now.minus(5, ChronoUnit.HOURS)));

            repo.save(new Article(
                    "Central bank holds rates steady as inflation cools",
                    "central-bank-holds-rates-steady-as-inflation-cools",
                    "Policymakers signal a patient stance while price growth eases toward target.",
                    "The decision to leave the benchmark rate unchanged was widely expected. In its statement, the committee emphasised data dependence and flagged that future moves would hinge on labour-market trends and wage growth over the coming quarters.",
                    "Marta Keller", Category.BUSINESS, ArticleStatus.PUBLISHED, false,
                    "/covers/central-bank.svg",
                    now.minus(8, ChronoUnit.HOURS)));

            repo.save(new Article(
                    "Underdogs stun champions in cup quarter-final",
                    "underdogs-stun-champions-in-cup-quarter-final",
                    "A late goal sends the title holders crashing out of the tournament.",
                    "In front of a sold-out crowd, the visiting side defended resolutely before snatching victory in stoppage time. The result marks one of the biggest upsets of the season and sets up an unlikely semi-final clash.",
                    "Jonas Hoffmann", Category.SPORTS, ArticleStatus.PUBLISHED, true,
                    "/covers/cup-upset.svg",
                    now.minus(12, ChronoUnit.HOURS)));

            repo.save(new Article(
                    "Retrospective celebrates a century of modernist design",
                    "retrospective-celebrates-a-century-of-modernist-design",
                    "A sweeping exhibition traces the movement from furniture to typography.",
                    "The show brings together rarely seen prototypes, posters and photographs, charting how a small school reshaped the visual language of the twentieth century. Curators have paired original pieces with contemporary works that carry the ideas forward.",
                    "Lena Vogel", Category.CULTURE, ArticleStatus.PUBLISHED, false,
                    "/covers/modernist-design.svg",
                    now.minus(18, ChronoUnit.HOURS)));

            repo.save(new Article(
                    "Astronomers map the faint glow between galaxies",
                    "astronomers-map-the-faint-glow-between-galaxies",
                    "New survey data reveals filaments of gas linking distant clusters.",
                    "By stacking thousands of deep images, researchers detected the diffuse light that traces the cosmic web. The findings help refine models of how matter is distributed across the universe and how galaxies feed on surrounding gas.",
                    "Priya Nair", Category.SCIENCE, ArticleStatus.PUBLISHED, true,
                    "/covers/cosmic-web.svg",
                    now.minus(1, ChronoUnit.DAYS)));

            repo.save(new Article(
                    "Coastal cities test floating flood defences",
                    "coastal-cities-test-floating-flood-defences",
                    "Modular barriers aim to protect harbours from rising seas.",
                    "Pilot installations in several ports are being monitored through the storm season. Engineers say the modular approach allows defences to be scaled up quickly, though long-term maintenance costs are still being assessed.",
                    "Elena Fischer", Category.WORLD, ArticleStatus.PUBLISHED, false,
                    "/covers/flood-defences.svg",
                    now.minus(1, ChronoUnit.DAYS).minus(4, ChronoUnit.HOURS)));

            repo.save(new Article(
                    "Open-source AI models close the gap with proprietary rivals",
                    "open-source-ai-models-close-the-gap-with-proprietary-rivals",
                    "Community-built systems now match commercial tools on key benchmarks.",
                    "A wave of openly licensed releases has shifted the landscape, giving smaller teams access to capable models they can run and fine-tune themselves. Supporters argue the transparency improves safety research; critics warn about misuse.",
                    "Sven Brandt", Category.TECH, ArticleStatus.PUBLISHED, false,
                    "/covers/open-source-ai.svg",
                    now.minus(2, ChronoUnit.DAYS)));

            repo.save(new Article(
                    "Green bonds hit record issuance as demand outpaces supply",
                    "green-bonds-hit-record-issuance-as-demand-outpaces-supply",
                    "Institutional investors pile into sustainable debt offerings.",
                    "Several deals were multiple times oversubscribed, pushing issuance to an all-time high for the quarter. Market participants expect the momentum to continue as more corporates publish transition plans.",
                    "Nico Schulz", Category.BUSINESS, ArticleStatus.PUBLISHED, false,
                    "/covers/green-bonds.svg",
                    now.minus(2, ChronoUnit.DAYS).minus(6, ChronoUnit.HOURS)));

            repo.save(new Article(
                    "Marathon record falls on a cool autumn morning",
                    "marathon-record-falls-on-a-cool-autumn-morning",
                    "A disciplined negative split delivers a landmark time.",
                    "Pacing groups held a metronomic rhythm through the halfway point before the leader broke clear in the final kilometres. The performance caps a remarkable season and reignites talk of the next barrier to fall.",
                    "Jonas Hoffmann", Category.SPORTS, ArticleStatus.DRAFT, false,
                    null,
                    null));

            repo.save(new Article(
                    "Independent cinemas rebound with repertory programming",
                    "independent-cinemas-rebound-with-repertory-programming",
                    "Curated seasons and community events are drawing audiences back.",
                    "Faced with streaming competition, small venues are leaning into what they do best: shared experiences. Classic retrospectives, director Q&As and themed festivals are proving a durable draw for loyal filmgoers.",
                    "Lena Vogel", Category.CULTURE, ArticleStatus.DRAFT, false,
                    null,
                    null));

            repo.save(new Article(
                    "Lab-grown enzymes break down stubborn plastics",
                    "lab-grown-enzymes-break-down-stubborn-plastics",
                    "Engineered proteins digest packaging waste in hours, not centuries.",
                    "Researchers have tuned a family of enzymes to target the bonds in common packaging plastics, reducing them to reusable building blocks. Scaling the process remains a challenge, but early pilots point to a promising recycling route.",
                    "Priya Nair", Category.SCIENCE, ArticleStatus.DRAFT, false,
                    null,
                    null));
        };
    }
}
