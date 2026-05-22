public class Staff extends User {

    public Staff(int id, String username, String password, String role) {
        super(id, username, password, role);
    }

    public Staff(int id, String username, String password, String role, String isActive) {
        super(id, username, password, role, isActive);
    }

    @Override
    public void RoleDashb() {
        System.out.println("  [Staff] Case management access granted.");
    }
}