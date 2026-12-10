package org.delcom.ifs25044springbootcvlens.framework.view;

import org.delcom.ifs25044springbootcvlens.domain.exception.ValidationException;
import org.delcom.ifs25044springbootcvlens.domain.repository.IUserRepository;
import org.delcom.ifs25044springbootcvlens.framework.auth.AuthSession;
import org.delcom.ifs25044springbootcvlens.usecase.AuthUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

@Route("register")
@PageTitle("Daftar | CVLens")
public class RegisterView extends AuthPageLayout {

    private final AuthUseCase authUseCase;
    private final TextField fullName = new TextField("Nama lengkap");
    private final TextField username = new TextField("Username");
    private final PasswordField password = new PasswordField("Password");
    private final PasswordField confirm = new PasswordField("Ulangi password");
    private final ProgressBar progress = Widgets.progressBar();
    private final Button registerButton = new Button("Daftar");

    public RegisterView(AuthUseCase authUseCase, IUserRepository users) {
        super(users, "Buat Akun CVLens");
        this.authUseCase = authUseCase;

        Widgets.fullWidth(fullName, username, password, confirm, registerButton);
        registerButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        registerButton.addClickListener(e -> doRegister());
        addToCard(fullName, username, password, confirm, progress, registerButton,
                new RouterLink("Sudah punya akun? Masuk", LoginView.class));
    }

    private void doRegister() {
        progress.setVisible(true);
        registerButton.setEnabled(false);
        try {
            if (!password.getValue().equals(confirm.getValue())) {
                throw new ValidationException("Konfirmasi password tidak sama");
            }
            authUseCase.register(username.getValue(), password.getValue(), fullName.getValue());
            AuthSession.login(authUseCase.login(username.getValue(), password.getValue()));
            Notify.success("Registrasi berhasil. Selamat datang!");
            UI.getCurrent().navigate(CvView.class);
        } catch (ValidationException ex) {
            Notify.error(ex.getMessage());
        } finally {
            progress.setVisible(false);
            registerButton.setEnabled(true);
        }
    }
}
