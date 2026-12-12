import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;

public class LibraryManagementSystem extends JFrame {

    private JTextField idField, nameField, authorField;
    private JTable table;
    private DefaultTableModel model;
    private final String FILE = "books.txt";

    public LibraryManagementSystem() {

        setTitle("SmartLibrary - Library Management System");
        setSize(950, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Heading
        JLabel heading = new JLabel(
            "SMART LIBRARY MANAGEMENT SYSTEM",
            SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setOpaque(true);
        heading.setBackground(new Color(25, 55, 85));
        heading.setForeground(Color.WHITE);
        heading.setPreferredSize(new Dimension(950, 70));

        add(heading, BorderLayout.NORTH);

        // Input fields
        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));

        idField = new JTextField();
        nameField = new JTextField();
        authorField = new JTextField();

        form.add(new JLabel("Book ID:"));
        form.add(idField);

        form.add(new JLabel("Book Name:"));
        form.add(nameField);

        form.add(new JLabel("Author Name:"));
        form.add(authorField);

        // Book table
        String[] columns = {
            "Book ID", "Book Name", "Author", "Status"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(30);
        table.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(table);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setBorder(
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        );

        center.add(form, BorderLayout.NORTH);
        center.add(scrollPane, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);

        // Buttons
        JPanel buttons = new JPanel(new FlowLayout());

        JButton addButton = new JButton("Add Book");
        JButton issueButton = new JButton("Issue Book");
        JButton returnButton = new JButton("Return Book");
        JButton deleteButton = new JButton("Delete Book");
        JButton searchButton = new JButton("Search Book");
        JButton clearButton = new JButton("Clear");

        buttons.add(addButton);
        buttons.add(issueButton);
        buttons.add(returnButton);
        buttons.add(deleteButton);
        buttons.add(searchButton);
        buttons.add(clearButton);

        add(buttons, BorderLayout.SOUTH);

        // Button actions
        addButton.addActionListener(e -> addBook());
        issueButton.addActionListener(e -> issueBook());
        returnButton.addActionListener(e -> returnBook());
        deleteButton.addActionListener(e -> deleteBook());
        searchButton.addActionListener(e -> searchBook());
        clearButton.addActionListener(e -> clearFields());

        loadBooks();
    }

    // Add a new book
    private void addBook() {

        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String author = authorField.getText().trim();

        if (id.isEmpty() || name.isEmpty() || author.isEmpty()) {
            showMessage("Please fill all fields.");
            return;
        }

        if (id.contains("|") || name.contains("|")
                || author.contains("|")) {
            showMessage("Please do not use the | character.");
            return;
        }

        for (int i = 0; i < model.getRowCount(); i++) {
            if (model.getValueAt(i, 0).equals(id)) {
                showMessage("Book ID already exists!");
                return;
            }
        }

        model.addRow(new Object[]{
            id, name, author, "Available"
        });

        saveBooks();
        clearFields();

        showMessage("Book added successfully!");
    }

    // Issue a book
    private void issueBook() {

        int row = table.getSelectedRow();

        if (row == -1) {
            showMessage("Please select a book.");
            return;
        }

        if (model.getValueAt(row, 3).equals("Issued")) {
            showMessage("This book is already issued.");
            return;
        }

        model.setValueAt("Issued", row, 3);
        saveBooks();

        showMessage("Book issued successfully!");
    }

    // Return a book
    private void returnBook() {

        int row = table.getSelectedRow();

        if (row == -1) {
            showMessage("Please select a book.");
            return;
        }

        if (model.getValueAt(row, 3).equals("Available")) {
            showMessage("This book is already available.");
            return;
        }

        model.setValueAt("Available", row, 3);
        saveBooks();

        showMessage("Book returned successfully!");
    }

    // Delete a book
    private void deleteBook() {

        int row = table.getSelectedRow();

        if (row == -1) {
            showMessage("Please select a book.");
            return;
        }

        if (model.getValueAt(row, 3).equals("Issued")) {
            showMessage("Return the book before deleting it.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this book?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            model.removeRow(row);
            saveBooks();
            showMessage("Book deleted successfully!");
        }
    }

    // Search for a book
    private void searchBook() {

        String keyword = JOptionPane.showInputDialog(
            this, "Enter Book ID, Name or Author:"
        );

        if (keyword == null || keyword.trim().isEmpty()) {
            return;
        }

        keyword = keyword.trim().toLowerCase();

        for (int i = 0; i < model.getRowCount(); i++) {

            String id = model.getValueAt(i, 0)
                .toString().toLowerCase();

            String name = model.getValueAt(i, 1)
                .toString().toLowerCase();

            String author = model.getValueAt(i, 2)
                .toString().toLowerCase();

            if (id.contains(keyword)
                    || name.contains(keyword)
                    || author.contains(keyword)) {

                table.setRowSelectionInterval(i, i);
                table.scrollRectToVisible(
                    table.getCellRect(i, 0, true)
                );

                showMessage("Book found!");
                return;
            }
        }

        showMessage("Book not found.");
    }

    // Clear input fields
    private void clearFields() {

        idField.setText("");
        nameField.setText("");
        authorField.setText("");
    }

    // Save book records to a file
    private void saveBooks() {

        try (BufferedWriter writer =
                 new BufferedWriter(new FileWriter(FILE))) {

            for (int i = 0; i < model.getRowCount(); i++) {

                writer.write(
                    model.getValueAt(i, 0) + "|" +
                    model.getValueAt(i, 1) + "|" +
                    model.getValueAt(i, 2) + "|" +
                    model.getValueAt(i, 3)
                );

                writer.newLine();
            }

        } catch (IOException e) {
            showMessage("Error saving book records.");
        }
    }

    // Load saved book records
    private void loadBooks() {

        File file = new File(FILE);

        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader =
                 new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|", -1);

                if (data.length == 4) {
                    model.addRow(data);
                }
            }

        } catch (IOException e) {
            showMessage("Error loading book records.");
        }
    }

    // Display messages
    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    // Main method
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new LibraryManagementSystem().setVisible(true);
        });
    }
}

