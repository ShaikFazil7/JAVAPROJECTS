package model;

public class StoreEmployee extends User {
    public StoreEmployee(int userId, String name) { super(userId, name); }

    @Override
    public void displayRole() {
        System.out.println("Logged in as Store Employee: " + getName());
    }

    @Override
    public boolean canDelete() { return false; }

    @Override
    public boolean canViewReports() { return false; }
}
