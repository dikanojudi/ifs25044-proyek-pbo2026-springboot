package org.delcom.ifs25044springbootcvlens.framework.view;

import org.delcom.ifs25044springbootcvlens.adapter.presenter.CvLensPresenter;
import org.delcom.ifs25044springbootcvlens.domain.entity.AiCvReview;
import org.delcom.ifs25044springbootcvlens.domain.entity.Cv;
import org.delcom.ifs25044springbootcvlens.domain.entity.User;
import org.delcom.ifs25044springbootcvlens.domain.exception.DomainException;
import org.delcom.ifs25044springbootcvlens.usecase.CvLensAiUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import java.util.concurrent.atomic.AtomicReference;

/** Review CV oleh AI: Proses (preview) lalu Simpan. Pemanggilan AI berjalan di thread terpisah. */
public class ReviewDialog extends AppDialog {

    public ReviewDialog(User me, Cv cv, CvLensAiUseCase aiUseCase, CvLensPresenter presenter, Runnable onSaved) {
        super("Review CV dengan AI", "AI");
        setWidth("min(760px, 95vw)");

        Button process = new Button("Proses AI", VaadinIcon.MAGIC.create());
        process.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        ProgressBar bar = Widgets.progressBar();
        Div result = new Div();
        VerticalLayout body = new VerticalLayout(process, bar, result);
        body.setPadding(false);
        add(body);

        AtomicReference<AiCvReview> review = new AtomicReference<>();
        Button cancel = new Button("Batal", e -> close());
        Button save = new Button("Simpan Hasil");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.setEnabled(false);

        UI ui = UI.getCurrent();
        Runnable finished = () -> {
            ui.setPollInterval(-1); // hentikan polling setelah hasil AI diterima
            bar.setVisible(false);
            process.setEnabled(true);
            save.setEnabled(review.get() != null);
        };
        process.addClickListener(e -> {
            process.setEnabled(false);
            save.setEnabled(false);
            bar.setVisible(true);
            review.set(null);
            result.removeAll();
            ui.setPollInterval(400); // polling agar hasil thread AI langsung tampil
            AsyncTask.run(ui, () -> aiUseCase.reviewCv(me.getId(), cv.getId()),
                    r -> {
                        review.set(r);
                        result.add(ResultPanels.review(r.summary(), r.strengths(), r.weaknesses(), r.suggestions()));
                        finished.run();
                    },
                    ex -> {
                        Notify.error(ex.getMessage());
                        finished.run();
                    });
        });
        save.addClickListener(e -> {
            try {
                aiUseCase.saveReview(me.getId(), cv.getId(), review.get());
                Notify.success(presenter.reviewSavedMessage());
                close();
                onSaved.run();
            } catch (DomainException ex) {
                Notify.error(ex.getMessage());
            }
        });
        addFooterButtons(cancel, save);
    }
}
