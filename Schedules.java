public class Schedules {
    private String datetime;
    private String caseID;
    private String ReSched;
    private String reason;
    private String hsID;

    public Schedules(String datetime, String caseID, String ReSched, String hsID) {
        this.datetime = datetime;
        this.caseID = caseID;
        this.ReSched = ReSched;
        this.hsID = hsID;
    }

    public Schedules(String datetime, String caseID, String ReSched, String reason, String hsID) {
        this(datetime, caseID, ReSched, hsID);
        this.reason = reason;
    }

    public String getDatetime() {
        return datetime;
    }

    public String getCaseID(){
        return caseID;
    }

    public String getReSched(){
        return ReSched;
    }

    public String getReason(){
        return reason;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public String getHSId() {
        return hsID;
    }

    public void setHSId(int hsID) {
        this.hsID = String.valueOf(hsID);
    }

    public void setDatetime(String datetime){
        this.datetime = datetime;
    }

    public void setCaseID(String caseID){
        this.caseID = caseID;
    }

    public void setReSched(String ReSched){
        this.ReSched = ReSched;
    }

    public void setReason(String reason) {
        this.reason = reason; 
    }

    @Override
    public String toString() {
        return "Case " + caseID + " | Scheduled: " + datetime + (ReSched != null && !ReSched.isEmpty() ? " | Rescheduled: " + ReSched : "");
    }
}