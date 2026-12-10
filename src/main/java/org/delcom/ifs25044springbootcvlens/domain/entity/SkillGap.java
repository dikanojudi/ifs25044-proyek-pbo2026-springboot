package org.delcom.ifs25044springbootcvlens.domain.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/** Perbandingan skill CV dengan skill yang dibutuhkan lowongan. */
public record SkillGap(List<String> matched, List<String> missing) {

    public static SkillGap of(Cv cv, JobPosting job) {
        Set<String> owned = cv.getSkills().stream()
                .map(s -> s.getName().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (String name : job.skillNames()) {
            (owned.contains(name.toLowerCase(Locale.ROOT)) ? matched : missing).add(name);
        }
        return new SkillGap(matched, missing);
    }
}
