package org.delcom.ifs25044springbootcvlens.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;

/** Kartu konten halaman (latar putih, sudut membulat, bayangan halus). */
public class PageCard extends Div {

    public PageCard(Component... children) {
        addClassName("page-card");
        add(children);
    }
}
