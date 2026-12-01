package petgame.model;

public class User {
    private String name;
    private Pet currentPet;

    public User(String name) {
        this.name = name;
    }

    public void adoptPet(Pet pet) {
        this.currentPet = pet;
        System.out.println(this.name + " 领养了宠物：" + pet.name);
    }

    public Pet getCurrentPet() {
        return currentPet;
    }
}
