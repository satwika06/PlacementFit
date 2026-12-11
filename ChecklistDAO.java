import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ChecklistDAO {

    // Called right after an application is saved - takes its missing skills
    // and inserts one row per skill into prep_checklist, linked by application_id
    public void createChecklistItems(int applicationId, Set<String> missingSkills) {
        String sql = "INSERT INTO prep_checklist (application_id, skill_name, is_prepped) VALUES (?, ?, FALSE)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (String skill : missingSkills) {
                stmt.setInt(1, applicationId);
                stmt.setString(2, skill);
                stmt.addBatch(); // batch = send all inserts together, more efficient than one-by-one
            }
            stmt.executeBatch();

        } catch (SQLException e) {
            System.out.println("Failed to create checklist items: " + e.getMessage());
        }
    }

    // Get all checklist items for one specific application (by company)
    public List<String> getChecklistForApplication(int applicationId) {
        List<String> items = new ArrayList<>();
        String sql = "SELECT id, skill_name, is_prepped FROM prep_checklist WHERE application_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, applicationId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String status = rs.getBoolean("is_prepped") ? "[DONE]" : "[PENDING]";
                items.add(rs.getInt("id") + ". " + status + " " + rs.getString("skill_name"));
            }

        } catch (SQLException e) {
            System.out.println("Failed to load checklist: " + e.getMessage());
        }
        return items;
    }

    // Mark a specific checklist item as prepped, by its own id
    public void markAsPrepped(int checklistItemId) {
        String sql = "UPDATE prep_checklist SET is_prepped = TRUE WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, checklistItemId);
            int rowsUpdated = stmt.executeUpdate();

            if (rowsUpdated > 0) {
                System.out.println("Marked as prepped!");
            } else {
                System.out.println("No checklist item found with that id.");
            }

        } catch (SQLException e) {
            System.out.println("Failed to update checklist: " + e.getMessage());
        }
    }
}
