package org.delcom.ifs25044springbootcvlens.framework.view;

import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;

/** Notifikasi seragam di seluruh aplikasi. */
public final class Notify {

    private Notify() {
    }

    public static void success(String message) {
        Notification n = Notification.show(message, 3000, Notification.Position.TOP_END);
        n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    public static void error(String message) {
        String text = message == null || message.isBlank() ? "Terjadi kesalahan" : message;
        Notification n = Notification.show(text, 5000, Notification.Position.TOP_END);
        n.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}
