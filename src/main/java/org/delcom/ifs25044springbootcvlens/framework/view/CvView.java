package org.delcom.ifs25044springbootcvlens.framework.view;

import org.delcom.ifs25044springbootcvlens.adapter.presenter.CvLensPresenter;
import org.delcom.ifs25044springbootcvlens.adapter.storage.FileStorage;
import org.delcom.ifs25044springbootcvlens.domain.entity.Cv;
import org.delcom.ifs25044springbootcvlens.domain.entity.User;
import org.delcom.ifs25044springbootcvlens.domain.exception.DomainException;
import org.delcom.ifs25044springbootcvlens.domain.repository.IUserRepository;
import org.delcom.ifs25044springbootcvlens.framework.auth.AuthSession;
import org.delcom.ifs25044springbootcvlens.usecase.CvUseCase;
import org.delcom.ifs25044springbootcvlens.usecase.HistoryUseCase;
import org.delcom.ifs25044springbootcvlens.usecase.SkillUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;

/** Dashboard CV milik pengguna yang sedang login. */
@Route(value = "", layout = MainLayout.class)
@RouteAlias(value = "dashboard", layout = MainLayout.class)
@PageTitle("CV Saya | CVLens")
public class CvView extends VerticalLayout implements BeforeEnterObserver {

    private final IUserRepository users;
    private final CvUseCase cvUseCase;
    private final SkillUseCase skillUseCase;
    private final HistoryUseCase history;
    private final CvLensPresenter presenter;
    private final FileStorage storage;

    private User me;
    private boolean built = false;
    private final SummaryCards summary = new SummaryCards();
    private FilterBar filterBar;
    private CvGrid grid;

    public CvView(IUserRepository users, CvUseCase cvUseCase, SkillUseCase skillUseCase,
                  HistoryUseCase history, CvLensPresenter presenter, FileStorage storage) {
        this.users = users;
        this.cvUseCase = cvUseCase;
        this.skillUseCase = skillUseCase;
        this.history = history;
        this.presenter = presenter;
        this.storage = storage;
        setSizeFull();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        me = AuthSession.currentUser(users);
        if (me == null) {
            return; // MainLayout yang mengalihkan ke /login
        }
        if (!built) {
            build();
            built = true;
        }
        refresh();
    }

    private void build() {
        filterBar = new FilterBar(this::refresh);
        grid = new CvGrid(presenter, new CvGrid.Actions(
                cv -> UI.getCurrent().navigate(CvDetailView.class, cv.getId()),
                this::openForm, this::confirmDelete));

        Button reload = new Button(VaadinIcon.REFRESH.create(), e -> refresh());
        reload.setAriaLabel("Muat ulang");
        reload.setTooltipText("Muat ulang");
        Button add = new Button("Tambah CV", VaadinIcon.PLUS.create(), e -> openForm(null));
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout toolbar = new HorizontalLayout(filterBar, new HorizontalLayout(reload, add));
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.setAlignItems(FlexComponent.Alignment.END);
        toolbar.getStyle().set("flex-wrap", "wrap");

        H1 title = new H1("CV Saya");
        title.addClassName("page-title");
        add(title, summary, toolbar, grid);
        expand(grid);
    }

    private void refresh() {
        grid.setItems(cvUseCase.listCvs(me.getId(), filterBar.getKeyword(), filterBar.getSort()));
        summary.update(history.getSummary(me.getId()));
    }

    private void openForm(Cv existing) {
        new CvFormDialog(me, existing, cvUseCase, skillUseCase, storage, presenter, this::refresh).open();
    }

    private void confirmDelete(Cv cv) {
        AppDialog dialog = new AppDialog("Hapus CV", "Konfirmasi");
        dialog.add(new Paragraph("Yakin ingin menghapus CV berikut beserta seluruh riwayat analisisnya?"),
                new Div(cv.getTitle()));
        Button cancel = new Button("Batal", e -> dialog.close());
        Button delete = new Button("Hapus", e -> {
            try {
                cvUseCase.deleteCv(me.getId(), cv.getId());
                Notify.success(presenter.cvDeletedMessage(cv.getId()));
                dialog.close();
                refresh();
            } catch (DomainException ex) {
                Notify.error(ex.getMessage());
            }
        });
        delete.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        dialog.addFooterButtons(cancel, delete);
        dialog.open();
    }
}
