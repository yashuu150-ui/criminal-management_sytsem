import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {
    private final CriminalManager manager;
    private List<Criminal> criminals;
    private final DefaultListModel<String> listModel;
    private final JList<String> criminalList;

    public MainFrame() {
        manager = new CriminalManager();
        criminals = manager.loadCriminals();

        setTitle("Criminal Management System");
        setSize(600, 420);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        listModel = new DefaultListModel<>();
        criminalList = new JList<>(listModel);
        JScrollPane scrollPane = new JScrollPane(criminalList);

        refreshListModel();

        JButton addButton = new JButton("Add Criminal");
        JButton updateButton = new JButton("Update Status");
        JButton searchButton = new JButton("Search by Name");
        JButton deleteButton = new JButton("Delete by ID");
        JButton refreshButton = new JButton("Refresh");

        JPanel panel = new JPanel();
        panel.add(addButton);
        panel.add(updateButton);
        panel.add(searchButton);
        panel.add(deleteButton);
        panel.add(refreshButton);

        add(scrollPane, BorderLayout.CENTER);
        add(panel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addCriminalDialog());
        updateButton.addActionListener(e -> updateStatusDialog());
        searchButton.addActionListener(e -> searchCriminalDialog());
        deleteButton.addActionListener(e -> deleteCriminalDialog());
        refreshButton.addActionListener(e -> refreshListModel());
    }

    private void refreshListModel() {
        criminals = manager.loadCriminals();
        listModel.clear();
        for (Criminal c : criminals) {
            listModel.addElement(
                "ID: " + c.getId() + " | Name: " + c.getName() +
                " | Crime: " + c.getCrime() + " | Status: " + c.getStatus()
            );
        }
    }

    private void addCriminalDialog() {
        final JTextField nameField = new JTextField(20);
        final JTextField crimeField = new JTextField(20);
        final JComboBox<String> statusBox = new JComboBox<>(new String[]{"Arrested", "Wanted", "Released"});

        Object[] inputs = {
            "Name:", nameField,
            "Crime:", crimeField,
            "Status:", statusBox
        };

        int result = JOptionPane.showConfirmDialog(this, inputs, "Add Criminal", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            if (nameField.getText().trim().isEmpty() || crimeField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required.");
                return;
            }
            int newId = manager.generateId(criminals);
            Criminal newCriminal = new Criminal(
                newId, nameField.getText().trim(), crimeField.getText().trim(), statusBox.getSelectedItem().toString()
            );
            criminals.add(newCriminal);
            manager.saveCriminals(criminals);
            refreshListModel();
        }
    }

    private void updateStatusDialog() {
        String input = JOptionPane.showInputDialog(this, "Enter Criminal ID to update:");
        if (input == null) return; 
        try {
            int id = Integer.parseInt(input.trim());
            Criminal target = criminals.stream().filter(c -> c.getId() == id).findFirst().orElse(null);
            if (target == null) {
                JOptionPane.showMessageDialog(this, "Criminal ID not found.");
                return;
            }
            String[] statuses = {"Arrested", "Wanted", "Released"};
            String newStatus = (String) JOptionPane.showInputDialog(this, "Select New Status:", "Update Status",
                    JOptionPane.QUESTION_MESSAGE, null, statuses, target.getStatus());
            if (newStatus != null) {
                target.setStatus(newStatus);
                manager.saveCriminals(criminals);
                refreshListModel();
                JOptionPane.showMessageDialog(this, "Status updated successfully.");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid ID value.");
        }
    }

    private void searchCriminalDialog() {
        final String name = JOptionPane.showInputDialog(this, "Enter name to search:");
        if (name == null || name.trim().isEmpty()) return;

        final DefaultListModel<String> searchResults = new DefaultListModel<>();
        for (Criminal c : criminals) {
            if (c.getName().toLowerCase().contains(name.trim().toLowerCase())) {
                searchResults.addElement(
                    "ID: " + c.getId() + " | Name: " + c.getName() +
                    " | Crime: " + c.getCrime() + " | Status: " + c.getStatus()
                );
            }
        }

        if (searchResults.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No matches found.");
        } else {
            JList<String> resultList = new JList<>(searchResults);
            JScrollPane resultPane = new JScrollPane(resultList);
            resultPane.setPreferredSize(new Dimension(400, 100));
            JOptionPane.showMessageDialog(this, resultPane, "Search Results", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void deleteCriminalDialog() {
        String input = JOptionPane.showInputDialog(this, "Enter Criminal ID to delete:");
        if (input == null) return;
        try {
            int id = Integer.parseInt(input.trim());
            boolean removed = criminals.removeIf(c -> c.getId() == id);
            if (removed) {
                manager.saveCriminals(criminals);
                refreshListModel();
                JOptionPane.showMessageDialog(this, "Criminal deleted successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Criminal ID not found.");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid ID.");
        }
    }
}
