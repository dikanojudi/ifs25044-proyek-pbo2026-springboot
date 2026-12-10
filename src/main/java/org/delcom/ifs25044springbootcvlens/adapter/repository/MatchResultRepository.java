package org.delcom.ifs25044springbootcvlens.adapter.repository;

import org.delcom.ifs25044springbootcvlens.domain.entity.MatchResult;
import org.delcom.ifs25044springbootcvlens.domain.repository.ICvRepository;
import org.delcom.ifs25044springbootcvlens.domain.repository.IMatchResultRepository;
import java.util.Comparator;
import java.util.List;

/** Implementasi in-memory IMatchResultRepository (untuk unit test). */
public class MatchResultRepository extends InMemoryRepository<MatchResult> implements IMatchResultRepository {

    private static final Comparator<MatchResult> NEWEST =
            Comparator.comparing(MatchResult::getCreatedAt).thenComparing(MatchResult::getId).reversed();

    private final ICvRepository cvs;

    public MatchResultRepository(ICvRepository cvs) {
        this.cvs = cvs;
    }

    @Override
    protected void assignId(MatchResult entity, int id) {
        entity.setId(id);
    }

    @Override
    public List<MatchResult> findByCvId(int cvId) {
        return findBy(m -> m.getCvId() == cvId).stream().sorted(NEWEST).toList();
    }

    @Override
    public List<MatchResult> findByUserId(int userId) {
        return findBy(m -> cvs.findByUserId(userId).stream().anyMatch(cv -> cv.getId() == m.getCvId())).stream()
                .sorted(NEWEST).toList();
    }
}
