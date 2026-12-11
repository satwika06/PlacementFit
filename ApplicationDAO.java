import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ApplicationDAO {

    // Save a new application to the database, and return the generated id
    // (returns -1 if the save failed, so the caller can check before using it)
    public int save(Application app) {
        String sql = "INSERT INTO applications (company_name, role, jd_text, resume_version, stage, matched_skills, missing_skills) VALUES (?, ?, ?, ?, ?, ?, ?)";

        // Statement.RETURN_GENERATED_KEYS tells JDBC: after this insert, let me read back the auto-increment id
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, app.getCompanyName());
            stmt.setString(2, app.getRole());
            stmt.setString(3, app.getJdText());
            stmt.setString(4, app.getResumeVersion());
            stmt.setString(5, app.getStage());
            stmt.setString(6, setToString(app.getMatchedSkills()));
            stmt.setString(7, setToString(app.getMissingSkills()));

            stmt.executeUpdate();
            System.out.println("Saved application for " + app.getCompanyName());

            ResultSet generatedKeys = stmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                return generatedKeys.getInt(1); // this is the new application's id
            }
            return -1;

        } catch (SQLException e) {
            // Real interview-answer-worthy handling: don't just crash, tell the user what went wrong
            System.out.println("Failed to save application: " + e.getMessage());
            return -1;
        }
    }

    // Load all applications, sorted by most recent first
    public List<Application> getAll() {
        List<Application> applications = new ArrayList<>();
        String sql = "SELECT * FROM applications ORDER BY created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Application app = new Application(
                    rs.getInt("id"),
                    rs.getString("company_name"),
                    rs.getString("role"),
                    rs.getString("jd_text"),
                    rs.getString("resume_version"),
                    rs.getString("stage")
                );
                applications.add(app);
            }

        } catch (SQLException e) {
            System.out.println("Failed to load applications: " + e.getMessage());
        }
        return applications;
    }

    // Delete an application (its checklist items get deleted automatically via ON DELETE CASCADE)
    public boolean delete(int applicationId) {
        String sql = "DELETE FROM applications WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, applicationId);
            int rowsDeleted = stmt.executeUpdate();
            return rowsDeleted > 0;

        } catch (SQLException e) {
            System.out.println("Failed to delete application: " + e.getMessage());
            return false;
        }
    }

    // Update just the stage of an existing application (Applied -> OA -> TR -> HR -> Offer/Rejected)
    public boolean updateStage(int applicationId, String newStage) {
        String sql = "UPDATE applications SET stage = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newStage);
            stmt.setInt(2, applicationId);
            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;

        } catch (SQLException e) {
            System.out.println("Failed to update stage: " + e.getMessage());
            return false;
        }
    }

    // Helper: convert a Set<String> like {"java","sql"} into "java, sql" for storage
    private String setToString(Set<String> skills) {
        if (skills == null || skills.isEmpty()) return "";
        return String.join(", ", skills);
    }
}
