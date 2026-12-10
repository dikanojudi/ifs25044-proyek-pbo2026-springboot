package org.delcom.ifs25044springbootcvlens.framework.view;

import org.delcom.ifs25044springbootcvlens.adapter.storage.FileStorage;
import org.delcom.ifs25044springbootcvlens.domain.entity.User;
import org.delcom.ifs25044springbootcvlens.domain.exception.DomainException;
import org.delcom.ifs25044springbootcvlens.domain.exception.ValidationException;
import org.delcom.ifs25044springbootcvlens.domain.repository.IUserRepository;
import org.delcom.ifs25044springbootcvlens.framework.auth.AuthSession;
import org.delcom.ifs25044springbootcvlens.usecase.UserUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import com.vaadin.flow.server.streams.UploadHandler;

@Route(value = "profile", layout = MainLayout.class)
@RouteAlias(value = "settings", layout = MainLayout.class)
@PageTitle("Profil | CVLens")
public class ProfileView extends VerticalLayout implements BeforeEnterObserver {

    private final IUserRepository users;
    private final UserUseCase userUseCase;
    private final FileStorage storage;

    public ProfileView(IUserRepository users, UserUseCase userUseCase, FileStorage storage) {
        this.users = users;
        this.userUseCase = userUseCase;
        this.storage = storage;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User me = AuthSession.currentUser(users);
        if (me == null) {
            return;
        }
        removeAll();
        build(me);
    }

    private void build(User me) {
        Avatar avatar = new Avatar(me.getFullName());
        avatar.setHeight("96px");
        avatar.setWidth("96px");
        avatar.setImage(me.getPhotoPath() == null ? null : "/uploads/" + me.getPhotoPath());

        ProgressBar bar = Widgets.progressBar();

        Upload photo = new Upload(UploadHandler.inMemory((metadata, data) -> {
            bar.setVisible(true);
            try {
                String path = storage.store(metadata.fileName(), data);
                userUseCase.updatePhoto(me.getId(), path);
                Notify.success("Foto profil diperbarui");
                UI.getCurrent().getPage().reload();
            } catch (DomainException ex) {
                Notify.error(ex.getMessage());
            } finally {
                bar.setVisible(false);
            }
        }));
        photo.setMaxFiles(1);
        photo.setMaxFileSize(5 * 1024 * 1024);
        photo.setAcceptedFileTypes("image/png", "image/jpeg", "image/gif", "image/webp");
        photo.setUploadButton(new Button("Ganti foto"));

        TextField username = new TextField("Username");
        username.setValue(me.getUsername());
        username.setReadOnly(true);
        TextField role = new TextField("Role");
        role.setValue(me.getRole().name());
        role.setReadOnly(true);
        TextField fullName = new TextField("Nama lengkap");
        fullName.setValue(me.getFullName());
        PasswordField password = new PasswordField("Password baru (kosongkan bila tidak diubah)");
        PasswordField confirm = new PasswordField("Ulangi password baru");
        Widgets.fullWidth(username, role, fullName, password, confirm);

        Button save = new Button("Simpan");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.addClickListener(e -> {
            bar.setVisible(true);
            save.setEnabled(false);
            try {
                if (!password.getValue().equals(confirm.getValue())) {
                    throw new ValidationException("Konfirmasi password tidak sama");
                }
                userUseCase.updateProfile(me.getId(), fullName.getValue(), password.getValue());
                Notify.success("Profil berhasil disimpan");
                UI.getCurrent().getPage().reload();
            } catch (DomainException ex) {
                Notify.error(ex.getMessage());
            } finally {
                bar.setVisible(false);
                save.setEnabled(true);
            }
        });

        H1 title = new H1("Profil Saya");
        title.addClassName("page-title");
        VerticalLayout form = new VerticalLayout(title, avatar, photo, username, role,
                fullName, password, confirm, bar, save);
        form.setPadding(false);
        add(new PageCard(form));
    }
}
