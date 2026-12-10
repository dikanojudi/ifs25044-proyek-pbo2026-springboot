package org.delcom.ifs25044springbootcvlens.adapter.repository;

import org.delcom.ifs25044springbootcvlens.domain.entity.Cv;
import org.delcom.ifs25044springbootcvlens.domain.repository.ICvRepository;
import java.util.Comparator;
import java.util.List;

/** Implementasi in-memory ICvRepository (untuk unit test). */
public class CvRepository extends InMemoryRepository<Cv> implements ICvRepository {

    @Override
    protected void assignId(Cv entity, int id) {
        entity.setId(id);
    }

    @Override
    public List<Cv> findByUserId(int userId) {
        return findBy(cv -> cv.getUserId() == userId).stream()
                .sorted(Comparator.comparing(Cv::getCreatedAt).thenComparing(Cv::getId).reversed())
                .toList();
    }

    @Override
    public Cv update(Cv cv) {
        store.put(cv.getId(), cv);
        return cv;
    }
}
