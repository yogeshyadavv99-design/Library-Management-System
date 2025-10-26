import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class LibraryManagementSystem extends JFrame {

    // JDBC connection details
    static final String URL = "jdbc:mysql://localhost:3306/librarydb";
    static final String USER = "root";    // change this to your MySQL username
    static final String PASS = "975544";        // change this to your MySQL password

    // Swing components
    private JTextField titleField, authorField, publisherField, qtyField;
    private JButton addBtn, viewBtn, issueBtn;

    public LibraryManagementSystem() {
        // Window setup
        setTitle("Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(6, 2, 10, 10));

        // Form fields
        add(new JLabel("Book Title:"));
        titleField = new JTextField();
        add(titleField);

        add(new JLabel("Author:"));
        authorField = new JTextField();
        add(authorField);

        add(new JLabel("Publisher:"));
        publisherField = new JTextField();
        add(publisherField);

        add(new JLabel("Quantity:"));
        qtyField = new JTextField();
        add(qtyField);

        // Buttons
        addBtn = new JButton("Add Book");
        viewBtn = new JButton("View Books");
        issueBtn = new JButton("Issue Book");

        add(addBtn);
        add(viewBtn);
        add(issueBtn);

        // Button actions
        addBtn.addActionListener(e -> addBook());
        viewBtn.addActionListener(e -> viewBooks());
        issueBtn.addActionListener(e -> issueBook());

        setSize(450, 300);
        setVisible(true);
    }

    // 🔹 Method to get database connection
    private Connection getConnection() {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(URL, USER, PASS);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Connection Failed!\n" + e.getMessage());
        }
        return conn;
    }

    // 🔹 Add a new book
    private void addBook() {
        try (Connection conn = getConnection()) {
            if (conn == null) return;
            String query = "INSERT INTO books (title, author, publisher, quantity) VALUES (?, ?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setString(1, titleField.getText());
            pst.setString(2, authorField.getText());
            pst.setString(3, publisherField.getText());
            pst.setInt(4, Integer.parseInt(qtyField.getText()));
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "✅ Book added successfully!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    // 🔹 View all books
    private void viewBooks() {
        try (Connection conn = getConnection()) {
            if (conn == null) return;
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM books");
            StringBuilder sb = new StringBuilder("📚 Books List:\n\n");
            while (rs.next()) {
                sb.append("ID: ").append(rs.getInt("book_id"))
                  .append(" | Title: ").append(rs.getString("title"))
                  .append(" | Author: ").append(rs.getString("author"))
                  .append(" | Qty: ").append(rs.getInt("quantity"))
                  .append("\n");
            }
            JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(sb.toString(), 10, 40)));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    // 🔹 Issue a book
    private void issueBook() {
        String bookId = JOptionPane.showInputDialog(this, "Enter Book ID:");
        String memberId = JOptionPane.showInputDialog(this, "Enter Member ID:");
        if (bookId == null || memberId == null) return;

        try (Connection conn = getConnection()) {
            if (conn == null) return;
            String query = "INSERT INTO issued_books (book_id, member_id, issue_date) VALUES (?, ?, CURDATE())";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setInt(1, Integer.parseInt(bookId));
            pst.setInt(2, Integer.parseInt(memberId));
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "✅ Book issued successfully!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    // 🔹 Main method
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LibraryManagementSystem());
    }
}
