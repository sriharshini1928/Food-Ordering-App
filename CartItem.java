public class CartItem {

    Food food;
    int quantity;

    public CartItem(Food food, int quantity) {
        this.food = food;
        this.quantity = quantity;
    }

    public void displayCartItem() {
        double total = food.price * quantity;

        System.out.println(
                food.id + "\t" +
                food.name + "\t" +
                quantity + "\t" +
                food.price + "\t" +
                total);
    }
}