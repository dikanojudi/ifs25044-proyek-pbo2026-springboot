package org.delcom.ifs25044springbootcvlens.framework.view;

import org.delcom.ifs25044springbootcvlens.domain.entity.User;
import org.delcom.ifs25044springbootcvlens.domain.repository.IUserRepository;
import org.delcom.ifs25044springbootcvlens.framework.auth.AuthSession;
import org.delcom.ifs25044springbootcvlens.usecase.UserUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** Khusus ADMIN: daftar pengguna. */
@Route(value = "users", layout = MainLayout.class)
@PageTitle("Pengguna | CVLens")
public class UsersView extends VerticalLayout implements BeforeEnterObserver {

    private final IUserRepository users;
    private final UserUseCase userUseCase;
    private final Grid<User> grid = new Grid<>(User.class, false);

    public UsersView(IUserRepository users, UserUseCase userUseCase) {
        this.users = users;
        this.userUseCase = userUseCase;
        setSizeFull();

        grid.addColumn(User::getId).setHeader("ID").setSortable(true).setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(User::getUsername).setHeader("Username").setSortable(true);
        grid.addColumn(User::getFullName).setHeader("Nama").setSortable(true).setFlexGrow(1);
        grid.addColumn(u -> u.getRole().name()).setHeader("Role").setSortable(true).setAutoWidth(true);
        grid.addColumn(new ComponentRenderer<>(u -> {
            Button open = new Button("Lihat CV", VaadinIcon.EYE.create(),
                    e -> UI.getCurrent().navigate(UserCvsView.class, u.getId()));
            open.addThemeVariants(ButtonVariant.LUMO_SMALL);
            return open;
        })).setHeader("Aksi").setAutoWidth(true).setFlexGrow(0);
        GridStyles.apply(grid);

        H1 title = new H1("Daftar Pengguna");
        title.addClassName("page-title");
        add(title, grid);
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
        grid.setItems(userUseCase.listUsers());
    }
}
