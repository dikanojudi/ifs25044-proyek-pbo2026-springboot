package org.delcom.ifs25044springbootcvlens.framework.view;

import org.delcom.ifs25044springbootcvlens.domain.repository.IUserRepository;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

/**
 * Halaman awal PUBLIK (/): bisa dibuka tanpa login dan tidak dialihkan ke /login.
 * Halaman yang dilindungi login ada di /dashboard, /profile, dan seterusnya.
 */
@Route("")
@PageTitle("CVLens | Analisis CV Berbasis AI")
public class LandingView extends AuthPageLayout {

    public LandingView(IUserRepository users) {
        super(users, "CVLens");
        addToCard(
                new Paragraph("Analisis CV, skill gap, dan skor kecocokan lowongan magang berbasis AI "
                        + "untuk mahasiswa Informatika."),
                new RouterLink("Masuk", LoginView.class),
                new RouterLink("Daftar akun baru", RegisterView.class),
                new RouterLink("Buka dashboard", CvView.class),
                new RouterLink("Tentang aplikasi", AboutView.class));
    }

    /** Boleh dibuka siapa saja (termasuk yang sudah login), jadi tidak ada pengalihan. */
    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        // sengaja kosong
    }
}
