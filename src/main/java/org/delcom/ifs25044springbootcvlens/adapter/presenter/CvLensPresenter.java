package org.delcom.ifs25044springbootcvlens.adapter.presenter;

import org.delcom.ifs25044springbootcvlens.domain.entity.Cv;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobPosting;
import org.delcom.ifs25044springbootcvlens.domain.entity.MatchResult;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Format teks untuk tampilan. Entity tidak bertanggung jawab atas format. */
public class CvLensPresenter {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    public String formatDateTime(LocalDateTime time) {
        return DATE_TIME.format(time);
    }

    /** Label hasil skor: >= 75 sangat cocok, >= 50 cukup cocok, selain itu perlu ditingkatkan. */
    public String scoreLabel(int score) {
        if (score >= 75) {
            return "Sangat cocok";
        }
        return score >= 50 ? "Cukup cocok" : "Perlu ditingkatkan";
    }

    /** Kelas CSS untuk warna skor (lihat styles.css). */
    public String scoreCssClass(int score) {
        if (score >= 75) {
            return "score-high";
        }
        return score >= 50 ? "score-mid" : "score-low";
    }

    public String cvSavedMessage(Cv cv) {
        return "CV \"" + cv.getTitle() + "\" berhasil disimpan";
    }

    public String cvDeletedMessage(Integer id) {
        return "CV [" + id + "] berhasil dihapus";
    }

    public String reviewSavedMessage() {
        return "Hasil review AI berhasil disimpan";
    }

    public String matchSavedMessage(MatchResult result) {
        return "Hasil pencocokan \"" + result.getJobTitle() + "\" (" + result.getFinalScore()
                + ") berhasil disimpan";
    }

    public String jobSavedMessage(JobPosting job) {
        return "Lowongan \"" + job.getTitle() + "\" berhasil disimpan";
    }

    public String jobDeletedMessage(Integer id) {
        return "Lowongan [" + id + "] berhasil dihapus";
    }
}
