package org.delcom.ifs25044springbootcvlens.usecase;

import org.delcom.ifs25044springbootcvlens.domain.exception.ValidationException;

/** Validasi teks yang dipakai bersama oleh seluruh use case. */
final class Texts {

    private Texts() {
    }

    /** Wajib diisi, dipangkas, dan tidak boleh melebihi max karakter. */
    static String required(String value, String field, int max) throws ValidationException {
        if (value == null || value.isBlank()) {
            throw new ValidationException(field + " wajib diisi");
        }
        return optional(value, field, max);
    }

    /** Boleh kosong (menjadi string kosong), dipangkas, dan tidak boleh melebihi max karakter. */
    static String optional(String value, String field, int max) throws ValidationException {
        String text = value == null ? "" : value.trim();
        if (text.length() > max) {
            throw new ValidationException(field + " maksimal " + max + " karakter");
        }
        return text;
    }
}
