package Ecommerce1.Ecommerce1;

import Ecommerce1.Ecommerce1.service.AuthService;
import Ecommerce1.Ecommerce1.util.DialogUtil;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.text.Text;

/**
 * LoginScreenController — handles login UI events only.
 * All auth logic delegated to AuthService.
 * Includes demo credentials button for easy testing.
 */
public class LoginScreenController {

    public interface OnLoginListener {
        void onLogin(String type, String email);
    }

    private OnLoginListener onLoginListener;
    private final AuthService authService = new AuthService();

    public void setOnLoginListener(OnLoginListener listener) {
        this.onLoginListener = listener;
    }

    @FXML private Label         titleLabel;
    @FXML private TextField     emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label         errorLabel;
    @FXML private Text          footerText;
    @FXML private Button        demoBtn;

    private String activeTab = "staff";

    // ── Demo credentials ──
    private static final String DEMO_STAFF_EMAIL    = "admin@raez.org.uk";
    private static final String DEMO_STAFF_PASSWORD = "admin123";
    private static final String DEMO_USER_EMAIL     = "testuser@gmail.com";
    private static final String DEMO_USER_PASSWORD  = "user123";

    @FXML
    private void initialize() {
        setStaffTab();
        clearForm();
    }

    @FXML private void onStaffTab() { setStaffTab(); clearForm(); }
    @FXML private void onUserTab()  { setUserTab();  clearForm(); }

    /**
     * Auto-fills the email and password fields with demo credentials
     * based on whichever tab is currently active.
     */
    @FXML
    private void onDemoCredentials() {
        if ("staff".equals(activeTab)) {
            emailField.setText(DEMO_STAFF_EMAIL);
            passwordField.setText(DEMO_STAFF_PASSWORD);
        } else {
            emailField.setText(DEMO_USER_EMAIL);
            passwordField.setText(DEMO_USER_PASSWORD);
        }
        DialogUtil.hideError(errorLabel);
    }

    @FXML
    private void onLogin() {
        DialogUtil.hideError(errorLabel);

        String email    = emailField.getText()    == null ? "" : emailField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            DialogUtil.showError(errorLabel, "Please fill in all fields.");
            return;
        }

        if ("staff".equals(activeTab)) {
            AuthService.AuthResult result = authService.authenticateStaff(email, password);
            if (!result.isSuccess()) { DialogUtil.showError(errorLabel, result.getMessage()); return; }
        } else {
            AuthService.AuthResult result = authService.authenticateUser(email, password);
            if (!result.isSuccess()) { DialogUtil.showError(errorLabel, result.getMessage()); return; }
        }

        if (onLoginListener != null) onLoginListener.onLogin(activeTab, email);
    }

    private void setStaffTab() {
        activeTab = "staff";
        titleLabel.setText("Warehouse Staff Login");
        footerText.setText("Authorised warehouse staff only.");
        emailField.setPromptText("name@raez.org.uk");
        if (demoBtn != null)
            demoBtn.setText("🔑  Demo: admin@raez.org.uk / admin123");
    }

    private void setUserTab() {
        activeTab = "user";
        titleLabel.setText("User Login");
        footerText.setText("General customer access.");
        emailField.setPromptText("yourname@gmail.com");
        if (demoBtn != null)
            demoBtn.setText("🔑  Demo: testuser@gmail.com / user123");
    }

    private void clearForm() {
        emailField.clear();
        passwordField.clear();
        DialogUtil.hideError(errorLabel);
    }
}