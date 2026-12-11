import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ViewApplicationsPanel extends JPanel {
    private DefaultTableModel tableModel;
    private JTable table;
    private ApplicationDAO dao;
    private Runnable onDataChanged; // lets other tabs (like Checklist) know to refresh their dropdown

    public ViewApplicationsPanel(ApplicationDAO dao, Runnable onDataChanged) {
        this.dao = dao;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Columns match what we want visible - not every field, just the useful summary
        tableModel = new DefaultTableModel(new Object[]{"ID", "Company", "Role", "Stage"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // read-only table - editing happens through buttons, not inline
            }
        };
        table = new JTable(tableModel);
        JScrollPane tableScroll = new JScrollPane(table);

        JButton refreshButton = new JButton("Refresh");
        JButton deleteButton = new JButton("Delete Selected");
        JButton updateStageButton = new JButton("Update Stage of Selected");

        refreshButton.addActionListener(e -> loadData());
        deleteButton.addActionListener(e -> handleDelete());
        updateStageButton.addActionListener(e -> handleUpdateStage());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.add(refreshButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(updateStageButton);

        add(buttonPanel, BorderLayout.NORTH);
        add(tableScroll, BorderLayout.CENTER);

        loadData(); // populate the table as soon as this panel is created
    }

    public void loadData() {
        tableModel.setRowCount(0); // clear existing rows before reloading
        List<Application> applications = dao.getAll();
        for (Application app : applications) {
            tableModel.addRow(new Object[]{app.getId(), app.getCompanyName(), app.getRole(), app.getStage()});
        }
    }

    private int getSelectedApplicationId() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a row first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return -1;
        }
        return (int) tableModel.getValueAt(selectedRow, 0); // column 0 is ID
    }

    private void handleDelete() {
        int id = getSelectedApplicationId();
        if (id == -1) return;

        int confirm = JOptionPane.showConfirmDialog(this, "Delete application ID " + id + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            dao.delete(id);
            loadData();
            onDataChanged.run(); // tell the Checklist tab its dropdown is now stale
        }
    }

    private void handleUpdateStage() {
        int id = getSelectedApplicationId();
        if (id == -1) return;

        String[] stages = {"Applied", "OA", "TR", "HR", "Offer", "Rejected"};
        String newStage = (String) JOptionPane.showInputDialog(
                this, "New stage:", "Update Stage",
                JOptionPane.QUESTION_MESSAGE, null, stages, stages[0]
        );

        if (newStage != null) {
            dao.updateStage(id, newStage);
            loadData();
        }
    }
}
