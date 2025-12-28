package Controller;

import Model.NavigationUtil;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;

import java.net.URL;
import java.util.ResourceBundle;


public class WelcomeScreenController implements Initializable {

    @FXML
    private Button adminLogin;

    @FXML
    private AnchorPane pane;

    @FXML
    private Button startShopping;

   @Override
    public void initialize(URL location, ResourceBundle resource ){

       adminLogin.setOnAction(handleClick());
       startShopping.setOnAction(handleClick());
   }
    public EventHandler<ActionEvent> handleClick() {
       return event->{

           if(event.getSource() == adminLogin){
               System.out.println("Admin Button Clicked!!");
               NavigationUtil.navigateTo("admin.fxml", adminLogin, "Admin Login");

           }else if(event.getSource() == startShopping) {
               System.out.println("Start Shopping Clicked!!");
               NavigationUtil.navigateTo("market.fxml", startShopping, "AASTU Marketplace");
           }
       };
    }
}