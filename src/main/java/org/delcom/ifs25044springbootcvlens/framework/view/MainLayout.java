package org.delcom.ifs25044springbootcvlens.framework.view;

import org.delcom.ifs25044springbootcvlens.domain.entity.User;
import org.delcom.ifs25044springbootcvlens.domain.repository.IUserRepository;
import org.delcom.ifs25044springbootcvlens.framework.auth.AuthSession;
import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.contextmenu.ContextMenu;
import com.vaadin.flow.component.html.Aside;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.UIScope;

/**
 * Sidebar + menu avatar. Struktur landmark: header (banner), aside (menu samping), main (konten).
 * Juga menjadi guard login untuk semua halaman terproteksi.
 */
@SpringComponent
@UIScope
public class MainLayout extends AppLayout implements BeforeEnterObserver {

    private final IUserRepository users;
    private final SideNav nav = new SideNav();
    private final Avatar avatar = new Avatar();
    private final Span userName = new Span();
    private final Main main = new Main();

    public MainLayout(IUserRepository users) {
        this.users = users;

        DrawerToggle toggle = new DrawerToggle();
        toggle.setAriaLabel("Buka atau tutup menu navigasi");
        Span brand = new Span("CVLens");
        brand.addClassName("app-brand");

        userName.addClassName("user-name");
        avatar.getStyle().set("cursor", "pointer");
        ContextMenu menu = new ContextMenu(avatar);
        menu.setOpenOnClick(true);
        menu.addItem("Profil", e -> UI.getCurrent().navigate(ProfileView.class));
        menu.addItem("Keluar", e -> {
            AuthSession.logout();
            UI.getCurrent().navigate(LoginView.class);
        });

        HorizontalLayout userArea = new HorizontalLayout(userName, avatar);
        userArea.setAlignItems(FlexComponent.Alignment.CENTER);

        HorizontalLayout bar = new HorizontalLayout(toggle, brand, userArea);
        bar.setWidthFull();
        bar.setAlignItems(FlexComponent.Alignment.CENTER);
        bar.expand(brand);
        bar.getStyle().set("padding", "0 var(--lumo-space-m)");

        Header header = new Header(bar);
        header.setWidthFull();
        addToNavbar(header);

        Aside sidebar = new Aside(nav);
        sidebar.getElement().setAttribute("aria-label", "Menu samping");
        addToDrawer(sidebar);

        main.getStyle().set("height", "100%").set("box-sizing", "border-box");
        setContent(main);
    }

    /** Konten halaman selalu dibungkus elemen main (landmark utama). */
    @Override
    public void showRouterLayoutContent(HasElement content) {
        main.removeAll();
        if (content != null) {
            main.getElement().appendChild(content.getElement());
        }
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User user = AuthSession.currentUser(users);
        if (user == null) {
            event.forwardTo(LoginView.class);
            return;
        }
        render(user);
    }

    private void render(User user) {
        nav.removeAll();
        nav.addItem(new SideNavItem("CV Saya", CvView.class, VaadinIcon.FILE_TEXT.create()));
        nav.addItem(new SideNavItem("Lowongan", JobsView.class, VaadinIcon.BRIEFCASE.create()));
        nav.addItem(new SideNavItem("Profil", ProfileView.class, VaadinIcon.USER.create()));
        if (user.isAdmin()) {
            nav.addItem(new SideNavItem("Skill", SkillsView.class, VaadinIcon.TAGS.create()));
            nav.addItem(new SideNavItem("Pengguna", UsersView.class, VaadinIcon.USERS.create()));
        }
        userName.setText(user.getFullName());
        avatar.setName(user.getFullName());
        avatar.setImage(user.getPhotoPath() == null ? null : "/uploads/" + user.getPhotoPath());
    }
}
