package Controller;

import Model.Electronics;
import Model.NavigationUtil;
import Model.Order;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;

import java.net.URL;
import java.util.ResourceBundle;

public class CartController implements Initializable {

    @FXML
    private Label back;

    @FXML
    private AnchorPane parent;

    @FXML
    private Button buyAll;

    @FXML
    private Button removeAll;

    @FXML
    private TableColumn<Electronics, String> colModel;

    @FXML
    private TableColumn<Electronics, String> colName;

    @FXML
    private TableColumn<Electronics, Double> colPrice;

    @FXML
    private TableColumn<Electronics, Void> colQtyAction;

    @FXML
    private TableColumn<Electronics, Integer> colProId;

    @FXML
    private TableColumn<Electronics, Void> colRemove;

    @FXML
    private Label quantity;

    @FXML
    private TableView<Electronics> tableView;

    @FXML
    private Label totalPrice;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        colProId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colModel.setCellValueFactory(new PropertyValueFactory<>("model"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));

        setupQuantityColumn();
        setupRemoveColumn();

        tableView.setItems(Electronics.getItems());
        updateTotals();

        back.setOnMouseClicked(e -> {
            handleBack();
        });

        buyAll.setOnAction(event->{
            loadOrder();
        });

        removeAll.setOnAction(event -> {
            removeAllItems();
        });
    }

    private void setupQuantityColumn() {
        colQtyAction.setCellFactory(col -> new TableCell<Electronics, Void>() {
            private final Button minus = new Button("-");
            private final Button plus = new Button("+");
            private final Label qtyLabel = new Label();
            private final HBox box = new HBox(8, minus, qtyLabel, plus);

            {
                box.setStyle("-fx-alignment: center;");

                updateButtonStates();

                minus.setOnAction(e -> {
                    Electronics item = getTableView().getItems().get(getIndex());

                    if (item.getCartQty() > 1) {
                        item.setCartQty(item.getCartQty() - 1);
                        item.setQuantity(item.getQuantity() + 1);

                        getTableView().refresh();
                        updateTotals();
                        updateButtonStates();

                    } else if (item.getCartQty() == 1) {
                        removeItem(item);
                    }
                });

                plus.setOnAction(e -> {
                    Electronics item = getTableView().getItems().get(getIndex());

                    if (item.getQuantity() > 0) {
                        item.setCartQty(item.getCartQty() + 1);
                        item.setQuantity(item.getQuantity() - 1);

                        getTableView().refresh();
                        updateTotals();
                        updateButtonStates();
                    }
                });
            }

            private void updateButtonStates() {

                if (getTableView() == null || getIndex() < 0 ||
                        getIndex() >= getTableView().getItems().size()) {
                    return;
                }

                Electronics item = getTableView().getItems().get(getIndex());

                minus.setDisable(item.getCartQty() <= 1);
                plus.setDisable(item.getQuantity() <= 0);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);

                if (empty) {
                    setGraphic(null);
                } else {
                    Electronics current = getTableView().getItems().get(getIndex());
                    qtyLabel.setText(String.valueOf(current.getCartQty()));

                    minus.setDisable(current.getCartQty() <= 1);
                    plus.setDisable(current.getQuantity() <= 0);

                    setGraphic(box);
                }
            }
        });
    }

    private void setupRemoveColumn() {
        colRemove.setCellFactory(col -> new TableCell<Electronics, Void>() {
            private final Button removeBtn = new Button("Remove");

            {
                removeBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
                removeBtn.setOnAction(e -> {
                    Electronics item = getTableView().getItems().get(getIndex());
                    removeItem(item);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);

                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(removeBtn);
                }
            }
        });
    }

    private void removeItem(Electronics item) {
        item.setQuantity(item.getQuantity() + item.getCartQty());
        item.setCartQty(0);

        tableView.getItems().remove(item);
        tableView.refresh();
        updateTotals();
    }

    private void updateTotals() {
        double total = 0;
        int items = 0;
        for(Electronics electronics : tableView.getItems()) {
            total += electronics.getCartQty() * electronics.getPrice();
            items += electronics.getCartQty();
        }

        totalPrice.setText(String.format("ETB %,.2f", total));
        quantity.setText("" + items);
    }

    public void handleBack() {
        Electronics.getItems().clear();
        NavigationUtil.navigateTo("market.fxml", back, "AASTU Marketplace");
    }

    private void loadOrder(){
        if(Electronics.getItems().isEmpty()) {
            Order.showAlert("Empty Cart", "No Items in the cart!\nAdd Products to continue!");
            return;
        }
        NavigationUtil.navigateTo("order.fxml", buyAll, "Order now");
    }

    private void removeAllItems(){
        for(Electronics e: Electronics.getItems()) {
            e.setQuantity(e.getQuantity() + e.getCartQty());
            e.setCartQty(0);
        }

        Electronics.getItems().clear();
        updateTotals();
    }
}