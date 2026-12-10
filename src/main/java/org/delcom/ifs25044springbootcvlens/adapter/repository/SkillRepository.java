package org.delcom.ifs25044springbootcvlens.adapter.repository;

import org.delcom.ifs25044springbootcvlens.domain.entity.Skill;
import org.delcom.ifs25044springbootcvlens.domain.repository.ISkillRepository;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Implementasi in-memory ISkillRepository (untuk unit test). */
public class SkillRepository extends InMemoryRepository<Skill> implements ISkillRepository {

    private final Map<Integer, Integer> usage = new HashMap<>();

    @Override
    protected void assignId(Skill entity, int id) {
        entity.setId(id);
    }

    @Override
    public Optional<Skill> findByName(String name) {
        return store.values().stream().filter(s -> s.getName().equalsIgnoreCase(name)).findFirst();
    }

    @Override
    public int usageCount(int skillId) {
        return usage.getOrDefault(skillId, 0);
    }

    /** Menandai skill dipakai (hanya untuk skenario uji). */
    public void setUsage(int skillId, int count) {
        usage.put(skillId, count);
    }
}
