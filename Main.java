import java.util.ArrayList;
import java.util.Scanner;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        ArrayList<Food> menu = new ArrayList<>();
        ArrayList<CartItem> cart = new ArrayList<>();

        menu.add(new Food(101, "Veg Burger", 120, "Veg"));
        menu.add(new Food(102, "Pizza", 250, "Veg"));
        menu.add(new Food(103, "Chicken Biryani", 220, "Non-Veg"));
        menu.add(new Food(104, "French Fries", 90, "Veg"));
        menu.add(new Food(105, "Coke", 40, "Drink"));
        menu.add(new Food(106, "Paneer Tikka", 180, "Veg"));
        menu.add(new Food(107, "Veg Noodles", 140, "Veg"));
        menu.add(new Food(108, "Chicken Burger", 160, "Non-Veg"));
        menu.add(new Food(109, "Mutton Curry", 290, "Non-Veg"));
        menu.add(new Food(110, "Egg Fried Rice", 130, "Non-Veg"));
        menu.add(new Food(111, "Chicken Wings", 200, "Non-Veg"));
        menu.add(new Food(112, "Veg Momos", 100, "Veg"));
        menu.add(new Food(113, "Masala Dosa", 110, "Veg"));
        menu.add(new Food(114, "Chole Bhature", 140, "Veg"));
        menu.add(new Food(115, "Gulab Jamun", 70, "Veg"));
        menu.add(new Food(116, "Chocolate Brownie", 90, "Veg"));
        menu.add(new Food(117, "Ice Cream Sundae", 120, "Veg"));
        menu.add(new Food(118, "Mango Lassi", 90, "Drink"));
        menu.add(new Food(119, "Cold Coffee", 80, "Drink"));
        menu.add(new Food(120, "Fresh Lime Soda", 60, "Drink"));

        int choice;

        do {

            System.out.println("\n===== FOOD ORDERING SYSTEM =====");
            System.out.println("1. View Food Menu");
            System.out.println("2. Add to Cart");
            System.out.println("3. View Cart");
            System.out.println("4. Remove Item");
            System.out.println("5. Search Food");
            System.out.println("6. Place Order");
            System.out.println("7. Payment");
            System.out.println("8. Order History");
            System.out.println("9. Exit");
            System.out.print("Enter your choice: ");

            choice = sc.nextInt();

            switch (choice) {

                case 1:

                    System.out.println("\n===== FOOD MENU =====");
                    System.out.println("ID\tName\t\t\tPrice\tCategory");

                    for (Food food : menu) {
                        food.displayFood();
                    }

                    break;

                case 2:

                    System.out.print("Enter Food ID: ");
                    int id = sc.nextInt();

                    System.out.print("Enter Quantity: ");
                    int quantity = sc.nextInt();

                    boolean found = false;

                    for (Food food : menu) {

                        if (food.id == id) {

                            cart.add(new CartItem(food, quantity));
                            System.out.println("Item Added Successfully!");
                            found = true;
                            break;
                        }
                    }

                    if (!found) {
                        System.out.println("Invalid Food ID!");
                    }

                    break;

                case 3:

                    System.out.println("\n===== YOUR CART =====");
                    System.out.println("ID\tName\tQty\tPrice\tTotal");

                    if (cart.isEmpty()) {
                        System.out.println("Your cart is empty.");
                    } else {

                        for (CartItem item : cart) {
                            item.displayCartItem();
                        }
                    }

                    break;

                case 4:

                    if (cart.isEmpty()) {
                        System.out.println("Your cart is empty.");
                        break;
                    }

                    System.out.print("Enter Food ID to remove: ");
                    int removeId = sc.nextInt();

                    boolean removed = false;

                    for (int i = 0; i < cart.size(); i++) {

                        if (cart.get(i).food.id == removeId) {

                            cart.remove(i);
                            removed = true;
                            System.out.println("Item Removed Successfully!");
                            break;
                        }
                    }

                    if (!removed) {
                        System.out.println("Food ID not found in cart.");
                    }

                    break;

                case 5:

                  System.out.print("Enter Food ID to Search: ");
                  int searchId = sc.nextInt();
                   boolean searchFound = false;
                    for (Food food : menu) {
                         if (food.id == searchId) {
                            System.out.println("\n===== FOOD DETAILS =====");
                            System.out.println("ID       : " + food.id);
                            System.out.println("Name     : " + food.name);
                            System.out.println("Price    : Rs." + food.price);
                          System.out.println("Category : " + food.category);
                           searchFound = true;
                            break;
                        }
                     }
                     if (!searchFound) {
                  System.out.println("Food ID Not Found!");
                 }
                   break;

                case 6:

                    if (cart.isEmpty()) {
                        System.out.println("Your cart is empty.");
                        break;
                    }

                    double totalBill = 0;
                    LocalDateTime now = LocalDateTime.now();
                    DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

                     System.out.println("\n========== BILL ==========");
                     System.out.println("Date : " + dtf.format(now));
                     System.out.println("Food\t\tQty\tPrice\tTotal");

                    for (CartItem item : cart) {

                        double total = item.food.price * item.quantity;

                        System.out.println(item.food.name + "\t"
                                + item.quantity + "\t"
                                + item.food.price + "\t"
                                + total);

                        totalBill += total;
                    }

                     double gst = totalBill * 0.05;
                    double grandTotal = totalBill + gst;
                    System.out.println("----------------------------");
                    System.out.println("Subtotal     : Rs." + totalBill);
                    System.out.println("GST (5%)     : Rs." + gst);
                    System.out.println("----------------------------");
                    System.out.println("Grand Total  : Rs." + grandTotal);
                    System.out.println("Thank You! Visit Again.");

                    break;

                case 7:
                    if (cart.isEmpty()) {
                   System.out.println("Your cart is empty. Please add items first.");
                 break;
                  }
                  System.out.println("\n===== PAYMENT =====");
                  System.out.println("1. Cash");
                  System.out.println("2. UPI");
                  System.out.println("3. Card");
                  System.out.print("Choose Payment Method: ");
                 int payment = sc.nextInt();
                 switch (payment) {
                     case 1:
                          System.out.println("Payment Successful using Cash.");
                          cart.clear();
                          break;

                      case 2:
                        System.out.println("Payment Successful using UPI.");
                        cart.clear();
                        break;

                        case 3:
                          System.out.println("Payment Successful using Card.");
                          cart.clear();
                           break;

                       default:
                         System.out.println("Invalid Payment Method.");
           }
          break;

                case 8:
                      try {
                         FileWriter writer = new FileWriter("OrderHistory.txt", true);
                         writer.write("----- Order -----\n");
                         for (CartItem item : cart) {

            writer.write(item.food.name + "  Qty: "
                    + item.quantity + "  Price: Rs."
                    + item.food.price + "\n");
        }
         writer.write("-------------------------\n\n");
          writer.close();
          System.out.println("Order History Saved Successfully!");

        } catch (IOException e) {
            System.out.println("Error Saving Order.");
        }

         break;

                case 9:

                    System.out.println("Thank You! Visit Again.");

                    break;

                default:

                    System.out.println("Invalid Choice!");
            }

        } while (choice != 9);

        sc.close();
    }
}