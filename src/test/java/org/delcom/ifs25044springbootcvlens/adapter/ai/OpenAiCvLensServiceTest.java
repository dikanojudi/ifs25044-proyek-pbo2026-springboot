package org.delcom.ifs25044springbootcvlens.adapter.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.delcom.ifs25044springbootcvlens.TestData;
import org.delcom.ifs25044springbootcvlens.domain.entity.AiCvReview;
import org.delcom.ifs25044springbootcvlens.domain.entity.AiMatchEvaluation;
import org.delcom.ifs25044springbootcvlens.domain.entity.Cv;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobLevel;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobPosting;
import org.delcom.ifs25044springbootcvlens.domain.entity.SkillGap;
import org.delcom.ifs25044springbootcvlens.domain.exception.DomainException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Memakai HttpServer lokal milik JDK: tidak memanggil server AI sungguhan. */
class OpenAiCvLensServiceTest {

    private HttpServer server;
    private final AtomicReference<String> lastPath = new AtomicReference<>();
    private final AtomicReference<String> lastAuth = new AtomicReference<>();
    private final AtomicReference<String> lastBody = new AtomicReference<>();
    private volatile long delayMillis = 0;

    private final Cv cv = TestData.cv(1, "CV Backend", TestData.T0, "Java", "Git");
    private final JobPosting job = TestData.job("Backend Intern", "PT A", JobLevel.MAGANG, TestData.T0,
            "Membangun API", "Java", "Docker");

    @AfterEach
    void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    private String start(int status, String responseBody) throws Exception {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/", exchange -> {
            lastPath.set(exchange.getRequestURI().getPath());
            lastAuth.set(exchange.getRequestHeaders().getFirst("Authorization"));
            lastBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            if (delayMillis > 0) {
                try {
                    Thread.sleep(delayMillis);
                } catch (InterruptedException ignored) {
                    // abaikan
                }
            }
            byte[] bytes = responseBody.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        server.start();
        return "http://localhost:" + server.getAddress().getPort() + "/v1";
    }

    private static String completion(String content) {
        return "{\"choices\":[{\"message\":{\"role\":\"assistant\",\"content\":" + MiniJson.quote(content) + "}}]}";
    }

    private static SkillGap gap() {
        return new SkillGap(List.of("Java"), List.of("Docker"));
    }

    @Test
    void reviewCvParsesFencedJsonAndSkipsNoise() throws Exception {
        String content = "Berikut hasilnya:\n```json\n{\"summary\":\"  Bagus  \","
                + "\"strengths\":[\"Skill jelas\", 42, \"\", \"  Rapi \"],"
                + "\"weaknesses\":\"bukan daftar\","
                + "\"suggestions\":[\"Tambah GitHub\"]}\n```";
        String endpoint = start(200, completion(content)) + "/"; // slash di akhir ikut dibuang

        AiCvReview review = new OpenAiCvLensService(endpoint, "kunci-rahasia", "model-x").reviewCv(cv);

        assertThat(review.summary()).isEqualTo("Bagus");
        assertThat(review.strengths()).containsExactly("Skill jelas", "Rapi");
        assertThat(review.weaknesses()).isEmpty();
        assertThat(review.suggestions()).containsExactly("Tambah GitHub");
        assertThat(lastPath.get()).isEqualTo("/v1/chat/completions");
        assertThat(lastAuth.get()).isEqualTo("Bearer kunci-rahasia");
        assertThat(lastBody.get()).contains("\"model\":\"model-x\"").contains("<cv>").contains("CV Backend")
                .contains("Git, Java");
    }

    @Test
    void evaluateMatchParsesScoreAndSuggestions() throws Exception {
        String endpoint = start(200, completion(
                "{\"score\":74.5,\"advice\":\"Cukup relevan\",\"learningSuggestions\":[\"Belajar Docker\"]}"));

        AiMatchEvaluation evaluation = new OpenAiCvLensService(endpoint, "k", "m").evaluateMatch(cv, job, gap());

        assertThat(evaluation.score()).isEqualTo(75);
        assertThat(evaluation.advice()).isEqualTo("Cukup relevan");
        assertThat(evaluation.learningSuggestions()).containsExactly("Belajar Docker");
        assertThat(lastBody.get()).contains("<lowongan>").contains("Backend Intern (Magang) di PT A")
                .contains("Skill yang masih kurang: Docker");
    }

    @Test
    void failsWhenConfigurationIncomplete() {
        for (String[] cfg : new String[][]{{null, "m"}, {" ", "m"}, {"k", null}, {"k", " "}}) {
            OpenAiCvLensService s = new OpenAiCvLensService("http://localhost:1", cfg[0], cfg[1]);
            assertThatThrownBy(() -> s.reviewCv(cv))
                    .isInstanceOf(DomainException.class).hasMessageContaining("OPENAI_KEY");
        }
    }

    @Test
    void failsOnHttpError() throws Exception {
        String endpoint = start(500, "{}");
        assertThatThrownBy(() -> new OpenAiCvLensService(endpoint, "k", "m").reviewCv(cv))
                .isInstanceOf(DomainException.class).hasMessageContaining("HTTP 500");
    }

    @Test
    void failsWhenServerUnreachable() throws Exception {
        String endpoint = start(200, "{}");
        server.stop(0);
        assertThatThrownBy(() -> new OpenAiCvLensService(endpoint, "k", "m").reviewCv(cv))
                .isInstanceOf(DomainException.class).hasMessageContaining("menghubungi");
    }

    @Test
    void failsOnInvalidEndpoint() {
        assertThatThrownBy(() -> new OpenAiCvLensService("bukan url", "k", "m").reviewCv(cv))
                .isInstanceOf(DomainException.class).hasMessageContaining("menghubungi");
    }

    @Test
    void failsWhenThreadInterrupted() throws Exception {
        delayMillis = 500; // pastikan respons belum selesai saat thread di-interrupt
        String endpoint = start(200, completion("{}"));
        OpenAiCvLensService service = new OpenAiCvLensService(endpoint, "k", "m");
        Thread.currentThread().interrupt();
        try {
            assertThatThrownBy(() -> service.reviewCv(cv))
                    .isInstanceOf(DomainException.class).hasMessageContaining("dibatalkan");
            assertThat(Thread.currentThread().isInterrupted()).isTrue();
        } finally {
            Thread.interrupted(); // bersihkan flag agar test lain tidak terpengaruh
        }
    }

    @Test
    void rejectsUnexpectedResponseShapes() {
        OpenAiCvLensService s = new OpenAiCvLensService("http://localhost:1", "k", "m");
        String[] bodies = {
            "bukan json", "[]", "{}", "{\"choices\":[]}", "{\"choices\":[5]}", "{\"choices\":[{}]}",
                "{\"choices\":[{\"message\":{\"content\":5}}]}"
        };
        for (String body : bodies) {
            assertThatThrownBy(() -> s.extractContent(body))
                    .as(body).isInstanceOf(DomainException.class).hasMessageContaining("tidak dikenali");
        }   
    }

    @Test
    void missingContentBecomesNullAndIsRejectedByParsers() throws Exception {
        OpenAiCvLensService s = new OpenAiCvLensService("http://localhost:1", "k", "m");
        assertThat(s.extractContent("{\"choices\":[{\"message\":{}}]}")).isNull();
        assertThatThrownBy(() -> s.parseReview(null)).hasMessageContaining("data JSON");
        assertThatThrownBy(() -> s.parseMatch(null)).hasMessageContaining("data JSON");
    }

    @Test
    void rejectsBadReviewContent() {
        OpenAiCvLensService s = new OpenAiCvLensService("http://localhost:1", "k", "m");
        assertThatThrownBy(() -> s.parseReview("tidak ada objek")).hasMessageContaining("data JSON");
        assertThatThrownBy(() -> s.parseReview("} terbalik {")).hasMessageContaining("data JSON");
        assertThatThrownBy(() -> s.parseReview("{a:1}")).hasMessageContaining("tidak valid");
        assertThatThrownBy(() -> s.parseReview("{\"summary\":\" \",\"strengths\":[\"x\"]}"))
                .hasMessageContaining("review yang valid");
        assertThatThrownBy(() -> s.parseReview("{\"summary\":\"ok\"}")).hasMessageContaining("review yang valid");
    }

    @Test
    void rejectsBadMatchContent() throws Exception {
        OpenAiCvLensService s = new OpenAiCvLensService("http://localhost:1", "k", "m");
        assertThatThrownBy(() -> s.parseMatch("{\"advice\":\"x\"}")).hasMessageContaining("skor");
        assertThatThrownBy(() -> s.parseMatch("{\"score\":\"75\",\"advice\":\"x\"}")).hasMessageContaining("skor");
        assertThatThrownBy(() -> s.parseMatch("{\"score\":75}")).hasMessageContaining("penjelasan");
        assertThat(s.parseMatch("{\"score\":75,\"advice\":\"x\"}").learningSuggestions()).isEmpty();
    }

    @Test
    void stubServiceReturnsFixedData() throws Exception {
        InMemoryCvLensAiService defaults = new InMemoryCvLensAiService();
        assertThat(defaults.reviewCv(cv).summary()).isNotBlank();
        assertThat(defaults.evaluateMatch(cv, job, gap()).score()).isEqualTo(70);

        AiCvReview review = new AiCvReview("s", List.of(), List.of(), List.of());
        AiMatchEvaluation evaluation = new AiMatchEvaluation(1, "a", List.of());
        InMemoryCvLensAiService custom = new InMemoryCvLensAiService(review, evaluation);
        assertThat(custom.reviewCv(cv)).isSameAs(review);
        assertThat(custom.evaluateMatch(cv, job, gap())).isSameAs(evaluation);
    }
}
