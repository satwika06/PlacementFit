import javax.swing.*;

public class GuiMain {
    public static void main(String[] args) {
        // Swing UI must be built on the "Event Dispatch Thread" - this is standard practice,
        // not optional. Doing UI work outside it can cause random, hard-to-debug glitches.
        SwingUtilities.invokeLater(() -> {
            ApplicationDAO dao = new ApplicationDAO();
            ChecklistDAO checklistDao = new ChecklistDAO();

            JFrame frame = new JFrame("PlacementFit");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(700, 550);

            JTabbedPane tabs = new JTabbedPane();

            ViewApplicationsPanel viewPanel = new ViewApplicationsPanel(dao, () -> {});
            ChecklistPanel checklistPanel = new ChecklistPanel(dao, checklistDao);

            // When an application is added, both the table AND the checklist dropdown need to refresh.
            // We pass a Runnable into AddApplicationPanel's constructor is unnecessary here since
            // AddApplicationPanel doesn't refresh other tabs directly - instead we refresh on tab switch.
            AddApplicationPanel addPanel = new AddApplicationPanel(dao, checklistDao);

            tabs.addTab("Add Application", addPanel);
            tabs.addTab("View & Manage", viewPanel);
            tabs.addTab("Prep Checklist", checklistPanel);

            // Whenever the user switches tabs, refresh that tab's data - simplest way to keep
            // everything in sync without wiring complex listeners between every panel
            tabs.addChangeListener(e -> {
                int selected = tabs.getSelectedIndex();
                if (selected == 1) viewPanel.loadData();
                if (selected == 2) checklistPanel.refreshDropdown();
            });

            frame.add(tabs);
            frame.setLocationRelativeTo(null); // center the window on screen
            frame.setVisible(true);
        });
    }
}
