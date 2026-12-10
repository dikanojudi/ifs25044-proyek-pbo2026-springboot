package org.delcom.ifs25044springbootcvlens.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;

/** Modal preview gambar. Klik gambar = toggle zoom 1.0x <-> 1.8x; ada tombol Perkecil/Perbesar/Tutup. */
public class ImagePreviewDialog extends AppDialog {

    private static final double MIN = 0.4;
    private static final double MAX = 4.0;
    private static final double STEP = 0.2;

    private final Image image;
    private double zoom = 1.0;

    public ImagePreviewDialog(String src, String title) {
        super(title, "Pratinjau");
        setWidth("min(760px, 95vw)");

        image = new Image(src, title);
        image.getStyle().set("cursor", "zoom-in").set("display", "block").set("margin", "0 auto");
        image.addClickListener(e -> applyZoom(zoom > 1.0 ? 1.0 : 1.8));

        Div viewport = new Div(image);
        viewport.getStyle().set("overflow", "auto").set("max-height", "65vh");
        add(viewport);

        Button smaller = new Button("Perkecil", e -> applyZoom(Math.max(MIN, zoom - STEP)));
        Button bigger = new Button("Perbesar", e -> applyZoom(Math.min(MAX, zoom + STEP)));
        Button close = new Button("Tutup", e -> close());
        close.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addFooterButtons(smaller, bigger, close);
        applyZoom(1.0);
    }

    private void applyZoom(double value) {
        zoom = value;
        image.setWidth(Math.round(zoom * 100) + "%");
        image.getStyle().set("cursor", zoom > 1.0 ? "zoom-out" : "zoom-in");
    }
}
