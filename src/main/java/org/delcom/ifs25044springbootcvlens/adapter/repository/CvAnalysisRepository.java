package org.delcom.ifs25044springbootcvlens.adapter.repository;

import org.delcom.ifs25044springbootcvlens.domain.entity.CvAnalysis;
import org.delcom.ifs25044springbootcvlens.domain.repository.ICvAnalysisRepository;
import org.delcom.ifs25044springbootcvlens.domain.repository.ICvRepository;
import java.util.Comparator;
import java.util.List;

/** Implementasi in-memory ICvAnalysisRepository (untuk unit test). */
public class CvAnalysisRepository extends InMemoryRepository<CvAnalysis> implements ICvAnalysisRepository {

    private static final Comparator<CvAnalysis> NEWEST =
            Comparator.comparing(CvAnalysis::getCreatedAt).thenComparing(CvAnalysis::getId).reversed();

    private final ICvRepository cvs;

    public CvAnalysisRepository(ICvRepository cvs) {
        this.cvs = cvs;
    }

    @Override
    protected void assignId(CvAnalysis entity, int id) {
        entity.setId(id);
    }

    @Override
    public List<CvAnalysis> findByCvId(int cvId) {
        return findBy(a -> a.getCvId() == cvId).stream().sorted(NEWEST).toList();
    }

    @Override
    public List<CvAnalysis> findByUserId(int userId) {
        return findBy(a -> cvs.findByUserId(userId).stream().anyMatch(cv -> cv.getId() == a.getCvId())).stream()
                .sorted(NEWEST).toList();
    }
}
