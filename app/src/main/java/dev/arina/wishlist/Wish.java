package dev.arina.wishlist;

public class Wish {

    private int id;
    private String name;
    private String description;
    private long price;
    private String imagePath;
    private String occasion;

    public Wish(int id, String name, String description,
                long price, String imagePath, String occasion) {

        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.imagePath = imagePath;
        this.occasion = occasion;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public long getPrice() {
        return price;
    }

    public String getImagePath() {
        return imagePath;
    }

    public String getOccasion() {
        return occasion;
    }
}