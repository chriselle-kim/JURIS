public class Prosecutor extends User {

    public Prosecutor(int id, String username, String password, String role) {
        super(id, username, password, role);
    }

    public Prosecutor(int id, String username, String password, String role, String isActive) {
        super(id, username, password, role, isActive);
    }

    @Override
    public void RoleDashb() {
        System.out.println("  [Prosecutor] Access limited to assigned cases only.");
    }
}