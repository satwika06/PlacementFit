import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ChecklistPanel extends JPanel {
    private JComboBox<Application> companyDropdown;
    private DefaultListModel<String> listModel;
    private JList<String> checklistList;
    private ApplicationDAO dao;
    private ChecklistDAO checklistDao;

    public ChecklistPanel(ApplicationDAO dao, ChecklistDAO checklistDao) {
        this.dao = dao;
        this.checklistDao = checklistDao;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        companyDropdown = new JComboBox<>();
        JButton loadButton = new JButton("Load Checklist");
        JButton markDoneButton = new JButton("Mark Selected as Done");
        JButton refreshDropdownButton = new JButton("Refresh Company List");

        listModel = new DefaultListModel<>();
        checklistList = new JList<>(listModel);
        JScrollPane listScroll = new JScrollPane(checklistList);

        loadButton.addActionListener(e -> loadChecklist());
        markDoneButton.addActionListener(e -> markDone());
        refreshDropdownButton.addActionListener(e -> refreshDropdown());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Company:"));
        topPanel.add(companyDropdown);
        topPanel.add(loadButton);
        topPanel.add(refreshDropdownButton);

        add(topPanel, BorderLayout.NORTH);
        add(listScroll, BorderLayout.CENTER);
        add(markDoneButton, BorderLayout.SOUTH);

        refreshDropdown(); // populate dropdown on first load
    }

    // Called whenever applications change elsewhere (add/delete), so this tab stays in sync
    public void refreshDropdown() {
        companyDropdown.removeAllItems();
        List<Application> applications = dao.getAll();
        for (Application app : applications) {
            companyDropdown.addItem(app); // uses Application's toString() for display
        }
    }

    private void loadChecklist() {
        Application selected = (Application) companyDropdown.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "No company selected.", "Nothing to Load", JOptionPane.WARNING_MESSAGE);
            return;
        }

        listModel.clear();
        List<String> items = checklistDao.getChecklistForApplication(selected.getId());
        if (items.isEmpty()) {
            listModel.addElement("(No checklist items - nothing missing for this company)");
        } else {
            for (String item : items) {
                listModel.addElement(item);
            }
        }
    }

    private void markDone() {
        String selectedLine = checklistList.getSelectedValue();
        if (selectedLine == null) {
            JOptionPane.showMessageDialog(this, "Select a checklist item first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Each line looks like "3. [PENDING] aws" - the checklist item's own id is the number before the first period
        try {
            int checklistItemId = Integer.parseInt(selectedLine.split("\\.")[0].trim());
            checklistDao.markAsPrepped(checklistItemId);
            loadChecklist(); // refresh to show updated [DONE] status
        } catch (NumberFormatException e) {
            // Happens if they select the "(No checklist items...)" placeholder line - nothing to parse
        }
    }
}
