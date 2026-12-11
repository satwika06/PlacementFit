import javax.swing.*;
import java.awt.*;
import java.util.Set;

public class AddApplicationPanel extends JPanel {
    private JTextField companyField;
    private JTextField roleField;
    private JTextField resumeField;
    private JTextArea jdArea;
    private JTextArea resultArea;
    private ApplicationDAO dao;
    private ChecklistDAO checklistDao;

    public AddApplicationPanel(ApplicationDAO dao, ChecklistDAO checklistDao) {
        this.dao = dao;
        this.checklistDao = checklistDao;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top form section - uses GridLayout so labels/fields line up in rows
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 8, 8));
        companyField = new JTextField();
        roleField = new JTextField();
        resumeField = new JTextField();

        formPanel.add(new JLabel("Company Name:"));
        formPanel.add(companyField);
        formPanel.add(new JLabel("Role:"));
        formPanel.add(roleField);
        formPanel.add(new JLabel("Resume Version:"));
        formPanel.add(resumeField);

        // JD text area - separate because it needs to be bigger than a single-line field
        jdArea = new JTextArea(6, 40);
        jdArea.setLineWrap(true);
        jdArea.setWrapStyleWord(true);
        JScrollPane jdScroll = new JScrollPane(jdArea);
        jdScroll.setBorder(BorderFactory.createTitledBorder("Paste Job Description"));

        JButton addButton = new JButton("Add Application & Analyze Skills");
        addButton.addActionListener(e -> handleAdd());

        resultArea = new JTextArea(6, 40);
        resultArea.setEditable(false);
        resultArea.setBackground(new Color(245, 245, 245));
        JScrollPane resultScroll = new JScrollPane(resultArea);
        resultScroll.setBorder(BorderFactory.createTitledBorder("Skill Match Result"));

        JPanel topSection = new JPanel(new BorderLayout(10, 10));
        topSection.add(formPanel, BorderLayout.NORTH);
        topSection.add(jdScroll, BorderLayout.CENTER);
        topSection.add(addButton, BorderLayout.SOUTH);

        add(topSection, BorderLayout.NORTH);
        add(resultScroll, BorderLayout.CENTER);
    }

    private void handleAdd() {
        String company = companyField.getText().trim();
        String role = roleField.getText().trim();
        String resumeVersion = resumeField.getText().trim();
        String jdText = jdArea.getText().trim();

        if (company.isEmpty() || jdText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Company name and JD text are required.", "Missing Info", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Set<String> jdSkills = SkillMatcher.extractSkillsFromJD(jdText);
        Set<String> matched = SkillMatcher.getMatchedSkills(jdSkills);
        Set<String> missing = SkillMatcher.getMissingSkills(jdSkills);

        Application app = new Application(company, role, jdText, resumeVersion, "Applied");
        app.setMatchedSkills(matched);
        app.setMissingSkills(missing);

        int newId = dao.save(app);

        StringBuilder result = new StringBuilder();
        result.append("Saved as Application ID: ").append(newId).append("\n\n");
        result.append("Skills you HAVE that match: ").append(matched).append("\n");
        result.append("Skills you're MISSING: ").append(missing).append("\n");

        if (newId != -1 && !missing.isEmpty()) {
            checklistDao.createChecklistItems(newId, missing);
            result.append("\nPrep checklist created (").append(missing.size()).append(" items). Check the Checklist tab.");
        }

        resultArea.setText(result.toString());

        // Clear the form for the next entry
        companyField.setText("");
        roleField.setText("");
        resumeField.setText("");
        jdArea.setText("");
    }
}
