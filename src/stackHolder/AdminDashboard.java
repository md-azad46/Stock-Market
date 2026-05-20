import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class AdminDashboard extends JFrame {

    private User user;
    private JPanel contentPanel, bottomPanel;
    private JTable table;
    private String currentFeature = "Users"; // Tracks current feature

    public AdminDashboard(User user) {
        this.user = user;

        setTitle("Admin Dashboard");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        // ===== Top Bar =====
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topBar.setBackground(Color.LIGHT_GRAY);
        JLabel welcomeLabel = new JLabel("Welcome, " + user.getUsername() + " (Admin)");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        topBar.add(welcomeLabel);

        JButton usersBtn = new JButton("Users");
        JButton stocksBtn = new JButton("Stocks");
        JButton dealsBtn = new JButton("Deals");
        JButton logsBtn = new JButton("Logs");
        JButton logoutBtn = new JButton("Logout");

        topBar.add(usersBtn);
        topBar.add(stocksBtn);
        topBar.add(dealsBtn);
        topBar.add(logsBtn);
        topBar.add(logoutBtn);

        add(topBar, BorderLayout.NORTH);

        // ===== Content Panel =====
        contentPanel = new JPanel(new BorderLayout());
        table = new JTable();
        contentPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        add(contentPanel, BorderLayout.CENTER);

        // ===== Bottom Panel (CRUD Buttons) =====
        bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton refreshBtn = new JButton("Refresh");

        bottomPanel.add(addBtn);
        bottomPanel.add(updateBtn);
        bottomPanel.add(deleteBtn);
        bottomPanel.add(refreshBtn);

        add(bottomPanel, BorderLayout.SOUTH);

        // ===== Button Actions =====
        usersBtn.addActionListener(e -> { currentFeature="Users"; loadData(); });
        stocksBtn.addActionListener(e -> { currentFeature="Stocks"; loadData(); });
        dealsBtn.addActionListener(e -> { currentFeature="Deals"; loadData(); });
        logsBtn.addActionListener(e -> { currentFeature="Logs"; loadData(); });
        logoutBtn.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });

        addBtn.addActionListener(e -> addAction());
        updateBtn.addActionListener(e -> updateAction());
        deleteBtn.addActionListener(e -> deleteAction());
        refreshBtn.addActionListener(e -> loadData());

        loadData(); // default load users
    }

    // ==================== Load Data ====================
    private void loadData() {
        try (Connection con = DBConnection.getConnection()) {
            DefaultTableModel model = new DefaultTableModel();
            ResultSet rs;

            switch(currentFeature) {
                case "Users":
                    rs = con.createStatement().executeQuery("SELECT id, username, role FROM Users");
                    model.addColumn("ID"); model.addColumn("Username"); model.addColumn("Role");
                    while(rs.next()) {
                        Vector<Object> row = new Vector<>();
                        row.add(rs.getInt("id"));
                        row.add(rs.getString("username"));
                        row.add(rs.getString("role"));
                        model.addRow(row);
                    }
                    break;

                case "Stocks":
                    rs = con.createStatement().executeQuery(
                            "SELECT s.id, s.name, s.price, u.username as holder FROM Stocks s JOIN Users u ON s.stock_holder_id=u.id");
                    model.addColumn("ID"); model.addColumn("Stock Name"); model.addColumn("Price"); model.addColumn("Holder");
                    while(rs.next()) {
                        Vector<Object> row = new Vector<>();
                        row.add(rs.getInt("id"));
                        row.add(rs.getString("name"));
                        row.add(rs.getDouble("price"));
                        row.add(rs.getString("holder"));
                        model.addRow(row);
                    }
                    break;

                case "Deals":
                    rs = con.createStatement().executeQuery(
                            "SELECT d.id, u.username, s.name, d.quantity, d.order_type, d.status, d.order_date " +
                                    "FROM Deals d JOIN Users u ON d.user_id=u.id JOIN Stocks s ON d.stock_id=s.id");
                    model.addColumn("ID"); model.addColumn("User"); model.addColumn("Stock");
                    model.addColumn("Quantity"); model.addColumn("Type"); model.addColumn("Status"); model.addColumn("Date");
                    while(rs.next()) {
                        Vector<Object> row = new Vector<>();
                        row.add(rs.getInt("id"));
                        row.add(rs.getString("username"));
                        row.add(rs.getString("name"));
                        row.add(rs.getInt("quantity"));
                        row.add(rs.getString("order_type"));
                        row.add(rs.getString("status"));
                        row.add(rs.getDate("order_date"));
                        model.addRow(row);
                    }
                    break;

                case "Logs":
                    rs = con.createStatement().executeQuery(
                            "SELECT l.id, u.username, l.action, l.log_date FROM SystemLogs l JOIN Users u ON l.user_id=u.id");
                    model.addColumn("ID"); model.addColumn("User"); model.addColumn("Action"); model.addColumn("Date");
                    while(rs.next()) {
                        Vector<Object> row = new Vector<>();
                        row.add(rs.getInt("id"));
                        row.add(rs.getString("username"));
                        row.add(rs.getString("action"));
                        row.add(rs.getDate("log_date"));
                        model.addRow(row);
                    }
                    break;
            }

            table.setModel(model);

        } catch(SQLException e) { e.printStackTrace(); }
    }

    // ==================== CRUD Actions ====================
    private void addAction() {
        switch(currentFeature) {
            case "Users": addOrUpdateUser(false,0); break;
            case "Stocks": addOrUpdateStock(false,0); break;
            case "Deals": addOrUpdateDeal(false,0); break;
            case "Logs": JOptionPane.showMessageDialog(this, "Logs cannot be added manually."); break;
        }
    }

    private void updateAction() {
        int row = table.getSelectedRow();
        if(row<0) { JOptionPane.showMessageDialog(this, "Select a row first!"); return; }

        switch(currentFeature) {
            case "Users": addOrUpdateUser(true,(int)table.getValueAt(row,0)); break;
            case "Stocks": addOrUpdateStock(true,(int)table.getValueAt(row,0)); break;
            case "Deals": addOrUpdateDeal(true,(int)table.getValueAt(row,0)); break;
            case "Logs": JOptionPane.showMessageDialog(this, "Logs cannot be updated."); break;
        }
    }

    private void deleteAction() {
        int row = table.getSelectedRow();
        if(row<0) { JOptionPane.showMessageDialog(this, "Select a row first!"); return; }

        try(Connection con = DBConnection.getConnection()) {
            PreparedStatement ps;
            switch(currentFeature) {
                case "Users":
                    ps = con.prepareStatement("DELETE FROM Users WHERE id=?");
                    ps.setInt(1, (int)table.getValueAt(row,0)); ps.executeUpdate(); break;
                case "Stocks":
                    ps = con.prepareStatement("DELETE FROM Stocks WHERE id=?");
                    ps.setInt(1, (int)table.getValueAt(row,0)); ps.executeUpdate(); break;
                case "Deals":
                    ps = con.prepareStatement("DELETE FROM Deals WHERE id=?");
                    ps.setInt(1, (int)table.getValueAt(row,0)); ps.executeUpdate(); break;
                case "Logs":
                    JOptionPane.showMessageDialog(this, "Logs cannot be deleted."); return;
            }
            loadData();
        } catch(SQLException e) { e.printStackTrace(); }
    }

    // ==================== Single Form Add/Update ====================
    private void addOrUpdateUser(boolean isUpdate, int userId) {
        JTextField usernameField = new JTextField();
        JTextField roleField = new JTextField();

        if(isUpdate) {
            usernameField.setText(table.getValueAt(table.getSelectedRow(), 1).toString());
            roleField.setText(table.getValueAt(table.getSelectedRow(), 2).toString());
        }

        JPanel panel = new JPanel(new GridLayout(2,2));
        panel.add(new JLabel("Username:")); panel.add(usernameField);
        panel.add(new JLabel("Role:")); panel.add(roleField);

        int result = JOptionPane.showConfirmDialog(this, panel,
                isUpdate ? "Update User" : "Add User", JOptionPane.OK_CANCEL_OPTION);

        if(result == JOptionPane.OK_OPTION) {
            String username = usernameField.getText();
            String role = roleField.getText();

            try(Connection con = DBConnection.getConnection()) {
                if(isUpdate) {
                    PreparedStatement ps = con.prepareStatement("UPDATE Users SET username=?, role=? WHERE id=?");
                    ps.setString(1, username); ps.setString(2, role); ps.setInt(3, userId); ps.executeUpdate();
                } else {
                    PreparedStatement ps = con.prepareStatement("INSERT INTO Users(username, role, password) VALUES(?,?,?)");
                    ps.setString(1, username); ps.setString(2, role); ps.setString(3, "123"); ps.executeUpdate();
                }
                loadData();
            } catch(SQLException e) { e.printStackTrace(); }
        }
    }

    private void addOrUpdateStock(boolean isUpdate, int stockId) {
        JTextField nameField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField holderField = new JTextField();

        if(isUpdate) {
            nameField.setText(table.getValueAt(table.getSelectedRow(),1).toString());
            priceField.setText(table.getValueAt(table.getSelectedRow(),2).toString());
            holderField.setText(table.getValueAt(table.getSelectedRow(),3).toString());
        }

        JPanel panel = new JPanel(new GridLayout(3,2));
        panel.add(new JLabel("Stock Name:")); panel.add(nameField);
        panel.add(new JLabel("Price:")); panel.add(priceField);
        panel.add(new JLabel("Stock Holder ID:")); panel.add(holderField);

        int result = JOptionPane.showConfirmDialog(this, panel,
                isUpdate ? "Update Stock" : "Add Stock", JOptionPane.OK_CANCEL_OPTION);

        if(result == JOptionPane.OK_OPTION) {
            String name = nameField.getText();
            double price = Double.parseDouble(priceField.getText());
            int holderId = Integer.parseInt(holderField.getText());

            try(Connection con = DBConnection.getConnection()) {
                if(isUpdate) {
                    PreparedStatement ps = con.prepareStatement("UPDATE Stocks SET name=?, price=?, stock_holder_id=? WHERE id=?");
                    ps.setString(1, name); ps.setDouble(2, price); ps.setInt(3, holderId); ps.setInt(4, stockId); ps.executeUpdate();
                } else {
                    PreparedStatement ps = con.prepareStatement("INSERT INTO Stocks(name, price, stock_holder_id) VALUES(?,?,?)");
                    ps.setString(1, name); ps.setDouble(2, price); ps.setInt(3, holderId); ps.executeUpdate();
                }
                loadData();
            } catch(SQLException e) { e.printStackTrace(); }
        }
    }

    private void addOrUpdateDeal(boolean isUpdate, int dealId) {
        JTextField quantityField = new JTextField();
        JComboBox<String> orderTypeBox = new JComboBox<>(new String[]{"Buy", "Sell"});
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"Pending", "Completed", "Cancelled"});

        JComboBox<String> userBox = new JComboBox<>();
        JComboBox<String> stockBox = new JComboBox<>();
        try(Connection con = DBConnection.getConnection()) {
            ResultSet rs = con.createStatement().executeQuery("SELECT id, username FROM Users");
            while(rs.next()) userBox.addItem(rs.getInt("id")+":"+rs.getString("username"));

            rs = con.createStatement().executeQuery("SELECT id, name FROM Stocks");
            while(rs.next()) stockBox.addItem(rs.getInt("id")+":"+rs.getString("name"));
        } catch(SQLException e) { e.printStackTrace(); }

        if(isUpdate) {
            int row = table.getSelectedRow();
            quantityField.setText(table.getValueAt(row,3).toString());
            orderTypeBox.setSelectedItem(table.getValueAt(row,4).toString());
            statusBox.setSelectedItem(table.getValueAt(row,5).toString());
            userBox.setSelectedItem(getIdNameItem(table.getValueAt(row,1).toString(), userBox));
            stockBox.setSelectedItem(getIdNameItem(table.getValueAt(row,2).toString(), stockBox));
        }

        JPanel panel = new JPanel(new GridLayout(5,2));
        panel.add(new JLabel("User:")); panel.add(userBox);
        panel.add(new JLabel("Stock:")); panel.add(stockBox);
        panel.add(new JLabel("Quantity:")); panel.add(quantityField);
        panel.add(new JLabel("Order Type:")); panel.add(orderTypeBox);
        panel.add(new JLabel("Status:")); panel.add(statusBox);

        int result = JOptionPane.showConfirmDialog(this, panel,
                isUpdate ? "Update Deal" : "Add Deal", JOptionPane.OK_CANCEL_OPTION);

        if(result == JOptionPane.OK_OPTION) {
            int userId = Integer.parseInt(userBox.getSelectedItem().toString().split(":")[0]);
            int stockId = Integer.parseInt(stockBox.getSelectedItem().toString().split(":")[0]);
            int quantity = Integer.parseInt(quantityField.getText());
            String orderType = orderTypeBox.getSelectedItem().toString();
            String status = statusBox.getSelectedItem().toString();

            try(Connection con = DBConnection.getConnection()) {
                PreparedStatement ps;
                if(isUpdate) {
                    ps = con.prepareStatement("UPDATE Deals SET user_id=?, stock_id=?, quantity=?, order_type=?, status=? WHERE id=?");
                    ps.setInt(1,userId); ps.setInt(2,stockId); ps.setInt(3,quantity);
                    ps.setString(4,orderType); ps.setString(5,status); ps.setInt(6,dealId);
                } else {
                    ps = con.prepareStatement("INSERT INTO Deals(user_id,stock_id,quantity,order_type,status,order_date) VALUES(?,?,?,?,?,NOW())");
                    ps.setInt(1,userId); ps.setInt(2,stockId); ps.setInt(3,quantity);
                    ps.setString(4,orderType); ps.setString(5,status);
                }
                ps.executeUpdate();
                loadData();
            } catch(SQLException e) { e.printStackTrace(); }
        }
    }

    private String getIdNameItem(String name, JComboBox<String> box) {
        for(int i=0;i<box.getItemCount();i++) {
            if(box.getItemAt(i).toString().contains(name)) return box.getItemAt(i).toString();
        }
        return null;
    }
}
