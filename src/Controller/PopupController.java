package Controller;

import Model.Electronics;
import Model.NavigationUtil;
import Model.Order;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

import java.net.URL;
import java.util.ResourceBundle;

public class PopupController implements Initializable {

    @FXML
    private Button addPro;

    @FXML
    private TextField batteryLabel;

    @FXML
    private TextField idLabel;

    @FXML
    private TextField imgSrcLabel;

    @FXML
    private TextField modelLabel;

    @FXML
    private TextField nameLabel;

    @FXML
    private TextField priceLabel;

    @FXML
    private TextField quantityLabel;

    @FXML
    private TextField statusLabel;

    @FXML
    private TextField storageLabel;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        addPro.setOnAction(e -> {
            try {
                int id = Integer.parseInt(idLabel.getText().trim());
                String name = nameLabel.getText().trim();
                String model = modelLabel.getText().trim();
                String battery = batteryLabel.getText().trim();
                String storage = storageLabel.getText().trim();
                String status = statusLabel.getText().trim();
                String img = imgSrcLabel.getText().trim();
                int quantity = Integer.parseInt(quantityLabel.getText().trim());
                double price = Double.parseDouble(priceLabel.getText().trim());

                String errorMessage = validateInputs(id, name, model, battery, storage,
                        status, img, quantity, price);

                if (!errorMessage.isEmpty()) {
                    Order.showAlert("Validation Error", errorMessage);
                    return;
                }

                String data = String.format("%d,%s,%s,%.2f,%d,%s,%s,%s,%s\n",
                        id, name, model, price, quantity, img, storage, battery, status);


                Electronics.writeProducts(data, false);
                Order.showAlert("Product added successfully!");


                NavigationUtil.navigateTo("adminPanel.fxml", addPro, "Admin Panel");

            } catch (NumberFormatException ex) {
                Order.showAlert("Input Error", "Please enter valid numbers for ID, Price, and Quantity!");
            } catch (Exception ex) {
                Order.showAlert("Error", "An error occurred: " + ex.getMessage());
                ex.printStackTrace();
            }
        });
    }

    private String validateInputs(int id, String name, String model, String battery,
                                  String storage, String status, String img,
                                  int quantity, double price) {

        StringBuilder errors = new StringBuilder();

        if (name.isEmpty()) errors.append("• Name is required\n");
        if (model.isEmpty()) errors.append("• Model is required\n");
        if (battery.isEmpty()) errors.append("• Battery info is required\n");
        if (storage.isEmpty()) errors.append("• Storage info is required\n");
        if (status.isEmpty()) errors.append("• Status is required\n");
        if (img.isEmpty()) errors.append("• Image path is required\n");

        if (id <= 0) errors.append("• ID must be positive\n");
        if (isIdExist(id)) errors.append("• ID already exists\n");
        if (quantity <= 0) errors.append("• Quantity must be positive\n");
        if (price <= 0) errors.append("• Price must be positive\n");

        return errors.toString();
    }

    private boolean isIdExist(int check) {
        return Electronics.getElectronics()
                .stream().anyMatch(n -> n.getId() == check);
    }
}