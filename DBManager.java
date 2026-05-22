import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DBManager {

    public boolean addUser(String username, String password, String role) {
        String query = "INSERT INTO login (username, password, role) VALUES (?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
            PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, role);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) { // meaning may duplicate entry 
                System.out.println("Username already exists.");
            } else {
                System.out.println("Failed to add user.");
                e.printStackTrace();
            }
            return false;
        }
    }

    public void displayUsers() {
        String query = "SELECT username, role FROM login WHERE isActive = 'Active'";
        try (Connection connection = DBConnection.getConnection();
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(query)) {
                int ctr = 0
                while (rs.next()) {
                    String username = rs.getString("username");
                    String role = rs.getString("role");
                    System.out.println("Username: " + username + " | Role: " + role);
                    ctr ++;
                }
                if (ctr == 0) {
                    System.out.println("No users found.");
                }
            } catch (SQLException e) {
                System.out.println("Failed to retrieve users.");
                e.printStackTrace();
            }
    }

    //new methods below, boi, cos nathink ko if delete lang, madula ang records ka prosecs magdelete which is nd gro dapat
    // may activate and deactivate d na methods dason, pero wala pa naerror trap na d pwede ma activate ang active na nga daan, and same sa deact
    // tas i dont know pa id need naton mag add nethods na para magview all and view active ppls lang, 
    // but sa ngayon view all na di, naka indicate lang if active or nd

    public List<String> getUsers() {
        List<String> users = new ArrayList<>();
        String query = "SELECT username, role, isActive FROM login";
        try (Connection connection = DBConnection.getConnection();
            PreparedStatement pstmt = connection.prepareStatement(query);
            ResultSet rs = pstmt.executeQuery(query)) {
                while (rs.next()) {
                    String username = rs.getString("username");
                    String role = rs.getString("role");
                    String isAvtive = rs.getString("isActive");
                    users.add("Username: " + username + " | Role: " + role + " | " + isActive);
                }
            } catch (SQLException e) {
                System.out.println("Failed to retrieve users.");
                e.printStackTrace();
            }
        return users;
    }

    public List<String> getProsecs() {
        List<String> prosecs = new ArrayList<>();
        String query = "SELECT username, isActive FROM login WHERE role = 'Prosecutor'";
        try (Connection connection = DBConnection.getConnection();
            PreparedStatement pstmt = connection.prepareStatement(query);
            ResultSet rs = pstmt.executeQuery(query)) {
                while (rs.next()) {
                    String username = rs.getString("username");
                    String isActive = rs.getString("isActive");
                    prosecs.add("Username: " + username + " | " + isActive);
                }
            } catch (SQLException e) {
                System.out.println("Failed to retrieve prosecutors.");
                e.printStackTrace();
            }
        return prosecs;
    }

    public boolean deleteUser(String username) {
        String query = "DELETE FROM login WHERE username = ?";
        try (Connection connection = DBConnection.getConnection();
            PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, username);
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("User deleted successfully.");
                return true;
            } else {
                System.out.println("User not found.");
                return false;
            }
        } catch (SQLException e) {
            System.out.println("Failed to delete user.");
            e.printStackTrace();
            return false;
        }
    }

    public boolean deactivateUser(String username) {
        String query = "UPDATE login SET isActive = 'Inactive' WHERE username = ?";
        try (Connection connection = DBConnection.getConnection();
            PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, username);
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("User deactivated successfully.");
                return true;
            } else {
                System.out.println("User not found.");
                return false;
            }
        } catch (SQLException e) {
            System.out.println("Failed to deactivate user.");
            e.printStackTrace();
            return false;
        }
    }

    public boolean activateUser(String username) {
        String query = "UPDATE login SET isActive = 'Active' WHERE username = ?";
        try (Connection connection = DBConnection.getConnection();
            PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, username);
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("User activated successfully.");
                return true;
            } else {
                System.out.println("User not found.");
                return false;
            }
        } catch (SQLException e) {
            System.out.println("Failed to activate user.");
            e.printStackTrace();
            return false;
        }
    }

    public boolean updatePassword(String username, String newPassword) {
        String query = "UPDATE login SET password = ? WHERE username = ?";
        try (Connection connection = DBConnection.getConnection();
            PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, newPassword);
            pstmt.setString(2, username);
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Password updated successfully.");
                return true;
            } else {
                System.out.println("User not found.");
                return false;
            }
        } catch (SQLException e) {
            System.out.println("Failed to update password.");
            e.printStackTrace();
            return false;
        }
    }

    public User validateUser (String username, String password) {
        String query = "SELECT username, role FROM login WHERE username = ? AND password = ? AND isActive = 'Active'";
        try (Connection connection = DBConnection.getConnection();
            PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String role = rs.getString("role");
                    
                    if (role.equalsIgnoreCase("Admin")) { //here
                        return new Admin(username, password, role);
                    } else if (role.equalsIgnoreCase("Prosecutor")) {
                        return new Prosecutor(username, password, role);
                    } else if (role.equalsIgnoreCase("Staff")) {
                        return new Staff(username, password, role);
                    } else {
                        System.out.println("Unknown role for user: " + username);
                        return null; // Invalid role
                    }
                } else {
                    return null; // meaning iz invalid ang credentialzz or user iz inactive
                }
            }
        } catch (SQLException e) {
            System.out.println("Failed to validate user.");
            e.printStackTrace();
            return null;
        }
    }

    public boolean addCase(String caseID, String caseType, String caseNature, String caseStatus, String accused, String complainant, String prosecutor, String judge, String filedDate, String hearingDate, String witness, String evidence, String branch, String verdict, String caseDesc) {
        String query = "INSERT INTO cases (caseID, caseType, caseNature, caseStatus, accused, complainant, prosecutor, judge, filedDate, hearingDate, witness, evidence, branch, verdict, caseDesc) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(query)) {

            pstmt.setString(1, caseID);
            pstmt.setString(2, caseType);
            pstmt.setString(3, caseNature);
            pstmt.setString(4, caseStatus);
            pstmt.setString(5, accused);
            pstmt.setString(6, complainant);
            pstmt.setString(7, prosecutor);
            pstmt.setString(8, judge);
            pstmt.setString(9, filedDate);
            pstmt.setString(10, hearingDate);
            pstmt.setString(11, witness);
            pstmt.setString(12, evidence);
            pstmt.setString(13, branch);
            pstmt.setString(14, verdict);
            pstmt.setString(15, caseDesc);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Case " + caseID + " added successfully.");
                return true;
            } else {
                System.out.println("Failed to add case.");
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Failed to add case.");
            e.printStackTrace();
            return false;
        }
    }

    public List<CaseRec> getAllCases(){
        return queryCases("SELECT * FROM cases ORDER BY filedDate DESC");
    }

    public List<CaseRec> getActiveCases(){
        return queryCases("SELECT * FROM cases WHERE caseStatus = 'Active' ORDER BY filedDate DESC");
    }

    public List <CaseRec> getProsecCases(String prosecutor){
        return queryCases("SELECT * FROM cases WHERE prosecutor = ? ORDER BY filedDate DESC", prosecutor);
    }

    public List <CaseRec> getActiveProsecCases(String prosecutor){
        return queryCases("SELECT * FROM cases WHERE prosecutor = ? AND caseStatus = 'Active' ORDER BY filedDate DESC", prosecutor);
    }

    //tas here boi, amo ni siya ang mention k simo last time nga isahon bala ang methods tas
    //lain2 lang sila execution para nd damo nga sulit2
    // like sa search to bala, dba damo2 ta methodss tas sulit2 lng mn ang code
    //gintry ko isahon langzzz
    //gin searchszz ko lang ni sa hahaha kung pano
    // bale may one method lng gd ta ya nga daw ka complicated 
    // tas ang diff srch and updt methods ta iz icall lang sa

    public List<CaseRec> srchCase ( String field, String keyword){
        String query = "SELECT * FROM cases WHERE " + field + " LIKE ? ORDER BY filedDate DESC";
        return queryCases(query, "%" + keyword + "%");
    }

    public List<CaseRec> srchCaseExact (String field, String keyword){
        String query = "SELECT * FROM cases WHERE " + field + " = ? ORDER BY filedDate DESC";
        return queryCases(query, keyword);
    }

    public CaseRec srchCaseID(String caseID) {
        String query = "SELECT * FROM cases WHERE caseID = ?";
        List<CaseRec> cases = queryCases(query, caseID);
        return cases.isEmpty() ? null : cases.get(0);
    }

    private boolean updt (String caseID, String field, String newVal){
        String query = "UPDATE cases SET " + field + " = ? WHERE caseID = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, newVal);
            pstmt.setString(2, caseID);
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Case " + caseID + " updated successfully.");
                return true;
            } else {
                System.out.println("Case not found.");
                return false;
            }
        } catch (SQLException e) {
            System.out.println("Failed to update case.");
            e.printStackTrace();
            return false;
        }
    }

    public boolean updtProsec (String caseID, String newProsec){
        return updt(caseID, "prosecutor", newProsec);
    }

    public boolean updtStatus (String caseID, String newStatus){
        return updt(caseID, "caseStatus", newStatus);
    }

    public boolean updtHearingDate (String caseID, String newHearing){
        return updt(caseID, "hearingDate", newHearing);
    }

    public boolean updtVerdict (String caseID, String newVerdict){
        return updt(caseID, "verdict", newVerdict);
    }

    public boolean updtCaseDesc (String caseID, String newDesc){
        return updt(caseID, "caseDesc", newDesc);
    }

    public boolean updtBranch (String caseID, String newBranch){
        return updt(caseID, "branch", newBranch);
    }

    public boolean updtJudge (String caseID, String newJudge){
        return updt(caseID, "judge", newJudge);
    }

    public boolean updtWitness (String caseID, String newWitness){
        return updt(caseID, "witness", newWitness);
    }

    public boolean updtEvidence (String caseID, String newEvidence){
        return updt(caseID, "evidence", newEvidence);
    }


    // theze here boi for stats na d basically, macount2 lang man
    public int[] getCaseStats(){
        int[] stats = new int[4]; // [total, active, resolved, dismissed]
        String query = "SELECT caseStatus, COUNT(*) AS count FROM cases GROUP BY caseStatus";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                String status = rs.getString("caseStatus");
                int count = rs.getInt("count");
                stats[0] += count; // total
                switch (status) {
                    case "Active":
                        stats[1] += count;
                        break;
                    case "Resolved":
                        stats[2] += count;
                        break;
                    case "Dismissed":
                        stats[3] += count;
                        break;
                }
            }
        } catch (SQLException e) {
            System.out.println("Failed to retrieve case statistics.");
            e.printStackTrace();
        }
        return stats;
    }

    public int[] getProsecStats(String prosecutor){
        int[] stats = new int[4]; 
        String query = "SELECT caseStatus, COUNT(*) AS count FROM cases WHERE prosecutor = ? GROUP BY caseStatus";
        try (Connection connection = DBConnection.getConnection();
            PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, prosecutor);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String status = rs.getString("caseStatus");
                    int count = rs.getInt("count");
                    stats[0] += count; // total
                    switch (status) {
                        case "Active":
                            stats[1] += count;
                            break;
                        case "Resolved":
                            stats[2] += count;
                            break;
                        case "Dismissed":
                            stats[3] += count;
                            break;
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Failed to retrieve prosecutor's case statistics.");
            e.printStackTrace();
        }
        return stats;
    }


    // WORK IN PROG BELOWZZ

    public int getProsecCount() {
        try (Connection connection = DatabaseConfig.getConnection();
            PreparedStatement pstmnt = connection.prepareStatement("SELECT COUNT(*) FROM login WHERE role='Prosecutor' AND isActive='Active'");
            ResultSet rs = pstmnt.executeQuery()) {

            if (rs.next()){
                return rs.getInt(1); // thhe 1 is the column index ni count result, since first and only column lang sha in the result set
            }

        } catch (SQLException e) {
            System.err.println("[DB] getProsecutorCount: " + e.getMessage());
        }
        return 0;
    }

    //worload chart, prosec n active cases
    public List<String[]> getProsecWorkload() {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT Prosecutor, COUNT(*) as cnt FROM cases WHERE caseStatus = 'Active' AND (Prosecutor IS NOT NULL AND Prosecutor != '') GROUP BY Prosecutor ORDER BY cnt DESC";
        try (Connection connection = DatabaseConfig.getConnection();
            PreparedStatement pstmt = connection.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery()) {
            while (rs.next())
                list.add(new String[]{rs.getString("Prosecutor"), String.valueOf(rs.getInt("cnt"))});
        } catch (SQLException e) {
            System.err.println("[DB] getProsecutorWorkload: " + e.getMessage());
        }
        return list;
    }

    // count k case typezz
    public List<String[]> getCasesByType() {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT caseType, COUNT(*) as cnt FROM cases GROUP BY caseType ORDER BY cnt DESC";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next())
                list.add(new String[]{rs.getString("caseType"), String.valueOf(rs.getInt("cnt"))});
        } catch (SQLException e) {
            System.err.println("[DB] getCasesByType: " + e.getMessage());
        }
        return list;
    }

    //sa schedzzz

    public boolean addSched(String caseID, String datetime) {
        String sql = "INSERT INTO schedules (caseID, datetime) VALUES(?,?)";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1,caseID);
            pstmt.setString(2,datetime);
            boolean donezz = pstmt.executeUpdate() > 0;
            System.out.println(donezz ? "Schedule added successfully." : "Failed to add schedule.");
            return donezz;
        } catch (SQLException e) {
            System.err.println("[DB] addSchedule: " + e.getMessage());
        }
        return false;
    }

    public boolean resched(int scheduleId, String newDatetime, String reason) {
        String sql = "UPDATE schedules SET ReSched=?, reason=? WHERE id=?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1,newDatetime); pstmt.setString(2,reason); pstmt.setInt(3,scheduleId);
            boolean donezz = pstmt.executeUpdate() > 0;
            System.out.println(donezz ? "Rescheduled successfully." : "Schedule not found.");
            return donezz;
        } catch (SQLException e) {
            System.err.println("[DB] reschedule: " + e.getMessage());
        }
        return false;
    }

    public List<Schedules> srchSched(String caseID) {
        List<Schedules> list = new ArrayList<>();
        String sql = "SELECT * FROM schedules WHERE caseID=? ORDER BY datetime";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, caseID);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Schedules s = new Schedules(rs.getString("datetime"),
                                            rs.getString("caseID"),
                                            rs.getString("ReSched"),
                                            rs.getString("reason"),
                                            rs.getString("hsID"));
                s.setHSId(rs.getInt("id"));
                list.add(s);
            }
        } catch (SQLException e) {
            System.err.println("[DB] srchSched: " + e.getMessage());
        }
        return list;
    }

    public List<Schedules> getScheds() {
        List<Schedules> list = new ArrayList<>();
        String sql = "SELECT * FROM schedules WHERE datetime >= NOW() ORDER BY datetime ASC LIMIT 50";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Schedules s = new Schedules(rs.getString("datetime"),
                    rs.getString("caseID"), rs.getString("ReSched"),
                    rs.getString("reason"), rs.getString("hsID"));
                s.setHSId(rs.getInt("id"));
                list.add(s);
            }
        } catch (SQLException e) {
            System.err.println("[DB] getUpcomingSchedules: " + e.getMessage());
        }
        return list;
    }

    // All schedzz within a date range for calendarzz if magawa eh hahaha
    public List<Schedules> getSchedulesForMonth(String yearMonth) {
        List<Schedules> list = new ArrayList<>();
        String sql = "SELECT * FROM schedules WHERE DATE_FORMAT(datetime,'%Y-%m')=? ORDER BY datetime";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, yearMonth);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Schedules s = new Schedules(rs.getString("datetime"),
                    rs.getString("caseID"), rs.getString("ReSched"),
                    rs.getString("reason"), rs.getString("hsID"));
                s.setHSId(rs.getInt("id"));
                list.add(s);
            }
        } catch (SQLException e) {
            System.err.println("[DB] getSchedulesForMonth: " + e.getMessage());
        }
        return list;
    }

    private List<CaseRec> queryCases(String sql, String param) { 
        List<CaseRec> list = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            if (param != null) pstmt.setString(1, param);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) list.add(mapCase(rs));
        } catch (SQLException e) {
            System.err.println("[DB] queryCases: " + e.getMessage());
        }
        return list;
    }

    //for mapping kineme the result zet to a CaseRec obj
    private CaseRec mapCase(ResultSet rs) throws SQLException { 
        CaseRec cr = new CaseRec(
            rs.getString("caseID"),
            rs.getString("caseType"),
            rs.getString("caseNature"),
            rs.getString("Status"),
            rs.getString("Accused"),
            rs.getString("Complainant"),
            rs.getString("Prosecutor"),
            rs.getString("Judge"),
            rs.getString("fileDate"),
            rs.getString("hearingDate")
            rs.getString("Witness"),
            rs.getString("Evidence"),  
        );
        
        try { cr.setUpdatedAt(rs.getString("updated_at")); } catch (Exception ignored) {}
        try { cr.setDbId(rs.getInt("id")); } catch (Exception ignored) {}
        return cr;
    }

    private boolean notBlank(String s) { return s != null && !s.trim().isEmpty(); }
}


// to add tni iz audit logs or daw ka activity logs bala 
        