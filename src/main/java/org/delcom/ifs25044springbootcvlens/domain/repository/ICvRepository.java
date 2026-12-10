package org.delcom.ifs25044springbootcvlens.domain.repository;

import org.delcom.ifs25044springbootcvlens.domain.entity.Cv;
import java.util.List;

public interface ICvRepository extends IRepository<Cv, Integer> {
    /** CV milik user, terbaru di atas. */
    List<Cv> findByUserId(int userId);

    Cv update(Cv cv);
}
