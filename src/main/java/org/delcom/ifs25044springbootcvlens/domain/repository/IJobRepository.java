package org.delcom.ifs25044springbootcvlens.domain.repository;

import org.delcom.ifs25044springbootcvlens.domain.entity.JobPosting;

public interface IJobRepository extends IRepository<JobPosting, Integer> {
    JobPosting update(JobPosting job);
}
