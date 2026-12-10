package org.delcom.ifs25044springbootcvlens.adapter.presenter;

import static org.delcom.ifs25044springbootcvlens.TestData.T0;
import static org.delcom.ifs25044springbootcvlens.TestData.cv;
import static org.delcom.ifs25044springbootcvlens.TestData.job;
import static org.assertj.core.api.Assertions.assertThat;

import org.delcom.ifs25044springbootcvlens.domain.entity.JobLevel;
import org.delcom.ifs25044springbootcvlens.domain.entity.MatchResult;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class CvLensPresenterTest {

    private final CvLensPresenter presenter = new CvLensPresenter();

    @Test
    void formatsDateAndMessages() {
        assertThat(presenter.formatDateTime(LocalDateTime.of(2026, 3, 5, 9, 7))).isEqualTo("05-03-2026 09:07");
        assertThat(presenter.cvSavedMessage(cv(1, "CV A", T0))).isEqualTo("CV \"CV A\" berhasil disimpan");
        assertThat(presenter.cvDeletedMessage(4)).isEqualTo("CV [4] berhasil dihapus");
        assertThat(presenter.reviewSavedMessage()).contains("review");
        MatchResult m = new MatchResult(1, 1, 1, "Backend - PT A", 1, 1, 82, List.of(), List.of(), "a", List.of(), T0);
        assertThat(presenter.matchSavedMessage(m)).isEqualTo("Hasil pencocokan \"Backend - PT A\" (82) berhasil disimpan");
        assertThat(presenter.jobSavedMessage(job("Backend", "PT", JobLevel.MAGANG, T0, "d")))
                .isEqualTo("Lowongan \"Backend\" berhasil disimpan");
        assertThat(presenter.jobDeletedMessage(2)).isEqualTo("Lowongan [2] berhasil dihapus");
    }

    @Test
    void scoreLabelAndCssClassHaveThreeLevels() {
        assertThat(presenter.scoreLabel(75)).isEqualTo("Sangat cocok");
        assertThat(presenter.scoreLabel(50)).isEqualTo("Cukup cocok");
        assertThat(presenter.scoreLabel(49)).isEqualTo("Perlu ditingkatkan");
        assertThat(presenter.scoreCssClass(100)).isEqualTo("score-high");
        assertThat(presenter.scoreCssClass(60)).isEqualTo("score-mid");
        assertThat(presenter.scoreCssClass(0)).isEqualTo("score-low");
    }
}
