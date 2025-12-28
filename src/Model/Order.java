package Model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import java.util.Scanner;

public class Order {
    private String userName;
    private String phoneNum;
    private int userBlock;
    private int userDorm;
    private String orderProductId;
    private String orderProductQty;
    private double totalPrice;
    private LocalDateTime date;
    private int orderCounter;
    public static int orderNum = 1;


    public int getOrderCounter() {
        return orderCounter;
    }
    public String getUserName() {
        return userName;
    }

    public String getPhoneNum() {
        return phoneNum;
    }

    public int getUserBlock() {
        return userBlock;
    }

    public int getUserDorm() {
        return userDorm;
    }

    public String getOrderProductId() {
        return orderProductId;
    }

    public String getOrderProductQty() {
        return orderProductQty;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setOrderCounter(int orderCounter) {
        this.orderCounter = orderCounter;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public void setPhoneNum(String phoneNum) {
        this.phoneNum = phoneNum;
    }

    public void setUserBlock(int userBlock) {
        this.userBlock = userBlock;
    }

    public void setUserDorm(int userDorm) {
        this.userDorm = userDorm;
    }

    public void setOrderProductId(String orderProductId) {
        this.orderProductId = orderProductId;
    }

    public void setOrderProductQty(String orderProductQty) {
        this.orderProductQty = orderProductQty;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    private final static ObservableList<Order> orders = FXCollections.observableArrayList();

    public static ObservableList<Order> getOrders() {
        return orders;
    }

    public static void readOrders(){

        try{
            File myObj = new File("src/Data/orders.txt");
            Scanner scanner = new Scanner(myObj);
            while(scanner.hasNextLine()){

                Order order = new Order();
                String data = scanner.nextLine();
                String[] parts =data.split("#");

                if(parts.length > 0){
                    int no = Integer.parseInt(parts[0].trim());
                    String name = parts[1].trim();
                    String phone = parts[2].trim();
                    int block = Integer.parseInt(parts[3].trim());
                    int dorm = Integer.parseInt(parts[4].trim());
                    double total = Double.parseDouble(parts[5].trim());
                    String orderedItems = parts[6].trim();
                    String orderedQty = parts[7].trim();
                    String dateStr = parts[8].trim();
                    LocalDateTime dateTime = LocalDateTime.parse(dateStr);

                    order.setOrderCounter(no);
                    order.setUserName(name);
                    order.setPhoneNum(phone);
                    order.setUserBlock(block);
                    order.setUserDorm(dorm);
                    order.setOrderProductId(orderedItems);
                    order.setOrderProductQty(orderedQty);
                    order.setTotalPrice(total);
                    order.setUserName(name);
                    order.setDate(dateTime);

                    Order.orders.add(order);
                }
            }
        } catch(IOException ex) {
            System.out.println("Error Message: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    public void writeToFile(String data, boolean delete){

        try{
            FileWriter orderWriter;
            if(delete) {
                try {
                   orderWriter = new FileWriter("src/Data/orders.txt");
                } catch(IOException ex) {
                    ex.printStackTrace();
                }
            }
            orderWriter = new FileWriter("src/Data/orders.txt", true);
            orderWriter.write(data);
            orderWriter.close();
        } catch (IOException ex){
            System.out.println("Error Message: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    public static void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(null);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static boolean confirmation(String title, String header, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);

        Optional<ButtonType> result = alert.showAndWait();

        return result.isPresent() && result.get() == ButtonType.OK;
    }
}