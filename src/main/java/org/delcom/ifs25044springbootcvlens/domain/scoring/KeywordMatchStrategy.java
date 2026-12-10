package org.delcom.ifs25044springbootcvlens.domain.scoring;

import org.delcom.ifs25044springbootcvlens.domain.entity.Cv;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobPosting;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/** Skor = persentase kata penting di deskripsi lowongan yang juga muncul di teks CV. */
public class KeywordMatchStrategy implements ScoringStrategy {

    @Override
    public String name() {
        return "Kecocokan Kata Kunci";
    }

    @Override
    public double weight() {
        return 0.2;
    }

    @Override
    public int score(Cv cv, JobPosting job) {
        Set<String> jobWords = words(job.getDescription());
        if (jobWords.isEmpty()) {
            return 0;
        }
        Set<String> cvWords = words(cv.fullText());
        long found = jobWords.stream().filter(cvWords::contains).count();
        return (int) Math.round(found * 100.0 / jobWords.size());
    }

    /** Kata unik huruf kecil dengan panjang minimal 5 huruf. */
    private static Set<String> words(String text) {
        return Arrays.stream(text.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}+#.]+"))
                .filter(w -> w.length() >= 5)
                .collect(Collectors.toSet());
    }
}
