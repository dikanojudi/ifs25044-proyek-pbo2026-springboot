package org.delcom.ifs25044springbootcvlens.framework.view;

import org.delcom.ifs25044springbootcvlens.domain.repository.IUserRepository;
import org.delcom.ifs25044springbootcvlens.framework.auth.AuthSession;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;

/**
 * Dasar halaman publik berbentuk kartu di tengah (login, daftar).
 * Memberi landmark role="main" dan satu H1, serta mengalihkan pengguna yang sudah login.
 */
public abstract class AuthPageLayout extends VerticalLayout implements BeforeEnterObserver {

    private final IUserRepository users;
    private final VerticalLayout card = new VerticalLayout();

    protected AuthPageLayout(IUserRepository users, String heading) {
        this.users = users;
        getElement().setAttribute("role", "main");
        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        H1 title = new H1(heading);
        title.addClassName("page-title");
        card.add(title);
        card.setPadding(false);
        add(new PageCard(card));
    }

    /** Menambahkan komponen ke dalam kartu (di bawah judul H1). */
    protected void addToCard(Component... components) {
        card.add(components);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.currentUser(users) != null) {
            event.forwardTo(CvView.class);
        }
    }
}
