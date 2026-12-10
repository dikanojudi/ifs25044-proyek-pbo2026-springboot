package org.delcom.ifs25044springbootcvlens.usecase;

import org.delcom.ifs25044springbootcvlens.domain.entity.JobLevel;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobPosting;
import org.delcom.ifs25044springbootcvlens.domain.entity.Skill;
import org.delcom.ifs25044springbootcvlens.domain.entity.SkillCategory;
import org.delcom.ifs25044springbootcvlens.domain.repository.IJobRepository;
import org.delcom.ifs25044springbootcvlens.domain.repository.ISkillRepository;
import java.time.LocalDateTime;
import java.util.List;

/** Data awal: katalog skill dan lowongan contoh (bidang IT/magang). Aman dipanggil berulang. */
public class SeedUseCase {

    private record SkillSeed(String name, SkillCategory category) {
    }

    private record JobSeed(String title, String company, String field, JobLevel level, String location,
                           String description, List<String> skills) {
    }

    private static final List<SkillSeed> SKILLS = List.of(
            bahasa("Java"), bahasa("Python"), bahasa("JavaScript"), bahasa("TypeScript"), bahasa("PHP"),
            bahasa("C#"), bahasa("Kotlin"), bahasa("Dart"), bahasa("SQL"), bahasa("HTML"), bahasa("CSS"),
            framework("Spring Boot"), framework("Vaadin"), framework("Laravel"), framework("React"),
            framework("Vue.js"), framework("Node.js"), framework("Express.js"), framework("Flutter"),
            framework("Django"), framework("Bootstrap"),
            db("PostgreSQL"), db("MySQL"), db("MongoDB"), db("Redis"),
            tool("Git"), tool("Docker"), tool("Jenkins"), tool("SonarQube"), tool("CI/CD"), tool("Linux"),
            tool("REST API"), tool("Postman"), tool("Maven"), tool("Figma"), tool("Unit Testing"), tool("UML"),
            soft("Komunikasi"), soft("Kerja Tim"), soft("Manajemen Waktu"), soft("Pemecahan Masalah"),
            soft("Bahasa Inggris"),
            new SkillSeed("Data Analysis", SkillCategory.LAINNYA),
            new SkillSeed("Machine Learning", SkillCategory.LAINNYA),
            new SkillSeed("Cloud Computing", SkillCategory.LAINNYA));

    private static final List<JobSeed> JOBS = List.of(
            new JobSeed("Backend Developer Intern", "PT Nusantara Digital", "Backend", JobLevel.MAGANG, "Medan",
                    "Membantu membangun dan memelihara REST API untuk produk internal. Menulis kode bersih, "
                            + "melakukan pengujian, dan mendokumentasikan layanan bersama tim.",
                    List.of("Java", "Spring Boot", "PostgreSQL", "REST API", "Git", "Kerja Tim")),
            new JobSeed("Frontend Developer Intern", "Kreasi Web Studio", "Frontend", JobLevel.MAGANG, "Remote",
                    "Membuat tampilan web responsif dari desain yang diberikan, berkolaborasi dengan desainer, "
                            + "dan memperbaiki bug tampilan pada aplikasi klien.",
                    List.of("HTML", "CSS", "JavaScript", "React", "Git", "Figma")),
            new JobSeed("Fullstack Developer Junior", "Teknologi Sumatera", "Fullstack", JobLevel.JUNIOR, "Medan",
                    "Mengembangkan fitur dari tampilan sampai database untuk aplikasi manajemen bisnis. "
                            + "Menulis API, membuat halaman, dan menguji hasilnya.",
                    List.of("JavaScript", "Node.js", "Express.js", "React", "PostgreSQL", "Git", "REST API")),
            new JobSeed("Mobile Developer Intern", "Aplikasi Anak Negeri", "Mobile", JobLevel.MAGANG, "Bandung",
                    "Membantu pengembangan aplikasi mobile lintas platform, menghubungkan aplikasi dengan API, "
                            + "dan melakukan uji coba di berbagai perangkat.",
                    List.of("Dart", "Flutter", "REST API", "Git", "Pemecahan Masalah")),
            new JobSeed("Data Analyst Intern", "Data Insight Indonesia", "Data", JobLevel.MAGANG, "Jakarta",
                    "Membersihkan data, membuat laporan dan visualisasi, serta menyampaikan temuan kepada "
                            + "tim bisnis dengan bahasa yang mudah dipahami.",
                    List.of("Python", "SQL", "Data Analysis", "Komunikasi", "MySQL")),
            new JobSeed("Machine Learning Intern", "Cerdas Labs", "Data", JobLevel.MAGANG, "Remote",
                    "Membantu menyiapkan data, melatih dan mengevaluasi model sederhana, serta menuliskan "
                            + "hasil eksperimen dengan rapi.",
                    List.of("Python", "Machine Learning", "Data Analysis", "Git", "Bahasa Inggris")),
            new JobSeed("DevOps Engineer Intern", "Cloud Nusantara", "DevOps", JobLevel.MAGANG, "Jakarta",
                    "Membantu mengelola pipeline CI/CD, kontainer, dan server Linux. Mempelajari praktik "
                            + "deployment otomatis bersama tim infrastruktur.",
                    List.of("Linux", "Docker", "Jenkins", "CI/CD", "Git", "SonarQube")),
            new JobSeed("QA Engineer Intern", "Kualitas Perangkat Lunak", "QA", JobLevel.MAGANG, "Medan",
                    "Menyusun skenario pengujian, melakukan pengujian manual dan otomatis, serta melaporkan "
                            + "bug dengan jelas kepada developer.",
                    List.of("Unit Testing", "Postman", "REST API", "Java", "Komunikasi", "Pemecahan Masalah")),
            new JobSeed("Web Developer PHP Junior", "Solusi Bisnis Kita", "Backend", JobLevel.JUNIOR, "Surabaya",
                    "Mengembangkan dan memelihara aplikasi web berbasis PHP untuk klien UMKM, termasuk "
                            + "integrasi database dan perbaikan bug.",
                    List.of("PHP", "Laravel", "MySQL", "HTML", "CSS", "Git")),
            new JobSeed("Software Engineer Junior (Java)", "Fintek Mandiri", "Backend", JobLevel.JUNIOR, "Jakarta",
                    "Membangun layanan backend yang aman dan terukur untuk produk keuangan. Menerapkan prinsip "
                            + "OOP, menulis unit test, dan ikut code review.",
                    List.of("Java", "Spring Boot", "PostgreSQL", "Docker", "Unit Testing", "UML", "Maven")));

    private final ISkillRepository skillRepository;
    private final IJobRepository jobRepository;

    public SeedUseCase(ISkillRepository skillRepository, IJobRepository jobRepository) {
        this.skillRepository = skillRepository;
        this.jobRepository = jobRepository;
    }

    public void seedIfEmpty() {
        if (skillRepository.findAll().isEmpty()) {
            SKILLS.forEach(s -> skillRepository.add(new Skill(null, s.name(), s.category())));
        }
        if (jobRepository.findAll().isEmpty()) {
            for (JobSeed seed : JOBS) {
                List<Skill> skills = seed.skills().stream()
                        .map(name -> skillRepository.findByName(name).orElseThrow())
                        .toList();
                jobRepository.add(new JobPosting(null, seed.title(), seed.company(), seed.field(),
                        seed.level(), seed.location(), seed.description(), skills, LocalDateTime.now()));
            }
        }
    }

    private static SkillSeed bahasa(String name) {
        return new SkillSeed(name, SkillCategory.BAHASA_PEMROGRAMAN);
    }

    private static SkillSeed framework(String name) {
        return new SkillSeed(name, SkillCategory.FRAMEWORK);
    }

    private static SkillSeed db(String name) {
        return new SkillSeed(name, SkillCategory.DATABASE);
    }

    private static SkillSeed tool(String name) {
        return new SkillSeed(name, SkillCategory.TOOLS);
    }

    private static SkillSeed soft(String name) {
        return new SkillSeed(name, SkillCategory.SOFT_SKILL);
    }
}
