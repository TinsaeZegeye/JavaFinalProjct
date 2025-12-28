package Model;

import Controller.ItemController;
import Controller.MarketController;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.TilePane;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

public class Electronics {

    private String name;
    private double price;
    private int quantity;
    private String model;
    private String storage;
    private String battery;
    private String status;
    private String img;
    private int id;
    private int cartQty;


    public int getId() {
        return id;
    }

    public void setId(int id){
        this.id = id;
    }

    public int getCartQty(){
        return cartQty;
    }

    public void setCartQty(int cartQty) {
        this.cartQty = cartQty;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity){
        this.quantity = quantity;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getStorage() {
        return storage;
    }

    public void setStorage(String storage) {
        this.storage = storage;
    }

    public String getBattery() {
        return battery;
    }

    public void setBattery(String battery) {
        this.battery = battery;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getImg(){
        return img;
    }

    public void setImg(String img) {
        this.img = img;
    }

    public static void writeProducts(String data, boolean delete){
        try{
            FileWriter productWriter;
            if(delete) {
                try {
                    productWriter = new  FileWriter("src/Data/products.txt");
                } catch (IOException ex) {

                    ex.printStackTrace();
                }

            }
            productWriter = new  FileWriter("src/Data/products.txt", true);

            productWriter.write(data);
            productWriter.close();

        } catch (IOException ex){
            System.out.println("Error Message: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    public static void readProducts() {
        try {

            File myObj = new File("src/Data/products.txt");
            Scanner scanner = new Scanner(myObj);

            while (scanner.hasNextLine()) {

                Electronics e = new Electronics();
                String data = scanner.nextLine();
                String[] parts = data.split(",");

                if(parts.length > 0){
                    int id = Integer.parseInt(parts[0].trim());
                    String name = parts[1].trim();
                    String model = parts[2].trim();
                    double price = Double.parseDouble(parts[3].trim());
                    int quantity = Integer.parseInt(parts[4].trim());
                    String imgSrc = parts[5].trim();
                    String storage = parts[6].trim();
                    String battery = parts[7].trim();
                    String status = parts[8].trim();

                    e.setId(id);
                    e.setName(name);
                    e.setModel(model);
                    e.setPrice(price);
                    e.setQuantity(quantity);
                    e.setImg(imgSrc);
                    e.setStorage(storage);
                    e.setBattery(battery);
                    e.setStatus(status);

                    Electronics.getElectronics().add(e);
                }
            }
        } catch(IOException ex) {
            System.out.println("Error Message: " + ex.getMessage());
        }
    }

    private static final ObservableList<Electronics> electronics = FXCollections.observableArrayList();
    public static ObservableList<Electronics> getElectronics() {
        return electronics;
    }

    private static final ObservableList<Electronics> shoppingCart = FXCollections.observableArrayList();
    public static ObservableList<Electronics> getItems(){
        return shoppingCart;
    }

    private static final ObservableList<Electronics> searchedElectronics = FXCollections.observableArrayList();
    public static ObservableList<Electronics> getSearchedElectronics() {
        return searchedElectronics;
    }

    public static boolean searchElectronics(String search) {
        searchedElectronics.clear();
        for(Electronics e : Electronics.getElectronics()){
            boolean contains = e.getName().toLowerCase().trim().contains(search.toLowerCase()) || e.getModel().toLowerCase().trim().contains(search.toLowerCase());

            if(contains){
                searchedElectronics.add(e);
            }
        }
        if(searchedElectronics.isEmpty()) {
            Order.showAlert(search + " Product is not found!!");

            return false;
        }
        return true;
    }

    public void loadProducts(ObservableList<Electronics> electronics, TilePane container, MarketController load){
        try {
            int i = 0;
            for (Electronics e : electronics) {

                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("/View/items.fxml")
                );

                Parent pane = loader.load();
                pane.setOnMouseClicked(event -> {
                    load.setChosenItem(e);
                });

                if(i == 0) {
                    load.setChosenItem(e);
                }

                if (e.getQuantity() == 0) {
                    pane.getStyleClass().add("out-of-stock");
                }

                ItemController controller = loader.getController();
                controller.setData(e);

                container.getChildren().add(pane);
                i++;
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public static void  updateProduct(ObservableList<Electronics> electronics) {

    }
}