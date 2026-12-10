package org.delcom.ifs25044springbootcvlens.usecase;

import org.delcom.ifs25044springbootcvlens.domain.entity.CvAnalysis;
import org.delcom.ifs25044springbootcvlens.domain.entity.CvLensSummary;
import org.delcom.ifs25044springbootcvlens.domain.entity.MatchResult;
import org.delcom.ifs25044springbootcvlens.domain.exception.EntityNotFoundException;
import org.delcom.ifs25044springbootcvlens.domain.exception.ValidationException;
import org.delcom.ifs25044springbootcvlens.domain.repository.ICvAnalysisRepository;
import org.delcom.ifs25044springbootcvlens.domain.repository.ICvRepository;
import org.delcom.ifs25044springbootcvlens.domain.repository.IMatchResultRepository;
import java.util.List;

/** Riwayat hasil analisis dan ringkasan dashboard. */
public class HistoryUseCase {

    private final ICvRepository cvs;
    private final ICvAnalysisRepository analyses;
    private final IMatchResultRepository matches;
    private final CvUseCase cvUseCase;

    public HistoryUseCase(ICvRepository cvs, ICvAnalysisRepository analyses,
                          IMatchResultRepository matches, CvUseCase cvUseCase) {
        this.cvs = cvs;
        this.analyses = analyses;
        this.matches = matches;
        this.cvUseCase = cvUseCase;
    }

    public CvLensSummary getSummary(int userId) {
        int best = matches.findByUserId(userId).stream().mapToInt(MatchResult::getFinalScore).max().orElse(0);
        return new CvLensSummary(cvs.findByUserId(userId).size(), analyses.findByUserId(userId).size(),
                matches.findByUserId(userId).size(), best);
    }

    /** Review milik CV tertentu; hanya untuk pemilik CV. */
    public List<CvAnalysis> analysesOf(int userId, Integer cvId)
            throws ValidationException, EntityNotFoundException {
        return analyses.findByCvId(cvUseCase.getOwnedCv(userId, cvId).getId());
    }

    public List<MatchResult> matchesOf(int userId, Integer cvId)
            throws ValidationException, EntityNotFoundException {
        return matches.findByCvId(cvUseCase.getOwnedCv(userId, cvId).getId());
    }
}
