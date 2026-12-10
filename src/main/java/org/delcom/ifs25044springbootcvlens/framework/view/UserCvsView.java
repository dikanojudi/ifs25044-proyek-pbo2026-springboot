package org.delcom.ifs25044springbootcvlens.framework.view;

import org.delcom.ifs25044springbootcvlens.adapter.presenter.CvLensPresenter;
import org.delcom.ifs25044springbootcvlens.domain.entity.User;
import org.delcom.ifs25044springbootcvlens.domain.exception.EntityNotFoundException;
import org.delcom.ifs25044springbootcvlens.domain.repository.IUserRepository;
import org.delcom.ifs25044springbootcvlens.framework.auth.AuthSession;
import org.delcom.ifs25044springbootcvlens.usecase.CvUseCase;
import org.delcom.ifs25044springbootcvlens.usecase.HistoryUseCase;
import org.delcom.ifs25044springbootcvlens.usecase.UserUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.OptionalParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** Khusus ADMIN: CV milik pengguna lain (read-only). URL: /user-cvs/{userId}. */
@Route(value = "user-cvs", layout = MainLayout.class)
@PageTitle("CV Pengguna | CVLens")
public class UserCvsView extends VerticalLayout implements HasUrlParameter<Integer> {

    private final IUserRepository users;
    private final UserUseCase userUseCase;
    private final CvUseCase cvUseCase;
    private final HistoryUseCase history;
    private final CvLensPresenter presenter;

    public UserCvsView(IUserRepository users, UserUseCase userUseCase, CvUseCase cvUseCase,
                       HistoryUseCase history, CvLensPresenter presenter) {
        this.users = users;
        this.userUseCase = userUseCase;
        this.cvUseCase = cvUseCase;
        this.history = history;
        this.presenter = presenter;
        setSizeFull();
    }

    @Override
    public void setParameter(BeforeEvent event, @OptionalParameter Integer userId) {
        User me = AuthSession.currentUser(users);
        if (me == null) {
            return; // MainLayout mengalihkan ke /login
        }
        if (!me.isAdmin()) {
            event.forwardTo(CvView.class);
            return;
        }
        if (userId == null) {
            event.forwardTo(UsersView.class);
            return;
        }
        try {
            build(userUseCase.getUser(userId));
        } catch (EntityNotFoundException ex) {
            Notify.error(ex.getMessage());
            event.forwardTo(UsersView.class);
        }
    }

    private void build(User target) {
        removeAll();
        SummaryCards summary = new SummaryCards();
        CvGrid grid = new CvGrid(presenter, null); // read-only
        Runnable[] refresh = new Runnable[1];
        FilterBar filterBar = new FilterBar(() -> refresh[0].run());
        refresh[0] = () -> {
            grid.setItems(cvUseCase.listCvs(target.getId(), filterBar.getKeyword(), filterBar.getSort()));
            summary.update(history.getSummary(target.getId()));
        };
        Button back = new Button("Kembali", VaadinIcon.ARROW_LEFT.create(),
                e -> UI.getCurrent().navigate(UsersView.class));
        H1 title = new H1("CV " + target.getFullName() + " (" + target.getUsername() + ") - read-only");
        title.addClassName("page-title");
        HorizontalLayout header = new HorizontalLayout(back, title);
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        add(header, summary, filterBar, grid);
        expand(grid);
        refresh[0].run();
    }
}
