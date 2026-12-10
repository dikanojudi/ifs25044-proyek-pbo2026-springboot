package org.delcom.ifs25044springbootcvlens.domain.repository;

import org.delcom.ifs25044springbootcvlens.domain.entity.CvAnalysis;
import java.util.List;

public interface ICvAnalysisRepository extends IRepository<CvAnalysis, Integer> {
    /** Terbaru di atas. */
    List<CvAnalysis> findByCvId(int cvId);

    /** Seluruh review milik user (lewat CV-nya), terbaru di atas. */
    List<CvAnalysis> findByUserId(int userId);
}
