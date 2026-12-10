package org.delcom.ifs25044springbootcvlens.framework.view;

import org.delcom.ifs25044springbootcvlens.domain.entity.User;
import org.delcom.ifs25044springbootcvlens.domain.exception.ValidationException;
import org.delcom.ifs25044springbootcvlens.domain.repository.IUserRepository;
import org.delcom.ifs25044springbootcvlens.framework.auth.AuthSession;
import org.delcom.ifs25044springbootcvlens.usecase.AuthUseCase;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

@Route("login")
@PageTitle("Masuk | CVLens")
public class LoginView extends AuthPageLayout {

    private final AuthUseCase authUseCase;
    private final TextField username = new TextField("Username");
    private final PasswordField password = new PasswordField("Password");
    private final ProgressBar progress = Widgets.progressBar();
    private final Button loginButton = new Button("Masuk");

    public LoginView(AuthUseCase authUseCase, IUserRepository users) {
        super(users, "Masuk ke CVLens");
        this.authUseCase = authUseCase;

        Widgets.fullWidth(username, password, loginButton);
        // ID untuk otomasi/pengujian: harus menempel pada <input> native, bukan wrapper web component
        setNativeInputId(username, "login-username");
        setNativeInputId(password, "login-password");
        loginButton.setId("login-submit");
        loginButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        loginButton.addClickShortcut(Key.ENTER);
        loginButton.addClickListener(e -> doLogin());

        addToCard(username, password, progress, loginButton,
                new RouterLink("Belum punya akun? Daftar", RegisterView.class));
    }

    static void setNativeInputId(Component field, String id) {
        field.getElement().executeJs(
                "const set = () => { if (this.inputElement) { this.inputElement.id = $0; } "
                        + "else { setTimeout(set, 50); } }; set();", id);
    }

    private void doLogin() {
        progress.setVisible(true);
        loginButton.setEnabled(false);
        try {
            User user = authUseCase.login(username.getValue(), password.getValue());
            AuthSession.login(user);
            UI.getCurrent().navigate(CvView.class);
        } catch (ValidationException ex) {
            Notify.error(ex.getMessage());
        } finally {
            progress.setVisible(false);
            loginButton.setEnabled(true);
        }
    }
}
