public class Accused extends PersonInv {

    private String alias;
    private String bailStat;
    private String warrantStat;

    public Accused (String name, int age, String gender, String address, String contactInfo, String alias, String bailStat, String warrantStat) {
        super(name, age, gender, address, contactInfo);
        this.alias = alias;
        this.bailStat = bailStat;
        this.warrantStat = warrantStat;
    }

    public String getAlias() {
        return alias;
    }

    public String getBailStat() {
        return bailStat;
    }

    public String getWarrantStat() {
        return warrantStat;
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }

    public void setBailStat(String bailStat) {
        this.bailStat = bailStat;
    }

    public void setWarrantStat(String warrantStat) {
        this.warrantStat = warrantStat;
    }

    @Override
    public String toString() {
        return "Alias: " + alias + "\nBail Status: " + bailStat + "\nWarrant Status: " + warrantStat;
    }
}
