package org.delcom.ifs25044springbootcvlens.domain.scoring;

import org.delcom.ifs25044springbootcvlens.domain.entity.Cv;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobPosting;

/**
 * Satu cara menghitung skor kecocokan berbasis aturan (tanpa AI).
 * MatchScorer hanya mengenal interface ini, sehingga strategi baru cukup ditambah sebagai kelas baru.
 */
public interface ScoringStrategy {

    String name();

    /** Bobot strategi dalam skor aturan. */
    double weight();

    /** Skor 0-100. */
    int score(Cv cv, JobPosting job);
}
