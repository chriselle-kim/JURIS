public abstract class User {
    String id;
    String username;
    String password;
    String role;       
    String isActive;

    public User(String id, String username, String password, String role, String isActive) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.isActive = isActive;
    }

    public String getId(){
        return id;
    }

    public String getUsername(){
        return username;
    }

    public String getpassword(){
        return password;
    }

    public String getrole(){
        return role;
    }

    public String getIsActive(){
        return isActive;
    }

    public void setID (String id){
        this.id = id;
    }

    public void setUsername(String username){
        this.username = username;
    }

    public void setPassword(String password){
        this.password = password;
    }

    public void setRole(String role){
        this.role = role;
    }

    public boolean isAdmin() {
        return "Admin".equals(getrole());
    }

    public boolean isStaff(){
        return "Staff".equals(getrole());
    }

    public boolean isProsecutor(){
        return "Prosecutor".equals(getrole());
    }

    public boolean canManageCases(){
        return isAdmin() || isStaff();
    }

    public boolean canManageUsers(){ 
        return isAdmin();
    }

    public boolean canViewReports() {
        return isAdmin() || isStaff();
    }

    public abstract void RoleDashb();

    @Override
    public String toString() {
        return ("ID: " + id + " | Username: " + username + " | Role: " + role + " | " + isActive);
    }
}