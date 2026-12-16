package org.delcom.ifs25044springbootcvlens.domain;

import static org.delcom.ifs25044springbootcvlens.TestData.T0;
import static org.delcom.ifs25044springbootcvlens.TestData.cv;
import static org.delcom.ifs25044springbootcvlens.TestData.job;
import static org.delcom.ifs25044springbootcvlens.TestData.skills;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.delcom.ifs25044springbootcvlens.domain.entity.AiCvReview;
import org.delcom.ifs25044springbootcvlens.domain.entity.AiMatchEvaluation;
import org.delcom.ifs25044springbootcvlens.domain.entity.Cv;
import org.delcom.ifs25044springbootcvlens.domain.entity.CvAnalysis;
import org.delcom.ifs25044springbootcvlens.domain.entity.CvLensSummary;
import org.delcom.ifs25044springbootcvlens.domain.entity.CvSortOption;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobLevel;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobLevelFilter;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobPosting;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobSortOption;
import org.delcom.ifs25044springbootcvlens.domain.entity.MatchResult;
import org.delcom.ifs25044springbootcvlens.domain.entity.Role;
import org.delcom.ifs25044springbootcvlens.domain.entity.Skill;
import org.delcom.ifs25044springbootcvlens.domain.entity.SkillCategory;
import org.delcom.ifs25044springbootcvlens.domain.entity.SkillGap;
import org.delcom.ifs25044springbootcvlens.domain.entity.User;
import org.delcom.ifs25044springbootcvlens.domain.exception.DomainException;
import org.delcom.ifs25044springbootcvlens.domain.exception.EntityNotFoundException;
import org.delcom.ifs25044springbootcvlens.domain.exception.ValidationException;
import org.delcom.ifs25044springbootcvlens.domain.scoring.KeywordMatchStrategy;
import org.delcom.ifs25044springbootcvlens.domain.scoring.MatchScorer;
import org.delcom.ifs25044springbootcvlens.domain.scoring.ScoringStrategy;
import org.delcom.ifs25044springbootcvlens.domain.scoring.SkillMatchStrategy;
import java.util.List;
import org.junit.jupiter.api.Test;

class DomainTest {

    @Test
    void userAccessors() {
        User user = new User(null, "budi", "h", "Budi", Role.USER, null);
        user.setId(3);
        user.setPasswordHash("h2");
        user.setFullName("Budi S");
        user.setPhotoPath("f.png");
        assertThat(user.getId()).isEqualTo(3);
        assertThat(user.getUsername()).isEqualTo("budi");
        assertThat(user.getPasswordHash()).isEqualTo("h2");
        assertThat(user.getFullName()).isEqualTo("Budi S");
        assertThat(user.getRole()).isEqualTo(Role.USER);
        assertThat(user.getPhotoPath()).isEqualTo("f.png");
        assertThat(user.isAdmin()).isFalse();
        assertThat(new User(1, "a", "h", "A", Role.ADMIN, null).isAdmin()).isTrue();
    }

    @Test
    void skillAndEnumLabels() {
        Skill skill = new Skill(null, "Java", SkillCategory.BAHASA_PEMROGRAMAN);
        skill.setId(9);
        assertThat(skill.getId()).isEqualTo(9);
        assertThat(skill.getName()).isEqualTo("Java");
        assertThat(skill.getCategory()).isEqualTo(SkillCategory.BAHASA_PEMROGRAMAN);
        assertThat(SkillCategory.values()).extracting(SkillCategory::label)
                .contains("Bahasa Pemrograman", "Framework & Library", "Database", "Tools & Praktik",
                        "Soft Skill", "Lainnya");
        assertThat(JobLevel.MAGANG.label()).isEqualTo("Magang");
        assertThat(JobLevel.JUNIOR.label()).isEqualTo("Junior");
        assertThat(JobLevelFilter.ALL.label()).isEqualTo("Semua");
        assertThat(JobLevelFilter.MAGANG.label()).isEqualTo("Magang");
        assertThat(JobLevelFilter.JUNIOR.label()).isEqualTo("Junior");
    }

    @Test
    void cvAccessorsAndText() {
        Cv cv = cv(1, "CV Backend", T0, "java", "Git");
        cv.setId(5);
        cv.setTitle("CV Baru");
        cv.setSummary("S");
        cv.setEducation("E");
        cv.setExperience("X");
        cv.setPhotoPath("p.png");
        cv.setSkills(skills("Zig", "adb"));
        assertThat(cv.getId()).isEqualTo(5);
        assertThat(cv.getUserId()).isEqualTo(1);
        assertThat(cv.getTitle()).isEqualTo("CV Baru");
        assertThat(cv.getSummary()).isEqualTo("S");
        assertThat(cv.getEducation()).isEqualTo("E");
        assertThat(cv.getExperience()).isEqualTo("X");
        assertThat(cv.getPhotoPath()).isEqualTo("p.png");
        assertThat(cv.getCreatedAt()).isEqualTo(T0);
        assertThat(cv.skillNames()).containsExactly("adb", "Zig");
        assertThat(cv.fullText()).isEqualTo("CV Baru S E X Zig adb");
    }

    @Test
    void jobAccessors() {
        JobPosting j = job("Backend", "PT A", JobLevel.MAGANG, T0, "Desk", "Java");
        j.setId(2);
        j.setTitle("T");
        j.setCompany("C");
        j.setField("F");
        j.setLevel(JobLevel.JUNIOR);
        j.setLocation("L");
        j.setDescription("D");
        j.setSkills(skills("b", "A"));
        assertThat(j.getId()).isEqualTo(2);
        assertThat(j.getTitle()).isEqualTo("T");
        assertThat(j.getCompany()).isEqualTo("C");
        assertThat(j.getField()).isEqualTo("F");
        assertThat(j.getLevel()).isEqualTo(JobLevel.JUNIOR);
        assertThat(j.getLocation()).isEqualTo("L");
        assertThat(j.getDescription()).isEqualTo("D");
        assertThat(j.getCreatedAt()).isEqualTo(T0);
        assertThat(j.skillNames()).containsExactly("A", "b");
    }

    @Test
    void resultEntitiesAndRecords() {
        CvAnalysis analysis = new CvAnalysis(null, 4, "ringkas", List.of("k"), List.of("l"), List.of("s"), T0);
        analysis.setId(8);
        assertThat(analysis.getId()).isEqualTo(8);
        assertThat(analysis.getCvId()).isEqualTo(4);
        assertThat(analysis.getSummary()).isEqualTo("ringkas");
        assertThat(analysis.getStrengths()).containsExactly("k");
        assertThat(analysis.getWeaknesses()).containsExactly("l");
        assertThat(analysis.getSuggestions()).containsExactly("s");
        assertThat(analysis.getCreatedAt()).isEqualTo(T0);

        MatchResult m = new MatchResult(null, 4, 6, "Job - PT", 60, 80, 66, List.of("a"), List.of("b"),
                "saran", List.of("belajar"), T0);
        m.setId(1);
        assertThat(m.getId()).isEqualTo(1);
        assertThat(m.getCvId()).isEqualTo(4);
        assertThat(m.getJobId()).isEqualTo(6);
        assertThat(m.getJobTitle()).isEqualTo("Job - PT");
        assertThat(m.getRuleScore()).isEqualTo(60);
        assertThat(m.getAiScore()).isEqualTo(80);
        assertThat(m.getFinalScore()).isEqualTo(66);
        assertThat(m.getMatchedSkills()).containsExactly("a");
        assertThat(m.getMissingSkills()).containsExactly("b");
        assertThat(m.getAdvice()).isEqualTo("saran");
        assertThat(m.getLearningSuggestions()).containsExactly("belajar");
        assertThat(m.getCreatedAt()).isEqualTo(T0);

        assertThat(new AiCvReview("s", List.of(), List.of(), List.of()).summary()).isEqualTo("s");
        assertThat(new AiMatchEvaluation(5, "a", List.of()).score()).isEqualTo(5);
        assertThat(new CvLensSummary(1, 2, 3, 4).bestScore()).isEqualTo(4);
    }

    @Test
    void skillGapSeparatesMatchedAndMissingIgnoringCase() {
        Cv cv = cv(1, "CV", T0, "java", "GIT");
        JobPosting job = job("J", "C", JobLevel.MAGANG, T0, "d", "Java", "Git", "Docker");
        SkillGap gap = SkillGap.of(cv, job);
        assertThat(gap.matched()).containsExactly("Git", "Java");
        assertThat(gap.missing()).containsExactly("Docker");
    }

    @Test
    void cvSortOptionsOrderAsLabelled() {
        Cv old = cv(1, "Beta", T0, "a");
        old.setId(1);
        Cv mid = cv(1, "alpha", T0.plusDays(1), "a", "b", "c");
        mid.setId(2);
        Cv recent = cv(1, "Gamma", T0.plusDays(2), "a", "b");
        recent.setId(3);
        List<Cv> all = List.of(mid, old, recent);

        assertThat(sorted(all, CvSortOption.NEWEST_FIRST)).containsExactly(3, 2, 1);
        assertThat(sorted(all, CvSortOption.OLDEST_FIRST)).containsExactly(1, 2, 3);
        assertThat(sorted(all, CvSortOption.TITLE_AZ)).containsExactly(2, 1, 3);
        assertThat(sorted(all, CvSortOption.MOST_SKILLS)).containsExactly(2, 3, 1);
        assertThat(CvSortOption.TITLE_AZ.label()).isEqualTo("Judul A-Z");
    }

    private static List<Integer> sorted(List<Cv> cvs, CvSortOption option) {
        return cvs.stream().sorted(option.comparator()).map(Cv::getId).toList();
    }

    @Test
    void jobSortAndFilter() {
        JobPosting a = job("Zeta", "Beta Co", JobLevel.MAGANG, T0, "d", "x");
        a.setId(1);
        JobPosting b = job("alpha", "Zulu Co", JobLevel.JUNIOR, T0.plusDays(1), "d", "x");
        b.setId(2);
        List<JobPosting> all = List.of(a, b);
        assertThat(all.stream().sorted(JobSortOption.NEWEST_FIRST.comparator()).map(JobPosting::getId))
                .containsExactly(2, 1);
        assertThat(all.stream().sorted(JobSortOption.TITLE_AZ.comparator()).map(JobPosting::getId))
                .containsExactly(2, 1);
        assertThat(all.stream().sorted(JobSortOption.COMPANY_AZ.comparator()).map(JobPosting::getId))
                .containsExactly(1, 2);
        assertThat(JobSortOption.COMPANY_AZ.label()).isEqualTo("Perusahaan A-Z");

        assertThat(JobLevelFilter.ALL.matches(a)).isTrue();
        assertThat(JobLevelFilter.MAGANG.matches(a)).isTrue();
        assertThat(JobLevelFilter.MAGANG.matches(b)).isFalse();
        assertThat(JobLevelFilter.JUNIOR.matches(b)).isTrue();
    }

    @Test
    void skillMatchStrategyIsPercentageOfRequiredSkills() {
        SkillMatchStrategy s = new SkillMatchStrategy();
        Cv cv = cv(1, "CV", T0, "Java", "Git");
        assertThat(s.name()).isEqualTo("Kecocokan Skill");
        assertThat(s.weight()).isEqualTo(0.8);
        assertThat(s.score(cv, job("J", "C", JobLevel.MAGANG, T0, "d", "Java", "Git", "Docker", "SQL")))
                .isEqualTo(50);
        assertThat(s.score(cv, job("J", "C", JobLevel.MAGANG, T0, "d"))).isZero();
    }

    @Test
    void keywordMatchStrategyIsPercentageOfDescriptionWords() {
        KeywordMatchStrategy s = new KeywordMatchStrategy();
        Cv cv = cv(1, "Backend", T0, "Java");
        assertThat(s.name()).isEqualTo("Kecocokan Kata Kunci");
        assertThat(s.weight()).isEqualTo(0.2);
        // kata >= 5 huruf: "membangun" (ada di pengalaman CV) dan "database" (tidak ada)
        assertThat(s.score(cv, job("J", "C", JobLevel.MAGANG, T0, "membangun database! ok", "Java")))
                .isEqualTo(50);
        assertThat(s.score(cv, job("J", "C", JobLevel.MAGANG, T0, "ok ya", "Java"))).isZero();
    }

    @Test
    void matchScorerCombinesStrategiesAndAi() {
        assertThatThrownBy(() -> new MatchScorer(List.of()))
                .isInstanceOf(IllegalArgumentException.class);
        ScoringStrategy hundred = new ScoringStrategy() {
            public String name() { return "seratus"; }
            public double weight() { return 1; }
            public int score(Cv cv, JobPosting job) { return 100; }
        };
        ScoringStrategy zero = new ScoringStrategy() {
            public String name() { return "nol"; }
            public double weight() { return 3; }
            public int score(Cv cv, JobPosting job) { return 0; }
        };
        MatchScorer scorer = new MatchScorer(List.of(hundred, zero));
        Cv cv = cv(1, "CV", T0, "Java");
        JobPosting job = job("J", "C", JobLevel.MAGANG, T0, "d", "Java");
        assertThat(scorer.ruleScore(cv, job)).isEqualTo(25);
        assertThat(MatchScorer.defaultScorer().ruleScore(cv, job)).isBetween(0, 100);

        ScoringStrategy noWeight = new ScoringStrategy() {
            public String name() { return "tanpa-bobot"; }
            public double weight() { return 0; }
            public int score(Cv c, JobPosting j) { return 100; }
        };
        assertThat(new MatchScorer(List.of(noWeight)).ruleScore(cv, job)).isZero();

        assertThat(scorer.finalScore(100, 0)).isEqualTo(70);
        assertThat(scorer.finalScore(0, 100)).isEqualTo(30);
        assertThat(scorer.finalScore(50, 500)).isEqualTo(65);
        assertThat(MatchScorer.clamp(-5)).isZero();
        assertThat(MatchScorer.clamp(50)).isEqualTo(50);
        assertThat(MatchScorer.clamp(101)).isEqualTo(100);
    }

    @Test
    void exceptionsCarryMessages() {
        Throwable cause = new RuntimeException("x");
        assertThat(new DomainException("a").getMessage()).isEqualTo("a");
        assertThat(new DomainException("a", cause).getCause()).isSameAs(cause);
        assertThat(new ValidationException("v")).isInstanceOf(DomainException.class);
        assertThat(new EntityNotFoundException("CV", 7)).hasMessage("CV dengan ID 7 tidak ditemukan");
    }
}
