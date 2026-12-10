package org.delcom.ifs25044springbootcvlens.adapter.repository;

import org.delcom.ifs25044springbootcvlens.domain.entity.JobPosting;
import org.delcom.ifs25044springbootcvlens.domain.repository.IJobRepository;

/** Implementasi in-memory IJobRepository (untuk unit test). */
public class JobRepository extends InMemoryRepository<JobPosting> implements IJobRepository {

    @Override
    protected void assignId(JobPosting entity, int id) {
        entity.setId(id);
    }

    @Override
    public JobPosting update(JobPosting job) {
        store.put(job.getId(), job);
        return job;
    }
}
