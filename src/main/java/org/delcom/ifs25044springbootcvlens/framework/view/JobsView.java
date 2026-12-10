package org.delcom.ifs25044springbootcvlens.framework.view;

import org.delcom.ifs25044springbootcvlens.adapter.presenter.CvLensPresenter;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobLevelFilter;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobPosting;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobSortOption;
import org.delcom.ifs25044springbootcvlens.domain.entity.User;
import org.delcom.ifs25044springbootcvlens.domain.exception.DomainException;
import org.delcom.ifs25044springbootcvlens.domain.repository.IUserRepository;
import org.delcom.ifs25044springbootcvlens.framework.auth.AuthSession;
import org.delcom.ifs25044springbootcvlens.usecase.JobUseCase;
import org.delcom.ifs25044springbootcvlens.usecase.SkillUseCase;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.Comparator;

/** Daftar lowongan: semua pengguna dapat melihat; hanya ADMIN yang dapat menambah/mengubah/menghapus. */
@Route(value = "jobs", layout = MainLayout.class)
@PageTitle("Lowongan | CVLens")
public class JobsView extends VerticalLayout implements BeforeEnterObserver {

    private final IUserRepository users;
    private final JobUseCase jobUseCase;
    private final SkillUseCase skillUseCase;
    private final CvLensPresenter presenter;

    private User me;
    private final TextField search = new TextField();
    private final Select<JobLevelFilter> levelFilter = new Select<>();
    private final Select<JobSortOption> sort = new Select<>();
    private final Grid<JobPosting> grid = new Grid<>(JobPosting.class, false);

    public JobsView(IUserRepository users, JobUseCase jobUseCase, SkillUseCase skillUseCase,
                    CvLensPresenter presenter) {
        this.users = users;
        this.jobUseCase = jobUseCase;
        this.skillUseCase = skillUseCase;
        this.presenter = presenter;
        setSizeFull();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        me = AuthSession.currentUser(users);
        if (me == null) {
            return; // MainLayout mengalihkan ke /login
        }
        removeAll();
        build();
        refresh();
    }

    private void build() {
        search.setPlaceholder("Cari posisi, perusahaan, atau skill...");
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setClearButtonVisible(true);
        search.setWidth("300px");
        search.setValueChangeMode(ValueChangeMode.LAZY);
        levelFilter.setLabel("Tingkat");
        levelFilter.setItems(JobLevelFilter.values());
        levelFilter.setItemLabelGenerator(JobLevelFilter::label);
        levelFilter.setEmptySelectionAllowed(false);
        levelFilter.setValue(JobLevelFilter.ALL);
        sort.setLabel("Urutkan");
        sort.setItems(JobSortOption.values());
        sort.setItemLabelGenerator(JobSortOption::label);
        sort.setEmptySelectionAllowed(false);
        sort.setValue(JobSortOption.NEWEST_FIRST);
        search.addValueChangeListener(e -> refresh());
        levelFilter.addValueChangeListener(e -> refresh());
        sort.addValueChangeListener(e -> refresh());

        HorizontalLayout filters = new HorizontalLayout(search, levelFilter, sort);
        filters.setAlignItems(FlexComponent.Alignment.END);
        filters.getStyle().set("flex-wrap", "wrap");
        HorizontalLayout toolbar = new HorizontalLayout(filters);
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.setAlignItems(FlexComponent.Alignment.END);
        if (me.isAdmin()) {
            Button add = new Button("Tambah Lowongan", VaadinIcon.PLUS.create(), e -> openForm(null));
            add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            toolbar.add(add);
        }

        grid.removeAllColumns();
        grid.addColumn(JobPosting::getId).setHeader("ID").setSortable(true).setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(JobPosting::getTitle).setHeader("Posisi").setSortable(true).setFlexGrow(1);
        grid.addColumn(JobPosting::getCompany).setHeader("Perusahaan").setSortable(true).setAutoWidth(true);
        grid.addColumn(new ComponentRenderer<>(j -> {
            Span badge = new Span(j.getLevel().label());
            badge.getElement().getThemeList().add("badge");
            return badge;
        })).setHeader("Tingkat").setComparator(Comparator.comparing(JobPosting::getLevel)).setAutoWidth(true);
        grid.addColumn(JobPosting::getLocation).setHeader("Lokasi").setAutoWidth(true);
        grid.addColumn(new ComponentRenderer<>(JobsView::skillCell)).setHeader("Skill").setFlexGrow(1);
        grid.addColumn(new ComponentRenderer<>(this::actionCell)).setHeader("Aksi").setAutoWidth(true).setFlexGrow(0);
        GridStyles.apply(grid);

        H1 title = new H1("Lowongan");
        title.addClassName("page-title");
        add(title, toolbar, grid);
        expand(grid);
    }

    private void refresh() {
        grid.setItems(jobUseCase.listJobs(search.getValue(), levelFilter.getValue(), sort.getValue()));
    }

    private static Component skillCell(JobPosting job) {
        Div box = new Div();
        box.addClassName("skill-chips");
        job.skillNames().forEach(name -> {
            Span chip = new Span(name);
            chip.addClassName("skill-chip");
            box.add(chip);
        });
        return box;
    }

    private Component actionCell(JobPosting job) {
        Button detail = new Button("Detail", VaadinIcon.EYE.create(), e -> openDetail(job));
        detail.addThemeVariants(ButtonVariant.LUMO_SMALL);
        HorizontalLayout row = new HorizontalLayout(detail);
        if (me.isAdmin()) {
            Button edit = new Button(VaadinIcon.EDIT.create(), e -> openForm(job));
            edit.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            edit.setAriaLabel("Ubah lowongan " + job.getId());
            Button delete = new Button(VaadinIcon.TRASH.create(), e -> confirmDelete(job));
            delete.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
            delete.setAriaLabel("Hapus lowongan " + job.getId());
            row.add(edit, delete);
        }
        return row;
    }

    private void openDetail(JobPosting job) {
        AppDialog dialog = new AppDialog(job.getTitle(), job.getLevel().label());
        dialog.setWidth("min(640px, 95vw)");
        Paragraph description = new Paragraph(job.getDescription());
        description.getStyle().set("white-space", "pre-line");
        dialog.add(new Paragraph(job.getCompany() + " | " + job.getField() + " | " + job.getLocation()),
                description, skillCell(job));
        dialog.addFooterButtons(new Button("Tutup", e -> dialog.close()));
        dialog.open();
    }

    private void openForm(JobPosting existing) {
        new JobFormDialog(existing, jobUseCase, skillUseCase, presenter, this::refresh).open();
    }

    private void confirmDelete(JobPosting job) {
        AppDialog dialog = new AppDialog("Hapus Lowongan", "Konfirmasi");
        dialog.add(new Paragraph("Yakin ingin menghapus lowongan ini beserta hasil pencocokannya?"),
                new Div(job.getTitle() + " - " + job.getCompany()));
        Button cancel = new Button("Batal", e -> dialog.close());
        Button delete = new Button("Hapus", e -> {
            try {
                jobUseCase.deleteJob(job.getId());
                Notify.success(presenter.jobDeletedMessage(job.getId()));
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
