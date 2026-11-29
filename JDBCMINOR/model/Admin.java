package model;

public class Admin extends User {
    public Admin(int userId, String name) { super(userId, name); }

    @Override
    public void displayRole() {
        System.out.println("Logged in as Admin: " + getName());
    }

    @Override
    public boolean canDelete() { return true; }

    @Override
    public boolean canViewReports() { return true; }
}
