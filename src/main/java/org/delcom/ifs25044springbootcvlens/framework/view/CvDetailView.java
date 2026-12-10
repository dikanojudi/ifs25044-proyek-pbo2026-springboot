package org.delcom.ifs25044springbootcvlens.framework.view;

import org.delcom.ifs25044springbootcvlens.adapter.presenter.CvLensPresenter;
import org.delcom.ifs25044springbootcvlens.adapter.storage.FileStorage;
import org.delcom.ifs25044springbootcvlens.domain.entity.Cv;
import org.delcom.ifs25044springbootcvlens.domain.entity.CvAnalysis;
import org.delcom.ifs25044springbootcvlens.domain.entity.MatchResult;
import org.delcom.ifs25044springbootcvlens.domain.entity.User;
import org.delcom.ifs25044springbootcvlens.domain.exception.DomainException;
import org.delcom.ifs25044springbootcvlens.domain.repository.IUserRepository;
import org.delcom.ifs25044springbootcvlens.framework.auth.AuthSession;
import org.delcom.ifs25044springbootcvlens.usecase.CvLensAiUseCase;
import org.delcom.ifs25044springbootcvlens.usecase.CvUseCase;
import org.delcom.ifs25044springbootcvlens.usecase.HistoryUseCase;
import org.delcom.ifs25044springbootcvlens.usecase.JobUseCase;
import org.delcom.ifs25044springbootcvlens.usecase.SkillUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.OptionalParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.Comparator;

/** Detail satu CV milik pengguna: isi CV, review AI, pencocokan lowongan, dan riwayatnya. URL: /cv/{id}. */
@Route(value = "cv", layout = MainLayout.class)
@PageTitle("Detail CV | CVLens")
public class CvDetailView extends VerticalLayout implements HasUrlParameter<Integer> {

    private final IUserRepository users;
    private final CvUseCase cvUseCase;
    private final SkillUseCase skillUseCase;
    private final JobUseCase jobUseCase;
    private final CvLensAiUseCase aiUseCase;
    private final HistoryUseCase history;
    private final CvLensPresenter presenter;
    private final FileStorage storage;

    private User me;
    private Integer cvId;

    public CvDetailView(IUserRepository users, CvUseCase cvUseCase, SkillUseCase skillUseCase,
                        JobUseCase jobUseCase, CvLensAiUseCase aiUseCase, HistoryUseCase history,
                        CvLensPresenter presenter, FileStorage storage) {
        this.users = users;
        this.cvUseCase = cvUseCase;
        this.skillUseCase = skillUseCase;
        this.jobUseCase = jobUseCase;
        this.aiUseCase = aiUseCase;
        this.history = history;
        this.presenter = presenter;
        this.storage = storage;
    }

    @Override
    public void setParameter(BeforeEvent event, @OptionalParameter Integer id) {
        me = AuthSession.currentUser(users);
        if (me == null) {
            return; // MainLayout mengalihkan ke /login
        }
        if (id == null) {
            event.forwardTo(CvView.class);
            return;
        }
        cvId = id;
        try {
            build(cvUseCase.getOwnedCv(me.getId(), id));
        } catch (DomainException ex) {
            Notify.error(ex.getMessage());
            event.forwardTo(CvView.class);
        }
    }

    private void reload() {
        try {
            build(cvUseCase.getOwnedCv(me.getId(), cvId));
        } catch (DomainException ex) {
            Notify.error(ex.getMessage());
            UI.getCurrent().navigate(CvView.class);
        }
    }

    private void build(Cv cv) throws DomainException {
        removeAll();
        Button back = new Button("Kembali", VaadinIcon.ARROW_LEFT.create(), e -> UI.getCurrent().navigate(CvView.class));
        H1 title = new H1(cv.getTitle());
        title.addClassName("page-title");
        HorizontalLayout header = new HorizontalLayout(back, title);
        header.setAlignItems(FlexComponent.Alignment.CENTER);

        Button edit = new Button("Ubah", VaadinIcon.EDIT.create(), e ->
                new CvFormDialog(me, cv, cvUseCase, skillUseCase, storage, presenter, this::reload).open());
        Button review = new Button("Review AI", VaadinIcon.MAGIC.create(), e ->
                new ReviewDialog(me, cv, aiUseCase, presenter, this::reload).open());
        review.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
        Button match = new Button("Cocokkan Lowongan", VaadinIcon.BRIEFCASE.create(), e ->
                new MatchDialog(me, cv, jobUseCase, aiUseCase, presenter, this::reload).open());
        match.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        HorizontalLayout actions = new HorizontalLayout(edit, review, match);
        actions.getStyle().set("flex-wrap", "wrap");

        add(header, actions, new PageCard(content(cv)), historySection(cv));
    }

    private VerticalLayout content(Cv cv) {
        VerticalLayout box = new VerticalLayout();
        box.setPadding(false);
        if (cv.getPhotoPath() != null) {
            String src = "/uploads/" + cv.getPhotoPath();
            Image photo = new Image(src, "Foto CV");
            photo.setHeight("96px");
            photo.getStyle().set("cursor", "zoom-in").set("border-radius", "8px");
            photo.addClickListener(e -> new ImagePreviewDialog(src, "Foto CV [" + cv.getId() + "]").open());
            box.add(photo);
        }
        box.add(block("Ringkasan", cv.getSummary()), block("Pendidikan", cv.getEducation()),
                block("Pengalaman dan proyek", cv.getExperience()));
        Div chips = new Div();
        chips.addClassName("skill-chips");
        cv.skillNames().forEach(name -> {
            Span chip = new Span(name);
            chip.addClassName("skill-chip");
            chips.add(chip);
        });
        box.add(new H2("Skill"), chips);
        return box;
    }

    private static Div block(String heading, String text) {
        Paragraph body = new Paragraph(text.isEmpty() ? "-" : text);
        body.getStyle().set("white-space", "pre-line");
        return new Div(new H2(heading), body);
    }

    private VerticalLayout historySection(Cv cv) throws DomainException {
        Grid<MatchResult> matches = new Grid<>(MatchResult.class, false);
        matches.addColumn(m -> presenter.formatDateTime(m.getCreatedAt())).setHeader("Waktu")
                .setComparator(Comparator.comparing(MatchResult::getCreatedAt)).setAutoWidth(true);
        matches.addColumn(MatchResult::getJobTitle).setHeader("Lowongan").setFlexGrow(1);
        matches.addColumn(new ComponentRenderer<>(m -> new ScoreBadge(m.getFinalScore(), presenter)))
                .setHeader("Skor").setComparator(Comparator.comparingInt(MatchResult::getFinalScore))
                .setAutoWidth(true);
        matches.addColumn(new ComponentRenderer<>(m -> {
            Button detail = new Button("Detail", VaadinIcon.EYE.create(), e -> {
                AppDialog dialog = new AppDialog("Hasil Pencocokan", m.getJobTitle());
                dialog.setWidth("min(760px, 95vw)");
                dialog.add(ResultPanels.match(m, presenter));
                dialog.addFooterButtons(new Button("Tutup", ev -> dialog.close()));
                dialog.open();
            });
            detail.addThemeVariants(ButtonVariant.LUMO_SMALL);
            return detail;
        })).setHeader("Aksi").setAutoWidth(true).setFlexGrow(0);
        matches.setItems(history.matchesOf(me.getId(), cv.getId()));
        GridStyles.apply(matches);
        matches.setHeight("280px");

        Grid<CvAnalysis> reviews = new Grid<>(CvAnalysis.class, false);
        reviews.addColumn(a -> presenter.formatDateTime(a.getCreatedAt())).setHeader("Waktu")
                .setComparator(Comparator.comparing(CvAnalysis::getCreatedAt)).setAutoWidth(true);
        reviews.addColumn(CvAnalysis::getSummary).setHeader("Ringkasan").setFlexGrow(1);
        reviews.addColumn(new ComponentRenderer<>(a -> {
            Button detail = new Button("Detail", VaadinIcon.EYE.create(), e -> {
                AppDialog dialog = new AppDialog("Hasil Review CV", "AI");
                dialog.setWidth("min(760px, 95vw)");
                dialog.add(ResultPanels.review(a.getSummary(), a.getStrengths(), a.getWeaknesses(),
                        a.getSuggestions()));
                dialog.addFooterButtons(new Button("Tutup", ev -> dialog.close()));
                dialog.open();
            });
            detail.addThemeVariants(ButtonVariant.LUMO_SMALL);
            return detail;
        })).setHeader("Aksi").setAutoWidth(true).setFlexGrow(0);
        reviews.setItems(history.analysesOf(me.getId(), cv.getId()));
        GridStyles.apply(reviews);
        reviews.setHeight("280px");

        H2 matchTitle = new H2("Riwayat Pencocokan Lowongan");
        H2 reviewTitle = new H2("Riwayat Review CV");
        VerticalLayout section = new VerticalLayout(matchTitle, matches, reviewTitle, reviews);
        section.setPadding(false);
        return section;
    }
}
