package Model;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class NavigationUtil {

    public static void navigateTo(String filename, Node sourceNode, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    NavigationUtil.class.getResource("/View/" + filename)
            );

            Parent root = loader.load();
            Stage stage = (Stage) sourceNode.getScene().getWindow();

            stage.setTitle(title);
            stage.sizeToScene();

            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            System.out.println("Error loading " + filename + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}