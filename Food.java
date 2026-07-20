public class Food {

    int id;
    String name;
    double price;
    String category;

    public Food(int id, String name, double price, String category) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.category = category;
    }

    public void displayFood() {
        System.out.println(id + "\t" + name + "\t₹" + price + "\t" + category);
    }
}