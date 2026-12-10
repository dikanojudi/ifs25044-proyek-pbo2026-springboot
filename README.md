# CVLens: Analisis CV, Skill Gap, dan Skor Kecocokan Lowongan Berbasis AI
Proyek Akhir PBO 2026 (Spring Boot + Vaadin + JDBC + AI), arsitektur Clean Architecture.

## Jalankan (Windows PowerShell)
1. Salin `.env.example` -> `.env`, isi `DB_*`, `ROOT_*`, `OPENAI_*`
2. Buat database PostgreSQL sesuai `DB_DATABASE` (tabel dibuat otomatis, katalog skill dan lowongan contoh di-seed otomatis)
3. `.\mvnw.cmd spring-boot:run` -> http://localhost:8080 (Linux/macOS: `./mvnw spring-boot:run`)

Login admin memakai `ROOT_USERNAME` / `ROOT_PASSWORD`.

## Test + coverage (Jacoco 100%, view & auth dikecualikan)
`.\mvnw.cmd clean verify` -> laporan: `target/site/jacoco/index.html`

## Build produksi (dipakai Jenkins)
`./mvnw -B clean verify -Pproduction`

## CI/CD
`Jenkinsfile` dan `sonar-project.properties` disalin dari modul praktikum
(Checkout, Build & Test, Trivy, SonarQube, Quality Gate, Package, Publish, Deploy ke Delcom).

## Arsitektur
domain (entity, exception, port, scoring) <- usecase <- adapter (jdbc, ai, security, storage, presenter) <- framework (Vaadin view, auth)
Wiring ada di `config/AppConfig`.

## Fitur
- Registrasi/login (password BCrypt), peran USER dan ADMIN
- CRUD CV (judul, ringkasan, pendidikan, pengalaman, skill, foto + zoom)
- Review CV oleh AI (preview lalu simpan) dan pencocokan CV dengan lowongan (skor 70% aturan + 30% AI, skill gap)
- ADMIN: kelola lowongan dan skill, lihat CV pengguna lain (read-only)
