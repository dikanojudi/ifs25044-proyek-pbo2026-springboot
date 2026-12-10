package org.delcom.ifs25044springbootcvlens;

import org.delcom.ifs25044springbootcvlens.domain.CoverageGenerated;
import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Meta;
import com.vaadin.flow.server.PWA;
import com.vaadin.flow.theme.lumo.Lumo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point. Kelas bootstrap murni (hanya main) sehingga ditandai @CoverageGenerated
 * agar tidak dihitung JaCoCo. Pembaruan UI dari thread AI memakai polling (ui.setPollInterval),
 * bukan @Push, supaya halaman awal tidak memuat library push yang tidak diperlukan.
 */
@CoverageGenerated
@SpringBootApplication
@StyleSheet(Lumo.STYLESHEET)
@StyleSheet("styles.css")
@PWA(name = "CVLens", shortName = "CVLens", iconPath = "icons/icon.png")
@Meta(name = "description",
        content = "CVLens: analisis CV, skill gap, dan skor kecocokan lowongan magang berbasis AI.")
@Meta(name = "theme-color", content = "#1D4ED8")
public class App implements AppShellConfigurator {
    public static void main(String[] args) throws Exception {
        DotEnv.load();
        SpringApplication.run(App.class, args);
    }
}
