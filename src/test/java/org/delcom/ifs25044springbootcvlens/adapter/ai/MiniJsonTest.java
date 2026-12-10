package org.delcom.ifs25044springbootcvlens.adapter.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MiniJsonTest {

    @Test
    @SuppressWarnings("unchecked")
    void parsesAllValueTypes() {
        String json = """
                { "s": "a\\"b\\\\c\\/d\\b\\f\\n\\r\\t\\u0041",
                  "n": -12.50, "e": 1e3, "t": true, "f": false, "z": null,
                  "arr": [1, "x", [], {}], "obj": {"k": "v"}, "empty": [] }
                """;
        Map<String, Object> m = (Map<String, Object>) MiniJson.parse(json);
        assertThat(m.get("s")).isEqualTo("a\"b\\c/d\b\f\n\r\tA");
        assertThat(m.get("n")).isEqualTo(new BigDecimal("-12.50"));
        assertThat(((BigDecimal) m.get("e")).longValue()).isEqualTo(1000);
        assertThat(m.get("t")).isEqualTo(Boolean.TRUE);
        assertThat(m.get("f")).isEqualTo(Boolean.FALSE);
        assertThat(m).containsKey("z");
        assertThat(m.get("z")).isNull();
        assertThat((List<Object>) m.get("arr")).hasSize(4);
        assertThat(((Map<String, Object>) m.get("obj")).get("k")).isEqualTo("v");
        assertThat((List<Object>) m.get("empty")).isEmpty();
    }

    @Test
    void parsesTopLevelNumberAtEndOfInput() {
        assertThat(MiniJson.parse("12")).isEqualTo(new BigDecimal("12"));
    }

    @Test
    void rejectsMalformedJson() {
        String[] bad = {
                "", "   ", "{", "[", "[1", "[1,", "[1 2]", "{\"a\"", "{\"a\":1", "{\"a\" 1}", "{\"a\":1 \"b\":2}", "{a:1}",
                "\"abc", "\"a\\", "\"a\\q\"", "\"a\\u12", "tru", "nul", "-", "1.2.3", "[] x"
        };
        for (String s : bad) {
            assertThatThrownBy(() -> MiniJson.parse(s))
                    .as("input: [%s]", s)
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Test
    void quoteEscapesSpecialCharacters() {
        assertThat(MiniJson.quote("a\"b\\c\n\r\t\u0001z")).isEqualTo("\"a\\\"b\\\\c\\n\\r\\t\\u0001z\"");
        assertThat(MiniJson.quote("biasa")).isEqualTo("\"biasa\"");
    }

    @Test
    void quoteThenParseRoundTrip() {
        String original = "Baris 1\nBaris \"2\" \\ tab\t";
        assertThat(MiniJson.parse(MiniJson.quote(original))).isEqualTo(original);
    }
}
