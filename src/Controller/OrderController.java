package Controller;

import Model.Electronics;
import Model.NavigationUtil;
import Model.Order;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;

import java.net.URL;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.ResourceBundle;

import static Model.Order.orderNum;
import static Model.Order.showAlert;

public class OrderController implements Initializable {

    @FXML
    private Button back;

    @FXML
    private ComboBox<Integer> block;

    @FXML
    private TextField dormNo;

    @FXML
    private TextField nameInput;

    @FXML
    private Button order;

    @FXML
    private TextField phone;

    @FXML
    private Button resetAll;

    Order count = new Order();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        block.getItems().addAll(6, 5, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 25, 28);
        block.setValue(10);
        order.setOnAction(event-> {
            handleOrder();
        });

        resetAll.setOnAction(event-> {
            resetFields();
        });

        back.setOnAction(event-> {
            resetFields();
            handleBack();
        });
    }

    private void handleOrder() {
        if (!validateInputs()) {
            return;
        }

        try {
            Order date = new Order();

            String name = nameInput.getText().trim();
            String phoneNum = phone.getText().trim();
            Integer blockNum = block.getValue();
            Integer dorm = Integer.parseInt(dormNo.getText().trim());
            date.setDate(LocalDateTime.now());

            if (Electronics.getItems().isEmpty()) {
                showAlert("Empty Cart", "Your cart is empty. Add items before ordering!");
                return;
            }

            double totalPrice = 0;
            int[] productId = new int[Electronics.getItems().size()];
            int[] productQty = new int[Electronics.getItems().size()];

            int i = 0;
            for(Electronics e : Electronics.getItems()) {
                if (e.getCartQty() > 0) {
                    productId[i] = e.getId();
                    productQty[i] = e.getCartQty();
                    totalPrice += e.getPrice() * e.getCartQty();
                    i++;
                }
            }

            Electronics.writeProducts("", true);

            ArrayList<String> productData = new ArrayList<>();
            for(Electronics e : Electronics.getElectronics()){
                String data = String.format("%d,%s,%s,%.2f,%d,%s,%s,%s,%s\n",
                        e.getId(), e.getName(), e.getModel(),
                        e.getPrice(), e.getQuantity(), e.getImg(),
                        e.getStorage(), e.getBattery(), e.getStatus());

                productData.add(data);
            }

            for(String s: productData) {
                Electronics.writeProducts(s, false);
            }

            count.setOrderCounter(count.getOrderCounter() + 1);
            String orderData = String.format("%d#%s#%s#%d#%d#%.2f#%s#%s#%s\n",
                    Order.orderNum, name, phoneNum, blockNum, dorm,
                    totalPrice, Arrays.toString(productId), Arrays.toString(productQty),
                    date.getDate().toString());


            Order order = new Order();
            order.setOrderCounter(orderNum);
            Order.orderNum++;
            order.writeToFile(orderData, false);
            clearCart();

            showAlert("Success", "Order created successfully!");
            resetFields();
            backToMarket();

        } catch (NumberFormatException e) {
            showAlert("Invalid Input", "Please enter a valid number for dorm!");
        } catch (Exception e) {
            showAlert("Error", "An error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean idExistInCart(int id) {

        return Electronics.getItems().stream().anyMatch(
                e-> e.getId() == id);
    }

    private boolean validateInputs() {
        StringBuilder errors = new StringBuilder();

        if (nameInput.getText().trim().isEmpty()) {
            errors.append("• Name is required\n");
        }

        String phoneText = phone.getText().trim();
        if (phoneText.isEmpty()) {
            errors.append("• Phone number is required\n");
        } else if (!phoneText.matches("\\d{10}")) {
            errors.append("• Phone must be 10 digits\n");
        }

        String dormText = dormNo.getText().trim();
        if (dormText.isEmpty()) {
            errors.append("• Dorm number is required\n");
        } else {
            try {
                int dorm = Integer.parseInt(dormText);
                if (dorm <= 0) {
                    errors.append("• Dorm must be positive\n");
                }
            } catch (NumberFormatException e) {
                errors.append("• Dorm must be a number\n");
            }
        }

        if (block.getValue() == null) {
            errors.append("• Block is required\n");
        }
        if (!errors.isEmpty()) {
            Order.showAlert("Validation Error", errors.toString());
            return false;
        }
        return true;
    }

    private void clearCart() {
        for(Electronics e : Electronics.getItems()) {
            e.setCartQty(0);
        }
        Electronics.getItems().clear();
    }

    public void resetFields(){
        phone.setText("");
        nameInput.setText("");
        dormNo.setText("");
        block.setValue(10);
    }

    private void backToMarket(){
            NavigationUtil.navigateTo("market.fxml", order, "AASTU Marketplace");
    }

    private void handleBack(){
            NavigationUtil.navigateTo("cart.fxml", back, "Your Cart");
    }
}