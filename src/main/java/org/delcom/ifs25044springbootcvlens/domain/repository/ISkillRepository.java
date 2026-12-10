package org.delcom.ifs25044springbootcvlens.domain.repository;

import org.delcom.ifs25044springbootcvlens.domain.entity.Skill;
import java.util.Optional;

public interface ISkillRepository extends IRepository<Skill, Integer> {
    /** Pencarian nama tanpa membedakan huruf besar/kecil. */
    Optional<Skill> findByName(String name);

    /** Jumlah CV dan lowongan yang memakai skill ini. */
    int usageCount(int skillId);
}
