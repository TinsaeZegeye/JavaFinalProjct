package Controller;

import Main.Main;
import Model.NavigationUtil;
import Model.Order;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class AdminLoginController implements Initializable {

    private final static String admin = "Admin1234";
    private final static String uPassword = "password1234";
    Main back = new Main();

    @FXML
    private PasswordField adminPassword;

    @FXML
    private FontAwesomeIconView backToHome;

    @FXML
    private Button loginBtn;

    @FXML
    private Label messageLabel;

    @FXML
    private TextField username;

    @Override
    public void initialize(URL location, ResourceBundle resource){
        loginBtn.setOnAction(event->
                handleAdminLogin()
        );

        backToHome.setOnMouseClicked(mouseEvent -> {
            NavigationUtil.navigateTo("welcome.fxml", backToHome, "Welcome Page");
        });
    }

    private void handleAdminLogin(){
        String username = this.username.getText();
        String password = this.adminPassword.getText();

        if(username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("All fields should be filled!");
            messageLabel.setStyle("-fx-text-fill: yellow;");
            return;
        }

        if(username.equals(admin) && password.equals(uPassword)){
            messageLabel.setText("Logged in successfully!");
            messageLabel.setStyle("-fx-text-fill: green;");

            Order.showAlert("Admin logged in Successfully!");
            NavigationUtil.navigateTo("adminPanel.fxml", loginBtn, "Admin Panel");
        }else {
            messageLabel.setText("Incorrect username or Password");
            messageLabel.setStyle("-fx-text-fill: red;");
            adminPassword.setText("");
        }
    }
}