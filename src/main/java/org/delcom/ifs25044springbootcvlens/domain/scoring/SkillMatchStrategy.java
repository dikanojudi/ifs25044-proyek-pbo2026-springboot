package org.delcom.ifs25044springbootcvlens.domain.scoring;

import org.delcom.ifs25044springbootcvlens.domain.entity.Cv;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobPosting;
import org.delcom.ifs25044springbootcvlens.domain.entity.SkillGap;

/** Skor = persentase skill lowongan yang dimiliki CV. */
public class SkillMatchStrategy implements ScoringStrategy {

    @Override
    public String name() {
        return "Kecocokan Skill";
    }

    @Override
    public double weight() {
        return 0.8;
    }

    @Override
    public int score(Cv cv, JobPosting job) {
        int required = job.getSkills().size();
        if (required == 0) {
            return 0;
        }
        return (int) Math.round(SkillGap.of(cv, job).matched().size() * 100.0 / required);
    }
}
