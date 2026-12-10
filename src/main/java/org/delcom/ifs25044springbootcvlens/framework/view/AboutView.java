package org.delcom.ifs25044springbootcvlens.framework.view;

import org.delcom.ifs25044springbootcvlens.domain.repository.IUserRepository;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

/** Halaman publik: penjelasan singkat aplikasi. */
@Route("about")
@PageTitle("Tentang | CVLens")
public class AboutView extends AuthPageLayout {

    public AboutView(IUserRepository users) {
        super(users, "Tentang CVLens");
        addToCard(
                new Paragraph("CVLens membantu mahasiswa Informatika menganalisis CV dengan AI, "
                        + "melihat skill yang masih kurang, dan menghitung skor kecocokan dengan lowongan magang."),
                new RouterLink("Masuk", LoginView.class),
                new RouterLink("Daftar akun baru", RegisterView.class));
    }

    /** Halaman ini boleh dibuka siapa saja, jadi tidak ada pengalihan untuk pengguna yang sudah login. */
    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        // sengaja kosong
    }
}
