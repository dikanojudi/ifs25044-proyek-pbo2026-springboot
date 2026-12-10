package org.delcom.ifs25044springbootcvlens.adapter.repository;

import static org.delcom.ifs25044springbootcvlens.TestData.T0;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.delcom.ifs25044springbootcvlens.domain.entity.Cv;
import org.delcom.ifs25044springbootcvlens.domain.entity.CvAnalysis;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobLevel;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobPosting;
import org.delcom.ifs25044springbootcvlens.domain.entity.MatchResult;
import org.delcom.ifs25044springbootcvlens.domain.entity.Role;
import org.delcom.ifs25044springbootcvlens.domain.entity.Skill;
import org.delcom.ifs25044springbootcvlens.domain.entity.SkillCategory;
import org.delcom.ifs25044springbootcvlens.domain.entity.User;
import org.delcom.ifs25044springbootcvlens.domain.repository.ICvAnalysisRepository;
import org.delcom.ifs25044springbootcvlens.domain.repository.ICvRepository;
import org.delcom.ifs25044springbootcvlens.domain.repository.IJobRepository;
import org.delcom.ifs25044springbootcvlens.domain.repository.IMatchResultRepository;
import org.delcom.ifs25044springbootcvlens.domain.repository.ISkillRepository;
import org.delcom.ifs25044springbootcvlens.domain.repository.IUserRepository;
import java.util.List;
import java.util.UUID;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

/** Menguji implementasi InMemory dan JDBC (H2 mode PostgreSQL) dengan kontrak yang sama. */
class RepositoryTest {

    record World(IUserRepository users, ISkillRepository skills, ICvRepository cvs, IJobRepository jobs,
                 ICvAnalysisRepository analyses, IMatchResultRepository matches) {
    }

    private static DataSource h2() {
        DataSource ds = new DriverManagerDataSource(
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "sa", "");
        SchemaInitializer.initialize(ds);
        SchemaInitializer.initialize(ds); // aman dipanggil berulang
        return ds;
    }

    private static World inMemory() {
        CvRepository cvs = new CvRepository();
        return new World(new UserRepository(), new SkillRepository(), cvs, new JobRepository(),
                new CvAnalysisRepository(cvs), new MatchResultRepository(cvs));
    }

    private static World jdbc() {
        DataSource ds = h2();
        return new World(new JdbcUserRepository(ds), new JdbcSkillRepository(ds), new JdbcCvRepository(ds),
                new JdbcJobRepository(ds), new JdbcCvAnalysisRepository(ds), new JdbcMatchResultRepository(ds));
    }

    @Test
    void inMemoryContract() {
        verify(inMemory());
    }

    @Test
    void jdbcContract() {
        verify(jdbc());
    }

    private static void verify(World w) {
        User a = w.users().add(new User(null, "Budi", "h", "Budi", Role.USER, null));
        User b = w.users().add(new User(null, "admin", "h", "Admin", Role.ADMIN, null));
        verifyUsers(w.users(), a, b);

        Skill java = w.skills().add(new Skill(null, "Java", SkillCategory.BAHASA_PEMROGRAMAN));
        Skill git = w.skills().add(new Skill(null, "Git", SkillCategory.TOOLS));
        Skill docker = w.skills().add(new Skill(null, "Docker", SkillCategory.TOOLS));
        assertThat(java.getId()).isNotNull();
        assertThat(w.skills().findAll()).hasSize(3);
        assertThat(w.skills().findById(java.getId()).orElseThrow().getCategory())
                .isEqualTo(SkillCategory.BAHASA_PEMROGRAMAN);
        assertThat(w.skills().findById(999)).isEmpty();
        assertThat(w.skills().findByName("JAVA")).isPresent();
        assertThat(w.skills().findByName("nope")).isEmpty();
        assertThat(w.skills().findBy(s -> s.getCategory() == SkillCategory.TOOLS)).hasSize(2);

        Cv c1 = w.cvs().add(new Cv(null, a.getId(), "CV 1", "S", "E", "X", "p.png", List.of(java, git), T0));
        Cv c2 = w.cvs().add(new Cv(null, a.getId(), "CV 2", "S", "E", "X", null, List.of(), T0.plusMinutes(1)));
        Cv c3 = w.cvs().add(new Cv(null, b.getId(), "CV 3", "S", "E", "X", null, List.of(docker), T0));
        assertThat(w.cvs().findAll()).hasSize(3);
        assertThat(w.cvs().findByUserId(a.getId())).extracting(Cv::getId).containsExactly(c2.getId(), c1.getId());
        Cv loaded = w.cvs().findById(c1.getId()).orElseThrow();
        assertThat(loaded.getTitle()).isEqualTo("CV 1");
        assertThat(loaded.getPhotoPath()).isEqualTo("p.png");
        assertThat(loaded.getCreatedAt()).isEqualTo(T0);
        assertThat(loaded.skillNames()).containsExactly("Git", "Java");
        assertThat(w.cvs().findById(999)).isEmpty();
        assertThat(w.cvs().findBy(cv -> cv.getUserId() == b.getId())).hasSize(1);

        c1.setTitle("CV 1b");
        c1.setSkills(List.of(docker));
        c1.setPhotoPath(null);
        w.cvs().update(c1);
        Cv reloaded = w.cvs().findById(c1.getId()).orElseThrow();
        assertThat(reloaded.getTitle()).isEqualTo("CV 1b");
        assertThat(reloaded.getPhotoPath()).isNull();
        assertThat(reloaded.skillNames()).containsExactly("Docker");

        JobPosting j1 = w.jobs().add(new JobPosting(null, "Backend", "PT A", "Backend", JobLevel.MAGANG,
                "Medan", "Desk", List.of(java), T0));
        JobPosting j2 = w.jobs().add(new JobPosting(null, "Data", "PT B", "Data", JobLevel.JUNIOR,
                "Remote", "Desk2", List.of(docker, git), T0.plusMinutes(1)));
        assertThat(w.jobs().findAll()).extracting(JobPosting::getId)
                .containsExactlyInAnyOrder(j1.getId(), j2.getId());
        JobPosting job = w.jobs().findById(j2.getId()).orElseThrow();
        assertThat(job.getLevel()).isEqualTo(JobLevel.JUNIOR);
        assertThat(job.getLocation()).isEqualTo("Remote");
        assertThat(job.getDescription()).isEqualTo("Desk2");
        assertThat(job.skillNames()).containsExactly("Docker", "Git");
        assertThat(w.jobs().findById(999)).isEmpty();
        j1.setTitle("Backend 2");
        j1.setLevel(JobLevel.JUNIOR);
        j1.setSkills(List.of());
        w.jobs().update(j1);
        JobPosting j1Reloaded = w.jobs().findById(j1.getId()).orElseThrow();
        assertThat(j1Reloaded.getTitle()).isEqualTo("Backend 2");
        assertThat(j1Reloaded.getLevel()).isEqualTo(JobLevel.JUNIOR);
        assertThat(j1Reloaded.getSkills()).isEmpty();

        CvAnalysis an1 = w.analyses().add(new CvAnalysis(null, c1.getId(), "ringkas", List.of("k1", "k2"),
                List.of(), List.of("s"), T0));
        CvAnalysis an2 = w.analyses().add(new CvAnalysis(null, c2.getId(), "r2", List.of("k"), List.of("l"),
                List.of("s"), T0.plusMinutes(1)));
        CvAnalysis an3 = w.analyses().add(new CvAnalysis(null, c3.getId(), "r3", List.of("k"), List.of("l"),
                List.of("s"), T0));
        assertThat(w.analyses().findAll()).hasSize(3);
        CvAnalysis anLoaded = w.analyses().findById(an1.getId()).orElseThrow();
        assertThat(anLoaded.getStrengths()).containsExactly("k1", "k2");
        assertThat(anLoaded.getWeaknesses()).isEmpty();
        assertThat(anLoaded.getSuggestions()).containsExactly("s");
        assertThat(w.analyses().findById(999)).isEmpty();
        assertThat(w.analyses().findByCvId(c1.getId())).extracting(CvAnalysis::getId).containsExactly(an1.getId());
        assertThat(w.analyses().findByUserId(a.getId())).extracting(CvAnalysis::getId)
                .containsExactly(an2.getId(), an1.getId());
        assertThat(w.analyses().findByUserId(b.getId())).extracting(CvAnalysis::getId).containsExactly(an3.getId());
        assertThat(w.analyses().deleteById(an3.getId())).isTrue();
        assertThat(w.analyses().deleteById(an3.getId())).isFalse();

        MatchResult m1 = w.matches().add(new MatchResult(null, c1.getId(), j1.getId(), "Backend - PT A", 60, 80,
                66, List.of("Java"), List.of(), "saran", List.of("belajar"), T0));
        MatchResult m2 = w.matches().add(new MatchResult(null, c2.getId(), j2.getId(), "Data - PT B", 10, 20,
                13, List.of(), List.of("Git", "Docker"), "saran2", List.of(), T0.plusMinutes(1)));
        assertThat(w.matches().findAll()).hasSize(2);
        MatchResult mLoaded = w.matches().findById(m2.getId()).orElseThrow();
        assertThat(mLoaded.getJobTitle()).isEqualTo("Data - PT B");
        assertThat(mLoaded.getRuleScore()).isEqualTo(10);
        assertThat(mLoaded.getAiScore()).isEqualTo(20);
        assertThat(mLoaded.getFinalScore()).isEqualTo(13);
        assertThat(mLoaded.getMatchedSkills()).isEmpty();
        assertThat(mLoaded.getMissingSkills()).containsExactly("Git", "Docker");
        assertThat(mLoaded.getAdvice()).isEqualTo("saran2");
        assertThat(mLoaded.getLearningSuggestions()).isEmpty();
        assertThat(w.matches().findById(999)).isEmpty();
        assertThat(w.matches().findByCvId(c1.getId())).extracting(MatchResult::getId).containsExactly(m1.getId());
        assertThat(w.matches().findByUserId(a.getId())).extracting(MatchResult::getId)
                .containsExactly(m2.getId(), m1.getId());
        assertThat(w.matches().findByUserId(b.getId())).isEmpty();
        assertThat(w.matches().deleteById(m1.getId())).isTrue();
        assertThat(w.matches().deleteById(m1.getId())).isFalse();

        assertThat(w.jobs().deleteById(j2.getId())).isTrue();
        assertThat(w.jobs().deleteById(j2.getId())).isFalse();
        assertThat(w.cvs().deleteById(c1.getId())).isTrue();
        assertThat(w.cvs().deleteById(c1.getId())).isFalse();
        assertThat(w.skills().deleteById(git.getId())).isTrue();
        assertThat(w.skills().deleteById(git.getId())).isFalse();
    }

    private static void verifyUsers(IUserRepository repo, User a, User b) {
        assertThat(a.getId()).isNotNull();
        assertThat(repo.findAll()).hasSize(2);
        assertThat(repo.findById(a.getId())).isPresent();
        assertThat(repo.findById(999)).isEmpty();
        assertThat(repo.findByUsername("BUDI")).isPresent();
        assertThat(repo.findByUsername("nope")).isEmpty();
        assertThat(repo.findBy(u -> u.getRole() == Role.ADMIN)).hasSize(1);

        a.setFullName("Budi Baru");
        a.setPhotoPath("f.png");
        a.setPasswordHash("h2");
        repo.update(a);
        User reloaded = repo.findById(a.getId()).orElseThrow();
        assertThat(reloaded.getFullName()).isEqualTo("Budi Baru");
        assertThat(reloaded.getPhotoPath()).isEqualTo("f.png");
        assertThat(reloaded.getPasswordHash()).isEqualTo("h2");
        assertThat(reloaded.getRole()).isEqualTo(Role.USER);
        assertThat(b.getRole()).isEqualTo(Role.ADMIN);

        User temp = repo.add(new User(null, "sementara", "h", "Sementara", Role.USER, null));
        assertThat(repo.deleteById(temp.getId())).isTrue();
        assertThat(repo.deleteById(temp.getId())).isFalse();
    }

    @Test
    void inMemorySkillUsageCounter() {
        SkillRepository repo = new SkillRepository();
        Skill s = repo.add(new Skill(null, "Java", SkillCategory.LAINNYA));
        assertThat(repo.usageCount(s.getId())).isZero();
        repo.setUsage(s.getId(), 3);
        assertThat(repo.usageCount(s.getId())).isEqualTo(3);
    }

    @Test
    void jdbcCountsSkillUsageAndCascadesDeletes() {
        World w = jdbc();
        User u = w.users().add(new User(null, "u", "h", "U", Role.USER, null));
        Skill java = w.skills().add(new Skill(null, "Java", SkillCategory.LAINNYA));
        Cv cv = w.cvs().add(new Cv(null, u.getId(), "CV", "S", "E", "X", null, List.of(java), T0));
        JobPosting job = w.jobs().add(new JobPosting(null, "J", "C", "F", JobLevel.MAGANG, "L", "D",
                List.of(java), T0));
        w.analyses().add(new CvAnalysis(null, cv.getId(), "r", List.of("k"), List.of(), List.of(), T0));
        w.matches().add(new MatchResult(null, cv.getId(), job.getId(), "J - C", 1, 2, 1, List.of("Java"),
                List.of(), "a", List.of(), T0));

        assertThat(w.skills().usageCount(java.getId())).isEqualTo(2);
        assertThatThrownBy(() -> w.skills().deleteById(java.getId())).isInstanceOf(RuntimeException.class);

        assertThat(w.cvs().deleteById(cv.getId())).isTrue();
        assertThat(w.analyses().findAll()).isEmpty();
        assertThat(w.matches().findAll()).isEmpty();
        assertThat(w.skills().usageCount(java.getId())).isEqualTo(1);
        assertThat(w.jobs().deleteById(job.getId())).isTrue();
        assertThat(w.skills().usageCount(java.getId())).isZero();
        assertThat(w.skills().deleteById(java.getId())).isTrue();
    }
}
