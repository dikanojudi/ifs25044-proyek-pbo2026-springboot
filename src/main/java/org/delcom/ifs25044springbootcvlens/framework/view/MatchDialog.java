package org.delcom.ifs25044springbootcvlens.framework.view;

import org.delcom.ifs25044springbootcvlens.adapter.presenter.CvLensPresenter;
import org.delcom.ifs25044springbootcvlens.domain.entity.Cv;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobPosting;
import org.delcom.ifs25044springbootcvlens.domain.entity.MatchResult;
import org.delcom.ifs25044springbootcvlens.domain.entity.User;
import org.delcom.ifs25044springbootcvlens.domain.exception.DomainException;
import org.delcom.ifs25044springbootcvlens.usecase.CvLensAiUseCase;
import org.delcom.ifs25044springbootcvlens.usecase.JobUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.select.Select;
import java.util.concurrent.atomic.AtomicReference;

/** Pencocokan CV dengan lowongan: pilih lowongan, Proses (preview skor dan skill gap), lalu Simpan. */
public class MatchDialog extends AppDialog {

    public MatchDialog(User me, Cv cv, JobUseCase jobUseCase, CvLensAiUseCase aiUseCase,
                       CvLensPresenter presenter, Runnable onSaved) {
        super("Cocokkan dengan Lowongan", "AI");
        setWidth("min(760px, 95vw)");

        Select<JobPosting> job = new Select<>();
        job.setLabel("Lowongan");
        job.setItems(jobUseCase.listJobs());
        job.setItemLabelGenerator(j -> j.getTitle() + " - " + j.getCompany());
        job.setWidthFull();
        Button process = new Button("Hitung Kecocokan", VaadinIcon.MAGIC.create());
        process.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        ProgressBar bar = Widgets.progressBar();
        Div result = new Div();
        VerticalLayout body = new VerticalLayout(job, process, bar, result);
        body.setPadding(false);
        add(body);

        AtomicReference<MatchResult> preview = new AtomicReference<>();
        Button cancel = new Button("Batal", e -> close());
        Button save = new Button("Simpan Hasil");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.setEnabled(false);

        UI ui = UI.getCurrent();
        Runnable finished = () -> {
            ui.setPollInterval(-1);
            bar.setVisible(false);
            process.setEnabled(true);
            save.setEnabled(preview.get() != null);
        };
        process.addClickListener(e -> {
            JobPosting selected = job.getValue();
            if (selected == null) {
                Notify.error("Pilih lowongan terlebih dahulu");
                return;
            }
            process.setEnabled(false);
            save.setEnabled(false);
            bar.setVisible(true);
            preview.set(null);
            result.removeAll();
            ui.setPollInterval(400);
            AsyncTask.run(ui, () -> aiUseCase.evaluateMatch(me.getId(), cv.getId(), selected.getId()),
                    r -> {
                        preview.set(r);
                        result.add(ResultPanels.match(r, presenter));
                        finished.run();
                    },
                    ex -> {
                        Notify.error(ex.getMessage());
                        finished.run();
                    });
        });
        save.addClickListener(e -> {
            try {
                MatchResult saved = aiUseCase.saveMatch(me.getId(), preview.get());
                Notify.success(presenter.matchSavedMessage(saved));
                close();
                onSaved.run();
            } catch (DomainException ex) {
                Notify.error(ex.getMessage());
            }
        });
        addFooterButtons(cancel, save);
    }
}
