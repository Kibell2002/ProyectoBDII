package model.entity;

public class Employee {

    private String name;
    private String position;
    private String imagePath;

    public Employee(
            String name,
            String position,
            String imagePath
    ) {

        this.name = name;
        this.position = position;
        this.imagePath = imagePath;
    }

    public String getName() {
        return name;
    }

    public String getPosition() {
        return position;
    }

    public String getImagePath() {
        return imagePath;
    }
}