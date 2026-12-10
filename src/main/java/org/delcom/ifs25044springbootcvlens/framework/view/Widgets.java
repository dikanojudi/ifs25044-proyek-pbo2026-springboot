package org.delcom.ifs25044springbootcvlens.framework.view;

import com.vaadin.flow.component.HasSize;
import com.vaadin.flow.component.progressbar.ProgressBar;

/** Pembuat komponen kecil yang dipakai berulang di banyak view. */
public final class Widgets {

    private Widgets() {
    }

    /** ProgressBar indeterminat, tersembunyi sampai ada proses yang berjalan. */
    public static ProgressBar progressBar() {
        ProgressBar bar = new ProgressBar();
        bar.setIndeterminate(true);
        bar.setVisible(false);
        return bar;
    }

    public static void fullWidth(HasSize... components) {
        for (HasSize component : components) {
            component.setWidthFull();
        }
    }
}
