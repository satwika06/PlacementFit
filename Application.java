import java.util.Set;

public class Application {
    private int id;
    private String companyName;
    private String role;
    private String jdText;
    private String resumeVersion;
    private String stage; // Applied, OA, TR, HR, Offer, Rejected
    private Set<String> matchedSkills;
    private Set<String> missingSkills;

    // Constructor used when creating a NEW application (before saving to DB, so no id yet)
    public Application(String companyName, String role, String jdText, String resumeVersion, String stage) {
        this.companyName = companyName;
        this.role = role;
        this.jdText = jdText;
        this.resumeVersion = resumeVersion;
        this.stage = stage;
    }

    // Constructor used when LOADING an application back from the database (id already exists)
    public Application(int id, String companyName, String role, String jdText, String resumeVersion, String stage) {
        this.id = id;
        this.companyName = companyName;
        this.role = role;
        this.jdText = jdText;
        this.resumeVersion = resumeVersion;
        this.stage = stage;
    }

    // Getters
    public int getId() { return id; }
    public String getCompanyName() { return companyName; }
    public String getRole() { return role; }
    public String getJdText() { return jdText; }
    public String getResumeVersion() { return resumeVersion; }
    public String getStage() { return stage; }
    public Set<String> getMatchedSkills() { return matchedSkills; }
    public Set<String> getMissingSkills() { return missingSkills; }

    // Setters (id set after DB insert, skills set after matching runs)
    public void setId(int id) { this.id = id; }
    public void setStage(String stage) { this.stage = stage; }
    public void setMatchedSkills(Set<String> matchedSkills) { this.matchedSkills = matchedSkills; }
    public void setMissingSkills(Set<String> missingSkills) { this.missingSkills = missingSkills; }

    @Override
    public String toString() {
        return "[" + id + "] " + companyName + " - " + role + " (Stage: " + stage + ")";
    }
}
