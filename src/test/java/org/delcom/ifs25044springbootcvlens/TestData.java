package org.delcom.ifs25044springbootcvlens;

import org.delcom.ifs25044springbootcvlens.domain.entity.Cv;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobLevel;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobPosting;
import org.delcom.ifs25044springbootcvlens.domain.entity.Skill;
import org.delcom.ifs25044springbootcvlens.domain.entity.SkillCategory;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/** Pembuat data uji yang dipakai bersama. */
public final class TestData {

    public static final LocalDateTime T0 = LocalDateTime.of(2026, 3, 5, 9, 0);

    private TestData() {
    }

    public static List<Skill> skills(String... names) {
        return Arrays.stream(names).map(n -> new Skill(null, n, SkillCategory.LAINNYA)).toList();
    }

    public static Cv cv(int userId, String title, LocalDateTime createdAt, String... skillNames) {
        return new Cv(null, userId, title, "Ringkasan " + title, "S1 Informatika", "Membangun proyek web",
                null, skills(skillNames), createdAt);
    }

    public static JobPosting job(String title, String company, JobLevel level, LocalDateTime createdAt,
                                 String description, String... skillNames) {
        return new JobPosting(null, title, company, "Backend", level, "Medan", description,
                skills(skillNames), createdAt);
    }
}
