package Controller;

import Model.Electronics;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.util.Objects;

public class ItemController {

    @FXML
    private ImageView img;
    @FXML
    private Label nameLabel;
    @FXML
    private Label priceLabel;
    @FXML
    private Label statusLabel;
    @FXML
    private Label modelLabel;
    @FXML
    private Label proQuantity;

    public void setData(Electronics electronics) {
        System.out.println("DEBUG: Starting setData");
        System.out.println("DEBUG: electronics = " + electronics);

        if (electronics == null) {
            System.err.println("ERROR: Electronics object is null!");
            return;
        }

        System.out.println("DEBUG: electronics.getName() = " + electronics.getName());
        System.out.println("DEBUG: electronics.getImg() = " + electronics.getImg());

        nameLabel.setText(electronics.getName());
        priceLabel.setText("ETB " + electronics.getPrice());
        statusLabel.setText(electronics.getStatus());
        modelLabel.setText(electronics.getModel());
        proQuantity.setText(electronics.getQuantity() > 0 ? "In Stock" : "Out of Stock");

        Image image = new Image(
                Objects.requireNonNull(getClass().getResourceAsStream(electronics.getImg()))
        );
        img.setImage(image);
    }
}