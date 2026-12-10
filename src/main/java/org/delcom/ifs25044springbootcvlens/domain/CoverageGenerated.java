package org.delcom.ifs25044springbootcvlens.domain;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Penanda untuk kode yang secara teknis tidak mungkin dijalankan di test (mis. kelas bootstrap).
 * JaCoCo mengabaikan method/class dengan anotasi yang namanya mengandung "Generated"
 * dan retention CLASS/RUNTIME.
 */
@Documented
@Retention(RetentionPolicy.CLASS)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface CoverageGenerated {
}
