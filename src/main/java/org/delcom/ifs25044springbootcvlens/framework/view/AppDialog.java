package org.delcom.ifs25044springbootcvlens.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Span;

/**
 * Dialog standar: header biru primer (#2563EB) + badge, footer abu-abu (#F3F4F6) dengan
 * tombol di kanan. Warna diatur di styles.css (selector vaadin-dialog-overlay).
 */
public class AppDialog extends Dialog {

    public AppDialog(String title, String badge) {
        setHeaderTitle(title);
        setModal(true);
        setCloseOnOutsideClick(false);
        setCloseOnEsc(true);
        addClassName("app-dialog");
        if (badge != null) {
            Span span = new Span(badge);
            span.addClassName("dialog-badge");
            getHeader().add(span);
        }
    }

    public AppDialog(String title) {
        this(title, null);
    }

    public void addFooterButtons(Button... buttons) {
        getFooter().add(buttons);
    }
}
