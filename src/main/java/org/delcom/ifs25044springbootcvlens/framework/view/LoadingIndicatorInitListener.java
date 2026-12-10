package org.delcom.ifs25044springbootcvlens.framework.view;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

/** Konfigurasi global loading indicator Vaadin (bar glowing di atas layar). */
@Component
public class LoadingIndicatorInitListener implements VaadinServiceInitListener {

    /**
     * Elemen indikator koneksi bawaan Vaadin berada di luar landmark sehingga melanggar aturan
     * aksesibilitas "region". Karena hanya dekoratif, disembunyikan dari teknologi bantu.
     */
    private static final String HIDE_FROM_ASSISTIVE_TECH = """
            let tries = 0;
            const timer = setInterval(() => {
                const el = document.querySelector('vaadin-connection-indicator');
                if (el) { el.setAttribute('aria-hidden', 'true'); clearInterval(timer); }
                else if (++tries > 50) { clearInterval(timer); }
            }, 100);
            """;

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addUIInitListener(uiEvent -> {
            var ui = uiEvent.getUI();
            var config = ui.getLoadingIndicatorConfiguration();
            config.setFirstDelay(150);
            config.setSecondDelay(600);
            config.setThirdDelay(1500);
            ui.getPage().executeJs(HIDE_FROM_ASSISTIVE_TECH);
        });
    }
}
