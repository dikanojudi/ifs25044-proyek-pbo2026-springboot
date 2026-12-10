package org.delcom.ifs25044springbootcvlens.framework.view;

import org.delcom.ifs25044springbootcvlens.domain.entity.Skill;
import org.delcom.ifs25044springbootcvlens.domain.entity.SkillCategory;
import org.delcom.ifs25044springbootcvlens.domain.entity.User;
import org.delcom.ifs25044springbootcvlens.domain.exception.DomainException;
import org.delcom.ifs25044springbootcvlens.domain.repository.IUserRepository;
import org.delcom.ifs25044springbootcvlens.framework.auth.AuthSession;
import org.delcom.ifs25044springbootcvlens.usecase.SkillUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** Khusus ADMIN: kelola katalog skill (tambah dan hapus). */
@Route(value = "skills", layout = MainLayout.class)
@PageTitle("Skill | CVLens")
public class SkillsView extends VerticalLayout implements BeforeEnterObserver {

    private final IUserRepository users;
    private final SkillUseCase skillUseCase;
    private final Grid<Skill> grid = new Grid<>(Skill.class, false);

    public SkillsView(IUserRepository users, SkillUseCase skillUseCase) {
        this.users = users;
        this.skillUseCase = skillUseCase;
        setSizeFull();

        TextField name = new TextField("Nama skill");
        Select<SkillCategory> category = new Select<>();
        category.setLabel("Kategori");
        category.setItems(SkillCategory.values());
        category.setItemLabelGenerator(SkillCategory::label);
        category.setEmptySelectionAllowed(false);
        category.setValue(SkillCategory.LAINNYA);
        Button add = new Button("Tambah", VaadinIcon.PLUS.create(), e -> {
            try {
                skillUseCase.addSkill(name.getValue(), category.getValue());
                Notify.success("Skill \"" + name.getValue().trim() + "\" berhasil ditambahkan");
                name.clear();
                refresh();
            } catch (DomainException ex) {
                Notify.error(ex.getMessage());
            }
        });
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        HorizontalLayout form = new HorizontalLayout(name, category, add);
        form.setAlignItems(FlexComponent.Alignment.END);
        form.getStyle().set("flex-wrap", "wrap");

        grid.addColumn(Skill::getId).setHeader("ID").setSortable(true).setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(Skill::getName).setHeader("Nama").setSortable(true).setFlexGrow(1);
        grid.addColumn(s -> s.getCategory().label()).setHeader("Kategori").setSortable(true).setAutoWidth(true);
        grid.addColumn(new ComponentRenderer<>(s -> {
            Button delete = new Button(VaadinIcon.TRASH.create(), e -> {
                try {
                    skillUseCase.deleteSkill(s.getId());
                    Notify.success("Skill \"" + s.getName() + "\" dihapus");
                    refresh();
                } catch (DomainException ex) {
                    Notify.error(ex.getMessage());
                }
            });
            delete.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
            delete.setAriaLabel("Hapus skill " + s.getName());
            return delete;
        })).setHeader("Aksi").setAutoWidth(true).setFlexGrow(0);
        GridStyles.apply(grid);

        H1 title = new H1("Kelola Skill");
        title.addClassName("page-title");
        add(title, form, grid);
        expand(grid);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User me = AuthSession.currentUser(users);
        if (me == null) {
            return;
        }
        if (!me.isAdmin()) {
            event.forwardTo(CvView.class);
            return;
        }
        refresh();
    }

    private void refresh() {
        grid.setItems(skillUseCase.listSkills());
    }
}
