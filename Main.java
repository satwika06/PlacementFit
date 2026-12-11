import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class Main {
    private static Scanner scanner = new Scanner(System.in);
    private static ApplicationDAO dao = new ApplicationDAO();
    private static ChecklistDAO checklistDao = new ChecklistDAO();

    public static void main(String[] args) {
        boolean running = true;

        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    addApplication();
                    break;
                case "2":
                    viewAllApplications();
                    break;
                case "3":
                    viewChecklist();
                    break;
                case "4":
                    markChecklistItemDone();
                    break;
                case "5":
                    deleteApplication();
                    break;
                case "6":
                    updateStage();
                    break;
                case "7":
                    running = false;
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice, try again.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n=== PlacementFit ===");
        System.out.println("1. Add Application");
        System.out.println("2. View All Applications");
        System.out.println("3. View Prep Checklist for a Company");
        System.out.println("4. Mark a Checklist Item as Done");
        System.out.println("5. Delete an Application");
        System.out.println("6. Update Application Stage");
        System.out.println("7. Exit");
        System.out.print("Choose an option: ");
    }

    private static void addApplication() {
        try {
            System.out.print("Company name: ");
            String company = scanner.nextLine().trim();
            if (company.isEmpty()) {
                throw new IllegalArgumentException("Company name cannot be empty.");
            }

            System.out.print("Role: ");
            String role = scanner.nextLine().trim();

            System.out.println("Paste the Job Description (single line for now): ");
            String jdText = scanner.nextLine().trim();

            System.out.print("Resume version used (e.g. Resume_v3): ");
            String resumeVersion = scanner.nextLine().trim();

            String stage = "Applied";

            // --- This is where the "smart" part happens ---
            Set<String> jdSkills = SkillMatcher.extractSkillsFromJD(jdText);
            Set<String> matched = SkillMatcher.getMatchedSkills(jdSkills);
            Set<String> missing = SkillMatcher.getMissingSkills(jdSkills);

            Application app = new Application(company, role, jdText, resumeVersion, stage);
            app.setMatchedSkills(matched);
            app.setMissingSkills(missing);

            System.out.println("\n--- Skill Match Summary ---");
            System.out.println("Skills you HAVE that match: " + matched);
            System.out.println("Skills you're MISSING: " + missing);
            System.out.println("(These missing skills become your prep checklist for this company.)");

            int newApplicationId = dao.save(app);

            // Only create checklist items if the save actually worked and there ARE missing skills
            if (newApplicationId != -1 && !missing.isEmpty()) {
                checklistDao.createChecklistItems(newApplicationId, missing);
                System.out.println("Prep checklist created for this company (" + missing.size() + " items).");
            }

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void viewChecklist() {
        System.out.print("Enter the Application ID (see option 2 for IDs): ");
        int appId = Integer.parseInt(scanner.nextLine().trim());

        List<String> items = checklistDao.getChecklistForApplication(appId);
        if (items.isEmpty()) {
            System.out.println("No checklist items for this application (nothing missing, or invalid ID).");
            return;
        }
        System.out.println("\n--- Prep Checklist ---");
        for (String item : items) {
            System.out.println(item);
        }
    }

    private static void markChecklistItemDone() {
        System.out.print("Enter the checklist item ID (shown in option 3): ");
        int checklistId = Integer.parseInt(scanner.nextLine().trim());
        checklistDao.markAsPrepped(checklistId);
    }

    private static void deleteApplication() {
        System.out.print("Enter the Application ID to delete: ");
        int appId = Integer.parseInt(scanner.nextLine().trim());
        boolean success = dao.delete(appId);
        System.out.println(success ? "Deleted." : "No application found with that ID.");
    }

    private static void updateStage() {
        System.out.print("Enter the Application ID: ");
        int appId = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("New stage (Applied / OA / TR / HR / Offer / Rejected): ");
        String newStage = scanner.nextLine().trim();
        boolean success = dao.updateStage(appId, newStage);
        System.out.println(success ? "Stage updated." : "No application found with that ID.");
    }

    private static void viewAllApplications() {
        List<Application> applications = dao.getAll();
        if (applications.isEmpty()) {
            System.out.println("No applications saved yet.");
            return;
        }
        System.out.println("\n--- All Applications ---");
        for (Application app : applications) {
            System.out.println(app);
        }
    }
}
