package org.delcom.ifs25044springbootcvlens.domain.repository;

import org.delcom.ifs25044springbootcvlens.domain.entity.AiCvReview;
import org.delcom.ifs25044springbootcvlens.domain.entity.AiMatchEvaluation;
import org.delcom.ifs25044springbootcvlens.domain.entity.Cv;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobPosting;
import org.delcom.ifs25044springbootcvlens.domain.entity.SkillGap;
import org.delcom.ifs25044springbootcvlens.domain.exception.DomainException;

/** Port layanan AI: review CV dan penilaian kecocokan CV dengan lowongan. */
public interface ICvLensAiService {
    AiCvReview reviewCv(Cv cv) throws DomainException;

    AiMatchEvaluation evaluateMatch(Cv cv, JobPosting job, SkillGap gap) throws DomainException;
}
