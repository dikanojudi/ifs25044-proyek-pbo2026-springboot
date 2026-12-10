package org.delcom.ifs25044springbootcvlens.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.delcom.ifs25044springbootcvlens.adapter.storage.FileStorage;
import org.delcom.ifs25044springbootcvlens.domain.entity.Role;
import org.delcom.ifs25044springbootcvlens.domain.repository.ICvAnalysisRepository;
import org.delcom.ifs25044springbootcvlens.domain.repository.ICvLensAiService;
import org.delcom.ifs25044springbootcvlens.domain.repository.ICvRepository;
import org.delcom.ifs25044springbootcvlens.domain.repository.IJobRepository;
import org.delcom.ifs25044springbootcvlens.domain.repository.IMatchResultRepository;
import org.delcom.ifs25044springbootcvlens.domain.repository.IPasswordHasher;
import org.delcom.ifs25044springbootcvlens.domain.repository.ISkillRepository;
import org.delcom.ifs25044springbootcvlens.domain.repository.IUserRepository;
import org.delcom.ifs25044springbootcvlens.domain.scoring.MatchScorer;
import org.delcom.ifs25044springbootcvlens.usecase.AuthUseCase;
import org.delcom.ifs25044springbootcvlens.usecase.CvLensAiUseCase;
import org.delcom.ifs25044springbootcvlens.usecase.CvUseCase;
import org.delcom.ifs25044springbootcvlens.usecase.HistoryUseCase;
import org.delcom.ifs25044springbootcvlens.usecase.JobUseCase;
import org.delcom.ifs25044springbootcvlens.usecase.SeedUseCase;
import org.delcom.ifs25044springbootcvlens.usecase.SkillUseCase;
import org.delcom.ifs25044springbootcvlens.usecase.UserUseCase;
import java.nio.file.Path;
import java.util.UUID;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

/** Menguji wiring Composition Root tanpa menyalakan Spring/Vaadin. */
class AppConfigTest {

    @Test
    void wiresAllBeansAndSeedsData(@TempDir Path dir) throws Exception {
        DataSource ds = new DriverManagerDataSource(
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "sa", "");
        AppConfig config = new AppConfig();

        IPasswordHasher hasher = config.passwordHasher();
        IUserRepository users = config.userRepository(ds);
        ISkillRepository skillRepo = config.skillRepository(ds);
        ICvRepository cvRepo = config.cvRepository(ds);
        IJobRepository jobRepo = config.jobRepository(ds);
        ICvAnalysisRepository analyses = config.cvAnalysisRepository(ds);
        IMatchResultRepository matches = config.matchResultRepository(ds);
        ICvLensAiService aiService = config.cvLensAiService("http://localhost:1/v1", "k", "m");
        MatchScorer scorer = config.matchScorer();
        AuthUseCase auth = config.authUseCase(users, hasher);
        UserUseCase userUseCase = config.userUseCase(users, hasher);
        SkillUseCase skills = config.skillUseCase(skillRepo);
        CvUseCase cvUseCase = config.cvUseCase(cvRepo, skills);
        JobUseCase jobUseCase = config.jobUseCase(jobRepo, skills);
        CvLensAiUseCase ai = config.cvLensAiUseCase(aiService, cvUseCase, jobUseCase, analyses, matches, scorer);
        HistoryUseCase history = config.historyUseCase(cvRepo, analyses, matches, cvUseCase);
        SeedUseCase seed = config.seedUseCase(skillRepo, jobRepo);
        FileStorage storage = config.fileStorage(dir.toString());

        assertThat(aiService).isNotNull();
        assertThat(userUseCase).isNotNull();
        assertThat(ai).isNotNull();
        assertThat(config.cvLensPresenter()).isNotNull();
        assertThat(storage.root()).isEqualTo(dir.toAbsolutePath().normalize());

        config.seedRootAdmin(auth, "root", "rahasia123").run(null);
        config.seedRootAdmin(auth, "root", "rahasia123").run(null); // idempotent
        assertThat(users.findByUsername("root").orElseThrow().getRole()).isEqualTo(Role.ADMIN);
        assertThat(users.findAll()).hasSize(1);

        config.seedCatalog(seed).run(null);
        config.seedCatalog(seed).run(null); // idempotent
        assertThat(jobUseCase.listJobs()).hasSize(10);
        assertThat(skills.listSkills()).hasSizeGreaterThan(40);
        assertThat(history.getSummary(1).cvCount()).isZero();
    }
}
