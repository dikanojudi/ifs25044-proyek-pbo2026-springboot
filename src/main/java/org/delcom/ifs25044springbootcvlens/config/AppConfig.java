package org.delcom.ifs25044springbootcvlens.config;

import org.delcom.ifs25044springbootcvlens.adapter.ai.OpenAiCvLensService;
import org.delcom.ifs25044springbootcvlens.adapter.presenter.CvLensPresenter;
import org.delcom.ifs25044springbootcvlens.adapter.repository.JdbcCvAnalysisRepository;
import org.delcom.ifs25044springbootcvlens.adapter.repository.JdbcCvRepository;
import org.delcom.ifs25044springbootcvlens.adapter.repository.JdbcJobRepository;
import org.delcom.ifs25044springbootcvlens.adapter.repository.JdbcMatchResultRepository;
import org.delcom.ifs25044springbootcvlens.adapter.repository.JdbcSkillRepository;
import org.delcom.ifs25044springbootcvlens.adapter.repository.JdbcUserRepository;
import org.delcom.ifs25044springbootcvlens.adapter.repository.SchemaInitializer;
import org.delcom.ifs25044springbootcvlens.adapter.security.BCryptPasswordHasher;
import org.delcom.ifs25044springbootcvlens.adapter.storage.FileStorage;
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
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Composition Root: seluruh wiring bean ada di sini (bukan new tersebar di view). */
@Configuration
public class AppConfig {

    @Bean
    public IPasswordHasher passwordHasher() {
        return new BCryptPasswordHasher();
    }

    @Bean
    public IUserRepository userRepository(DataSource dataSource) {
        SchemaInitializer.initialize(dataSource);
        return new JdbcUserRepository(dataSource);
    }

    @Bean
    public ISkillRepository skillRepository(DataSource dataSource) {
        return new JdbcSkillRepository(dataSource);
    }

    @Bean
    public ICvRepository cvRepository(DataSource dataSource) {
        return new JdbcCvRepository(dataSource);
    }

    @Bean
    public IJobRepository jobRepository(DataSource dataSource) {
        return new JdbcJobRepository(dataSource);
    }

    @Bean
    public ICvAnalysisRepository cvAnalysisRepository(DataSource dataSource) {
        return new JdbcCvAnalysisRepository(dataSource);
    }

    @Bean
    public IMatchResultRepository matchResultRepository(DataSource dataSource) {
        return new JdbcMatchResultRepository(dataSource);
    }

    @Bean
    public ICvLensAiService cvLensAiService(
            @Value("${app.openai.endpoint}") String endpoint,
            @Value("${app.openai.key}") String key,
            @Value("${app.openai.model}") String model) {
        return new OpenAiCvLensService(endpoint, key, model);
    }

    @Bean
    public MatchScorer matchScorer() {
        return MatchScorer.defaultScorer();
    }

    @Bean
    public AuthUseCase authUseCase(IUserRepository userRepository, IPasswordHasher hasher) {
        return new AuthUseCase(userRepository, hasher);
    }

    @Bean
    public UserUseCase userUseCase(IUserRepository userRepository, IPasswordHasher hasher) {
        return new UserUseCase(userRepository, hasher);
    }

    @Bean
    public SkillUseCase skillUseCase(ISkillRepository skillRepository) {
        return new SkillUseCase(skillRepository);
    }

    @Bean
    public CvUseCase cvUseCase(ICvRepository cvRepository, SkillUseCase skillUseCase) {
        return new CvUseCase(cvRepository, skillUseCase);
    }

    @Bean
    public JobUseCase jobUseCase(IJobRepository jobRepository, SkillUseCase skillUseCase) {
        return new JobUseCase(jobRepository, skillUseCase);
    }

    @Bean
    public CvLensAiUseCase cvLensAiUseCase(ICvLensAiService aiService, CvUseCase cvUseCase,
                                           JobUseCase jobUseCase, ICvAnalysisRepository analyses,
                                           IMatchResultRepository matches, MatchScorer scorer) {
        return new CvLensAiUseCase(aiService, cvUseCase, jobUseCase, analyses, matches, scorer);
    }

    @Bean
    public HistoryUseCase historyUseCase(ICvRepository cvRepository, ICvAnalysisRepository analyses,
                                         IMatchResultRepository matches, CvUseCase cvUseCase) {
        return new HistoryUseCase(cvRepository, analyses, matches, cvUseCase);
    }

    @Bean
    public SeedUseCase seedUseCase(ISkillRepository skillRepository, IJobRepository jobRepository) {
        return new SeedUseCase(skillRepository, jobRepository);
    }

    @Bean
    public CvLensPresenter cvLensPresenter() {
        return new CvLensPresenter();
    }

    @Bean
    public FileStorage fileStorage(@Value("${app.upload-dir}") String uploadDir) {
        return new FileStorage(uploadDir);
    }

    @Bean
    public ApplicationRunner seedRootAdmin(
            AuthUseCase authUseCase,
            @Value("${app.root-username}") String rootUsername,
            @Value("${app.root-password}") String rootPassword) {
        return args -> authUseCase.ensureRootAdmin(rootUsername, rootPassword);
    }

    @Bean
    public ApplicationRunner seedCatalog(SeedUseCase seedUseCase) {
        return args -> seedUseCase.seedIfEmpty();
    }
}
