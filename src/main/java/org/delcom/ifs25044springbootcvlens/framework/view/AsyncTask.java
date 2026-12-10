package org.delcom.ifs25044springbootcvlens.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.UIDetachedException;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Menjalankan pekerjaan lambat (mis. panggilan AI) di thread lain lalu memperbarui UI lewat
 * ui.access(...). Pemanggil memakai ui.setPollInterval(...) agar hasil tampil tanpa interaksi pengguna.
 */
public final class AsyncTask {

    @FunctionalInterface
    public interface Work<T> {
        T run() throws Exception;
    }

    private AsyncTask() {
    }

    public static <T> void run(UI ui, Work<T> work, Consumer<T> onSuccess, Consumer<Exception> onError) {
        CompletableFuture.runAsync(() -> {
            try {
                T result = work.run();
                ui.access(() -> onSuccess.accept(result));
            } catch (UIDetachedException ignored) {
                // pengguna sudah menutup halaman
            } catch (Exception e) {
                try {
                    ui.access(() -> onError.accept(e));
                } catch (UIDetachedException ignored) {
                    // abaikan
                }
            }
        });
    }
}
