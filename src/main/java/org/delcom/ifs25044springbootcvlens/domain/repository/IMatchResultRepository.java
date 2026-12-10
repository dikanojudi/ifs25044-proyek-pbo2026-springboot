package org.delcom.ifs25044springbootcvlens.domain.repository;

import org.delcom.ifs25044springbootcvlens.domain.entity.MatchResult;
import java.util.List;

public interface IMatchResultRepository extends IRepository<MatchResult, Integer> {
    /** Terbaru di atas. */
    List<MatchResult> findByCvId(int cvId);

    /** Seluruh hasil pencocokan milik user (lewat CV-nya), terbaru di atas. */
    List<MatchResult> findByUserId(int userId);
}
