package org.delcom.ifs25044springbootcvlens;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DotEnvTest {

    private static final List<String> KEYS = List.of("DOTENV_T_PLAIN", "DOTENV_T_DQ", "DOTENV_T_SQ",
            "DOTENV_T_EQ", "DOTENV_T_KEEP", "DOTENV_T_QUOTE_ONLY", "DOTENV_T_HALF_DQ", "DOTENV_T_HALF_SQ");

    @AfterEach
    void cleanup() {
        KEYS.forEach(System::clearProperty);
    }

    @Test
    void loadsKeyValuesAndSkipsNoise(@TempDir Path dir) throws Exception {
        System.setProperty("DOTENV_T_KEEP", "dari-sistem");
        Path file = dir.resolve(".env");
        Files.writeString(file, String.join("\n",
                "# komentar",
                "",
                "garis-tanpa-sama-dengan",
                "DOTENV_T_PLAIN=abc",
                "DOTENV_T_DQ=\"dua kutip\"",
                "DOTENV_T_SQ='satu kutip'",
                "DOTENV_T_EQ=a=b=c",
                "DOTENV_T_KEEP=tidak-boleh-menimpa",
                "DOTENV_T_QUOTE_ONLY=\"",
                "DOTENV_T_HALF_DQ=\"abc",
                "DOTENV_T_HALF_SQ='abc",
                "PATH=tidak-boleh-menimpa-env"));

        DotEnv.load(file);

        assertThat(System.getProperty("DOTENV_T_PLAIN")).isEqualTo("abc");
        assertThat(System.getProperty("DOTENV_T_DQ")).isEqualTo("dua kutip");
        assertThat(System.getProperty("DOTENV_T_SQ")).isEqualTo("satu kutip");
        assertThat(System.getProperty("DOTENV_T_EQ")).isEqualTo("a=b=c");
        assertThat(System.getProperty("DOTENV_T_KEEP")).isEqualTo("dari-sistem");
        assertThat(System.getProperty("DOTENV_T_QUOTE_ONLY")).isEqualTo("\"");
        assertThat(System.getProperty("DOTENV_T_HALF_DQ")).isEqualTo("\"abc");
        assertThat(System.getProperty("DOTENV_T_HALF_SQ")).isEqualTo("'abc");
        assertThat(System.getProperty("PATH")).isNull();
    }

    @Test
    void missingFileIsIgnored(@TempDir Path dir) throws Exception {
        DotEnv.load(dir.resolve("tidak-ada.env"));
    }

    @Test
    void defaultLoadDoesNotFail() throws Exception {
        DotEnv.load();
    }
}
