package Controller;

import Model.Electronics;
import Model.NavigationUtil;
import Model.Order;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;

import java.net.URL;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Optional;
import java.util.ResourceBundle;

public class AdminPanelController implements Initializable {

    @FXML
    private Button addNewPro;

    @FXML
    private FontAwesomeIconView back;

    @FXML
    private TableColumn<Electronics, Integer> counter;

    @FXML
    private TableColumn<Order, String> orderItemsQuantity;

    @FXML
    private TableColumn<Order, String> orderItems;

    @FXML
    private TableColumn<Electronics, String> proBattery;

    @FXML
    private TableColumn<Electronics, Integer> proID;

    @FXML
    private TableColumn<Electronics, String> proModel;

    @FXML
    private TableColumn<Electronics, String> proName;

    @FXML
    private TableColumn<Electronics, Double> proPrice;

    @FXML
    private TableColumn<Electronics, Integer> proQty;

    @FXML
    private TableColumn<Electronics, String> proStatus;

    @FXML
    private TableColumn<Electronics, String> proStorage;

    @FXML
    private TableColumn<Electronics, Void> removePro;

    @FXML
    private TableColumn<Order, Void> status;

    @FXML
    private Label totalOrders;

    @FXML
    private TableColumn<Order, Double> totalPrice;

    @FXML
    private TableColumn<Order, LocalDateTime> orderDate;

    @FXML
    private Label totalPros;

    @FXML
    private TableColumn<Order, Integer> userBlock;

    @FXML
    private TableColumn<Order, Integer> userDorm;

    @FXML
    private TableColumn<Order, String> userPhone;

    @FXML
    private TableColumn<Order, String> username;

    @FXML
    private TableView<Order> orderView;

    @FXML
    private TableView<Electronics> productsView;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        initializeProductTable();
        initializeOrderTable();
        addNewPro.setOnAction(e->{
            NavigationUtil.navigateTo("popup.fxml", addNewPro, "Add New Product");
        });

        back.setOnMouseClicked(event->{
            NavigationUtil.navigateTo("welcome.fxml", back, "Welcome to AASTU Electronics Marketplace");
        });
    }

    public void initializeOrderTable(){
        Order.getOrders().clear();

        counter.setCellValueFactory( new PropertyValueFactory<>("orderCounter"));
        username.setCellValueFactory( new PropertyValueFactory<>("userName"));
        userPhone.setCellValueFactory( new PropertyValueFactory<>("phoneNum"));
        userBlock.setCellValueFactory( new PropertyValueFactory<>("userBlock"));
        userDorm.setCellValueFactory( new PropertyValueFactory<>("userDorm"));
        orderItems.setCellValueFactory( new PropertyValueFactory<>("orderProductId"));
        orderItemsQuantity.setCellValueFactory( new PropertyValueFactory<>("orderProductQty"));
        totalPrice.setCellValueFactory( new PropertyValueFactory<>("totalPrice"));
        orderDate.setCellValueFactory( new PropertyValueFactory<>("date"));
        setupButtons(status, orderView, "Delivered");

        Order.readOrders();
        orderView.setItems(Order.getOrders());
        totalOrders.setText(""+ Order.getOrders().size());
    }

    public void initializeProductTable(){
        Electronics.getElectronics().clear();

        proID.setCellValueFactory( new PropertyValueFactory<>("id"));
        proName.setCellValueFactory( new PropertyValueFactory<>("name"));
        proModel.setCellValueFactory( new PropertyValueFactory<>("model"));
        proPrice.setCellValueFactory( new PropertyValueFactory<>("price"));
        proQty.setCellValueFactory( new PropertyValueFactory<>("quantity"));
        proBattery.setCellValueFactory( new PropertyValueFactory<>("battery"));
        proStatus.setCellValueFactory( new PropertyValueFactory<>("status"));
        proStorage.setCellValueFactory( new PropertyValueFactory<>("storage"));
        setupButtons(removePro, productsView, "Remove");

        Electronics.readProducts();
        productsView.setItems(Electronics.getElectronics());
        totalPros.setText("" + Electronics.getElectronics().size());
    }

    private <T>void setupButtons(TableColumn<T, Void> column, TableView<T> cols, String text) {
        column.setCellFactory(new Callback<TableColumn<T, Void>, TableCell<T, Void>>() {
            @Override
            public TableCell<T, Void> call(final TableColumn<T, Void> param) {
                return new TableCell<T, Void>() {
                    private final Button button = new Button(text);

                    {
                        button.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
                        button.setOnAction(e -> {
                            if (getTableRow() != null && getIndex() >= 0 && getIndex() < getTableView().getItems().size()) {

                                T item = getTableView().getItems().get(getIndex());
                                boolean confirmed;
                                if(item instanceof Electronics) {
                                    confirmed = confirmDeleteProduct((Electronics)item);
                                } else {
                                    confirmed = Order.confirmation("Delete Order", "Delete Pending Order" , "Are you sure you want to deleter this order?");
                                }
                                if(confirmed) {
                                    cols.getItems().remove(item);
                                    updateTotals(item);
                                    cols.refresh();
                                }
                            }
                        });
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);

                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(button);
                        }
                    }
                };
            }
        });
    }

    private <T>void updateTotals(T item) {
        if(item instanceof Order){
            Order.getOrders().remove(item);
            ArrayList<String> orderData = new ArrayList<>();

            for(Order order: Order.getOrders()){
                String data = String.format("%d#%s#%s#%d#%d#%.2f#%s#%s#%s\n",
                        order.getOrderCounter(), order.getUserName(), order.getPhoneNum(), order.getUserBlock(), order.getUserDorm(),
                        order.getTotalPrice(), order.getOrderProductId(), order.getOrderProductQty(),
                        order.getDate().toString());
                orderData.add(data);
            }
            ((Order) item).writeToFile("", true);

            for(String s: orderData) {
                ((Order) item).writeToFile(s, false);
            }

            totalOrders.setText("" + Order.getOrders().size());
            ((Order) item).setOrderCounter(((Order) item).getOrderCounter() - 1);
        } else {
            Electronics e = (Electronics) item;
            Electronics.getElectronics().remove(e);

            ArrayList<String> productData = new ArrayList<>();

            for(Electronics electronics : Electronics.getElectronics()) {
                String data = String.format("%d,%s,%s,%.2f,%d,%s,%s,%s,%s\n",
                        electronics.getId(), electronics.getName(), electronics.getModel(),
                        electronics.getPrice(), electronics.getQuantity(), electronics.getImg(),
                        electronics.getStorage(), electronics.getBattery(), electronics.getStatus());
                productData.add(data);
            }

            Electronics.writeProducts("", true);
            for(String s : productData) {
                Electronics.writeProducts(s, false);
            }
            totalPros.setText("" + Electronics.getElectronics().size());
        }
    }

    private boolean confirmDeleteProduct(Electronics product) {
        Alert alert = getAlert(product);

        ButtonType deleteButton = new ButtonType("Delete", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

        alert.getButtonTypes().setAll(deleteButton, cancelButton);

        DialogPane dialogPane = alert.getDialogPane();
        Node deleteButtonNode = dialogPane.lookupButton(deleteButton);
        deleteButtonNode.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == deleteButton;
    }

    private static Alert getAlert(Electronics product) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Delete Product");
        alert.setHeaderText("Delete " + product.getName() + "?");
        String message = String.format(
                """
                        Product: %s
                        Model: %s
                        Price: ETB %,.0f
                        Quantity: %d units
                        Are you sure you want to delete this product?
                        This action cannot be undone!
                """,
                product.getName(),
                product.getModel(),
                product.getPrice(),
                product.getQuantity()
        );

        alert.setContentText(message);
        return alert;
    }
}