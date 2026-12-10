package org.delcom.ifs25044springbootcvlens.adapter.repository;

import java.util.List;

/** Menyimpan daftar teks pendek dalam satu kolom TEXT (satu butir per baris). */
final class TextLines {

    private TextLines() {
    }

    static String join(List<String> lines) {
        return String.join("\n", lines);
    }

    static List<String> split(String text) {
        return text.isEmpty() ? List.of() : List.of(text.split("\n"));
    }
}
