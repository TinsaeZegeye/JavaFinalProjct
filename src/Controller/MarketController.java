package Controller;

import Model.Electronics;
import Model.NavigationUtil;
import Model.Order;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.TilePane;

import java.net.URL;
import java.util.ResourceBundle;

public class MarketController implements Initializable {

    @FXML
    private Label deviceBattery;

    @FXML
    private Label deviceModel;

    @FXML
    private Label deviceName;

    @FXML
    private Label devicePrice;

    @FXML
    private Label deviceQuantity;

    @FXML
    private Label deviceStatus;

    @FXML
    private Label deviceStorage;

    @FXML
    private TilePane grid;

    @FXML
    private ImageView img;

    @FXML
    private Button addToCartBtn;

    @FXML
    public Label itemNum;

    @FXML
    public HBox cart;

    @FXML
    private Button search;

    @FXML
    private TextField searchField;

    @FXML
    private Button resetButton;

    @FXML
    private FontAwesomeIconView backToHome;

    Image image;
    Electronics electronics = new Electronics();
    boolean isSearchMode;


    public void setChosenItem(Electronics e) {
        deviceName.setText(e.getName());
        devicePrice.setText("ETB " +e.getPrice());
        deviceQuantity.setText("" + e.getQuantity());
        deviceBattery.setText(e.getBattery());
        deviceModel.setText(e.getModel());
        deviceStatus.setText(e.getStatus());
        deviceStorage.setText(e.getStorage());

        image = new Image(String.valueOf(getClass().getResource(e.getImg())));
        img.setImage(image);

        addToCartBtn.setDisable(e.getQuantity() == 0);
        addToCartBtn.setOnAction(event-> addToCart(e));
    }

    private void addToCart(Electronics e) {

        if(e.getQuantity() == 0) return;
        boolean exists = Electronics.getItems()
                .stream().anyMatch(a -> a.getId() == e.getId() );

        if(!exists) {
            Electronics.getItems().add(e);
            e.setQuantity(e.getQuantity() - 1);
            deviceQuantity.setText("" + e.getQuantity());
            e.setCartQty(1);

            addToCartBtn.setDisable(e.getQuantity() == 0);
        }

        itemNum.setText(Electronics.getItems().isEmpty() ? "" : "" + Electronics.getItems().size());
        System.out.println(Electronics.getItems());
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        loadAllProducts();

        search.setOnAction(e->{
            handleSearch();
        });

        resetButton.setOnAction(e->{
            if(isSearchMode) {
                resetToAllProduct();
            } else {
                searchField.clear();
            }
        });

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            boolean isEmpty = newValue.trim().isEmpty();
            search.setDisable(isEmpty);
            resetButton.setDisable(isEmpty);

            if (isEmpty && isSearchMode) {
                resetToAllProduct();
            }
        });

        search.setDisable(searchField.getText().trim().isEmpty());

        cart.setOnMouseClicked(event-> {
            NavigationUtil.navigateTo("cart.fxml", cart, "Your Cart");
        });

        backToHome.setOnMouseClicked(event->{
            boolean confirm = Order.confirmation("Exit","Exit AASTU Marketplace","Do you want to exit? \nYour selected items will be removed!");
            if(confirm) {
                Electronics.getItems().clear();
                NavigationUtil.navigateTo("welcome.fxml", cart, "Welcome page");
            }
        });
    }

    private void loadAllProducts() {

        for(Electronics e : Electronics.getElectronics()){
            e.setQuantity(e.getQuantity() - e.getCartQty());
        }
        grid.getChildren().clear();
        Electronics.getElectronics().clear();
        Electronics.readProducts();

        electronics.loadProducts(Electronics.getElectronics(), grid, this);
        isSearchMode = false;
        resetButton.setDisable(searchField.getText().isEmpty());
    }

    private void handleSearch() {
        String searchProduct = searchField.getText().trim();
        if(searchProduct.isEmpty()) {
            System.out.println("Search query is empty, returning");
            return;
        }
        boolean searchResult = Electronics.searchElectronics(searchProduct);
        if(!searchResult) {
            System.out.println("Search returned false, returning");
            return;
        }

        grid.getChildren().clear();
        electronics.loadProducts(Electronics.getSearchedElectronics(), grid, this);
        isSearchMode = true;
        resetButton.setDisable(false);
    }

    private void resetToAllProduct() {
        searchField.clear();
        loadAllProducts();
    }
}