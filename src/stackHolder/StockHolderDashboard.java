import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class StockHolderDashboard extends JFrame {

    private final User user;
    private JLabel walletLabel;
    private JPanel contentPanel;



    public StockHolderDashboard(User user) {
        this.user = user;

        setTitle("Stock Holder Dashboard");
        setSize(1200, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        // ===== Top Bar =====
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topBar.setBackground(Color.LIGHT_GRAY);

        JLabel welcomeLabel = new JLabel("Welcome, " + user.getUsername() + " (Stock Holder)");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        topBar.add(welcomeLabel);

        walletLabel = new JLabel(" | Wallet Balance: ");
        topBar.add(walletLabel);

        JButton marketBtn        = new JButton("Market Stocks");
        JButton myStocksBtn      = new JButton("My Stocks");
        JButton transactionsBtn  = new JButton("Transactions");
        JButton dealsBtn         = new JButton("Deals");
        JButton stockRequestBtn  = new JButton("Stock Requests");
        JButton stockTrackingBtn = new JButton("Stock Tracking");
        JButton topupBtn         = new JButton("Top-up Wallet");
        JButton dividendsBtn     = new JButton("Dividends");
        JButton logoutBtn        = new JButton("Logout");

        topBar.add(marketBtn);
        topBar.add(myStocksBtn);
        topBar.add(transactionsBtn);
        topBar.add(dealsBtn);
        topBar.add(stockRequestBtn);
        topBar.add(stockTrackingBtn);
        topBar.add(topupBtn);
        topBar.add(dividendsBtn);
        topBar.add(logoutBtn);

        add(topBar, BorderLayout.NORTH);

        // ===== Content Panel =====
        contentPanel = new JPanel(new BorderLayout());
        add(contentPanel, BorderLayout.CENTER);

        loadWallet();

        // ===== Button Actions =====
        marketBtn.addActionListener(e -> showMarketStocksPanel());
        myStocksBtn.addActionListener(e -> showStocksPanel());
        transactionsBtn.addActionListener(e -> showTransactionsPanel());
        dealsBtn.addActionListener(e -> showDealsPanel());
        stockRequestBtn.addActionListener(e -> showStockRequestsPanel());
        stockTrackingBtn.addActionListener(e -> showStockTrackingPanel());
        topupBtn.addActionListener(e -> topupWallet());
        dividendsBtn.addActionListener(e -> showDividendsPanel());
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        // Default Panel
        showMarketStocksPanel();
    }

    // ==================== System Log ====================
    private void logSystem(String action) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO SystemLogs(user_id, action, log_date) VALUES(?, ?, NOW())")) {
            ps.setInt(1, user.getId());
            ps.setString(2, action);
            ps.executeUpdate();
        } catch (SQLException ignored) {}
    }

    // ==================== Wallet ====================
    private void loadWallet() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT balance FROM Wallets WHERE user_id=?")) {
            ps.setInt(1, user.getId());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                walletLabel.setText(" | Wallet Balance: " + rs.getDouble("balance"));
            } else {
                walletLabel.setText(" | Wallet Balance: 0.0");
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void topupWallet() {
        String amountStr = JOptionPane.showInputDialog(this, "Enter amount to add:");
        if (amountStr == null || amountStr.trim().isEmpty()) return;

        try {
            double amount = Double.parseDouble(amountStr);
            try (Connection con = DBConnection.getConnection()) {
                PreparedStatement check = con.prepareStatement("SELECT balance FROM Wallets WHERE user_id=?");
                check.setInt(1, user.getId());
                ResultSet rs = check.executeQuery();

                if (rs.next()) {
                    PreparedStatement ps = con.prepareStatement(
                            "UPDATE Wallets SET balance = balance + ? WHERE user_id=?");
                    ps.setDouble(1, amount);
                    ps.setInt(2, user.getId());
                    ps.executeUpdate();
                } else {
                    PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO Wallets(user_id, balance) VALUES(?, ?)");
                    ps.setInt(1, user.getId());
                    ps.setDouble(2, amount);
                    ps.executeUpdate();
                }
            }
            loadWallet();
            logSystem("Wallet top-up: +" + amount);
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Invalid amount.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ==================== Market Stocks ====================
   private void showMarketStocksPanel() {
    contentPanel.removeAll();
    JTable table = new JTable();
    JScrollPane scroll = new JScrollPane(table);
    contentPanel.add(scroll, BorderLayout.CENTER);

    try (Connection con = DBConnection.getConnection()) {
        String query =
                "SELECT s.id, s.name, s.price AS current_price, " +
                "       (SELECT old_price FROM StockPriceHistory h " +
                "         WHERE h.stock_id = s.id ORDER BY change_date DESC LIMIT 1) AS previous_price, " +
                "       u.username AS holder " +
                "FROM Stocks s LEFT JOIN Users u ON s.stock_holder_id = u.id";

        PreparedStatement ps = con.prepareStatement(query);
        ResultSet rs = ps.executeQuery();

        DefaultTableModel model = new DefaultTableModel();
        model.addColumn("Stock ID");
        model.addColumn("Stock Name");
        model.addColumn("Holder");
        model.addColumn("Current Price");
        model.addColumn("Previous Price");
        model.addColumn("Change (%)");

        while (rs.next()) {
            Vector<Object> row = new Vector<>();
            row.add(rs.getInt("id"));
            row.add(rs.getString("name"));
            row.add(rs.getString("holder"));
            double current = rs.getDouble("current_price");
            double previous = rs.getDouble("previous_price");
            row.add(current);
            row.add(previous);
            double change = (previous == 0) ? 0 : ((current - previous) / previous) * 100;
            row.add(String.format("%.2f%%", change));
            model.addRow(row);
        }

        table.setModel(model);

    } catch (SQLException e) {
        e.printStackTrace();
    }

    contentPanel.revalidate();
    contentPanel.repaint();
}



    // ==================== My Stocks ====================
    private void showStocksPanel() {
        contentPanel.removeAll();
        JTable table = new JTable();
        JScrollPane scroll = new JScrollPane(table);
        contentPanel.add(scroll, BorderLayout.CENTER);

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT s.id, s.name, s.price FROM Stocks s WHERE s.stock_holder_id = ?")) {
            ps.setInt(1, user.getId());
            ResultSet rs = ps.executeQuery();

            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("Stock ID");
            model.addColumn("Stock Name");
            model.addColumn("Price");

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id"));
                row.add(rs.getString("name"));
                row.add(rs.getDouble("price"));
                model.addRow(row);
            }
            table.setModel(model);

        } catch (SQLException e) { e.printStackTrace(); }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // ==================== Transactions ====================
    private void showTransactionsPanel() {
        contentPanel.removeAll();
        JTable table = new JTable();
        JScrollPane scroll = new JScrollPane(table);
        contentPanel.add(scroll, BorderLayout.CENTER);

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT t.id, s.name, t.quantity, t.transaction_type, t.transaction_date " +
                     "FROM Transactions t JOIN Stocks s ON t.stock_id=s.id " +
                     "WHERE s.stock_holder_id=?")) {
            ps.setInt(1, user.getId());
            ResultSet rs = ps.executeQuery();

            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("Transaction ID");
            model.addColumn("Stock Name");
            model.addColumn("Quantity");
            model.addColumn("Type");
            model.addColumn("Date");

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id"));
                row.add(rs.getString("name"));
                row.add(rs.getInt("quantity"));
                row.add(rs.getString("transaction_type"));
                row.add(rs.getDate("transaction_date"));
                model.addRow(row);
            }
            table.setModel(model);

        } catch (SQLException e) { e.printStackTrace(); }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // ==================== Deals ====================
    private void showDealsPanel() {
        contentPanel.removeAll();
        JTable table = new JTable();
        JScrollPane scroll = new JScrollPane(table);
        contentPanel.add(scroll, BorderLayout.CENTER);

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT d.id, s.name, d.quantity, d.order_type, d.status, d.order_date " +
                     "FROM Deals d JOIN Stocks s ON d.stock_id=s.id " +
                     "WHERE s.stock_holder_id=?")) {
            ps.setInt(1, user.getId());
            ResultSet rs = ps.executeQuery();

            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("Deal ID");
            model.addColumn("Stock Name");
            model.addColumn("Quantity");
            model.addColumn("Order Type");
            model.addColumn("Status");
            model.addColumn("Date");

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id"));
                row.add(rs.getString("name"));
                row.add(rs.getInt("quantity"));
                row.add(rs.getString("order_type"));
                row.add(rs.getString("status"));
                row.add(rs.getDate("order_date"));
                model.addRow(row);
            }
            table.setModel(model);

        } catch (SQLException e) { e.printStackTrace(); }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // ==================== Stock Requests (AdminActions) ====================
    private void showStockRequestsPanel() {
        contentPanel.removeAll();
        JPanel root = new JPanel(new BorderLayout());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addReqBtn = new JButton("Request New Stock");
        JButton updateReqBtn = new JButton("Request Price Update");
        JButton refreshBtn = new JButton("Refresh");
        actions.add(addReqBtn);
        actions.add(updateReqBtn);
        actions.add(refreshBtn);
        root.add(actions, BorderLayout.NORTH);

        JTable table = new JTable();
        JScrollPane scroll = new JScrollPane(table);
        root.add(scroll, BorderLayout.CENTER);

        Runnable loadRequests = () -> {
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(
                         "SELECT id, action_description, action_date, admin_id " +
                         "FROM AdminActions " +
                         "WHERE action_description LIKE ? AND admin_id IS NULL " +
                         "ORDER BY action_date DESC")) {
                ps.setString(1, "%HolderID=" + user.getId() + "%");
                ResultSet rs = ps.executeQuery();

                DefaultTableModel model = new DefaultTableModel();
                model.addColumn("ID");
                model.addColumn("Description");
                model.addColumn("Date");
                model.addColumn("Admin ID");

                while (rs.next()) {
                    Vector<Object> row = new Vector<>();
                    row.add(rs.getInt("id"));
                    row.add(rs.getString("action_description"));
                    row.add(rs.getTimestamp("action_date"));
                    row.add(rs.getObject("admin_id"));
                    model.addRow(row);
                }
                table.setModel(model);
            } catch (SQLException e) { e.printStackTrace(); }
        };

        addReqBtn.addActionListener(e -> {
            JTextField nameField = new JTextField();
            JTextField priceField = new JTextField();

            JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
            panel.add(new JLabel("New Stock Name:")); panel.add(nameField);
            panel.add(new JLabel("Initial Price:"));   panel.add(priceField);

            int result = JOptionPane.showConfirmDialog(this, panel, "Request New Stock", JOptionPane.OK_CANCEL_OPTION);
            if (result == JOptionPane.OK_OPTION) {
                try {
                    String stockName = nameField.getText().trim();
                    double price = Double.parseDouble(priceField.getText().trim());

                    try (Connection con = DBConnection.getConnection();
                         PreparedStatement ps = con.prepareStatement(
                                 "INSERT INTO AdminActions(admin_id, action_description, action_date) VALUES (?, ?, NOW())")) {
                        ps.setNull(1, java.sql.Types.INTEGER);
                        ps.setString(2, "Stock Add Request | HolderID=" + user.getId() + " | Name=" + stockName + " | Price=" + price);
                        ps.executeUpdate();
                        logSystem("Requested NEW stock add: " + stockName + " @ " + price);
                        JOptionPane.showMessageDialog(this, "Add request sent to Admin.");
                        loadRequests.run();
                    }
                } catch (NumberFormatException nfe) {
                    JOptionPane.showMessageDialog(this, "Invalid initial price.");
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        });

        updateReqBtn.addActionListener(e -> requestPriceUpdateViaAdminActions());

        refreshBtn.addActionListener(e2 -> loadRequests.run());

        contentPanel.add(root, BorderLayout.CENTER);
        loadRequests.run();
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void requestPriceUpdateViaAdminActions() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT id, name, price FROM Stocks WHERE stock_holder_id=? ORDER BY name")) {
            ps.setInt(1, user.getId());
            ResultSet rs = ps.executeQuery();

            java.util.List<String> items = new java.util.ArrayList<>();
            java.util.List<Integer> ids = new java.util.ArrayList<>();
            java.util.List<Double> prices = new java.util.ArrayList<>();
            while (rs.next()) {
                ids.add(rs.getInt("id"));
                items.add(rs.getString("name"));
                prices.add(rs.getDouble("price"));
            }
            if (items.isEmpty()) {
                JOptionPane.showMessageDialog(this, "You have no stocks in market yet.");
                return;
            }

            JComboBox<String> stockBox = new JComboBox<>(items.toArray(new String[0]));
            JTextField oldField = new JTextField();
            JTextField newField = new JTextField();

            stockBox.addActionListener(ev -> {
                int idx = stockBox.getSelectedIndex();
                if (idx >= 0) oldField.setText(String.valueOf(prices.get(idx)));
            });
            oldField.setText(String.valueOf(prices.get(0)));

            JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
            panel.add(new JLabel("Select Stock:")); panel.add(stockBox);
            panel.add(new JLabel("Old Price:"));    panel.add(oldField);
            panel.add(new JLabel("New Price:"));    panel.add(newField);

            int result = JOptionPane.showConfirmDialog(this, panel, "Request Price Update", JOptionPane.OK_CANCEL_OPTION);
            if (result == JOptionPane.OK_OPTION) {
                try {
                    int idx = stockBox.getSelectedIndex();
                    int stockId = ids.get(idx);
                    String stockName = items.get(idx);
                    double oldP = Double.parseDouble(oldField.getText().trim());
                    double newP = Double.parseDouble(newField.getText().trim());

                    try (PreparedStatement insert = con.prepareStatement(
                            "INSERT INTO AdminActions(admin_id, action_description, action_date) VALUES (?, ?, NOW())")) {
                        insert.setNull(1, java.sql.Types.INTEGER);
                        insert.setString(2, "Stock Update Request | HolderID=" + user.getId() +
                                " | StockID=" + stockId + " | Name=" + stockName + " | OldPrice=" + oldP + " | NewPrice=" + newP);
                        insert.executeUpdate();
                        logSystem("Requested PRICE UPDATE: " + stockName + " " + oldP + " → " + newP);
                        JOptionPane.showMessageDialog(this, "Update request sent to Admin.");
                        showStockRequestsPanel(); // refresh panel
                    }
                } catch (NumberFormatException nfe) {
                    JOptionPane.showMessageDialog(this, "Invalid price values.");
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ==================== Stock Tracking ====================
    private void showStockTrackingPanel() {
    contentPanel.removeAll();
    JTable table = new JTable();
    JScrollPane scroll = new JScrollPane(table);
    contentPanel.add(scroll, BorderLayout.CENTER);

    try (Connection con = DBConnection.getConnection()) {
        String query = "SELECT s.name, h.old_price, h.new_price, h.change_date " +
                       "FROM StockPriceHistory h " +
                       "JOIN Stocks s ON h.stock_id = s.id " +
                       "WHERE s.stock_holder_id = ? " +
                       "ORDER BY h.change_date DESC";
        PreparedStatement ps = con.prepareStatement(query);
        ps.setInt(1, user.getId());
        ResultSet rs = ps.executeQuery();

        DefaultTableModel model = new DefaultTableModel();
        model.addColumn("Stock Name");
        model.addColumn("Old Price");
        model.addColumn("New Price");
        model.addColumn("Change Date");

        while (rs.next()) {
            Vector<Object> row = new Vector<>();
            row.add(rs.getString("name"));
            row.add(rs.getDouble("old_price"));
            row.add(rs.getDouble("new_price"));
            row.add(rs.getDate("change_date")); // use getDate() since it's DATE in DB
            model.addRow(row);
        }
        table.setModel(model);

    } catch (SQLException e) {
        e.printStackTrace();
    }

    contentPanel.revalidate();
    contentPanel.repaint();
}


    // ==================== Dividends ====================
   private void showDividendsPanel() {
    contentPanel.removeAll();
    JPanel root = new JPanel(new BorderLayout());

    // ===== Top Buttons =====
    JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
    JButton addDividendBtn = new JButton("Add Dividend");
    JButton updateDividendBtn = new JButton("Update Dividend");
    JButton refreshBtn = new JButton("Refresh");
    actions.add(addDividendBtn);
    actions.add(updateDividendBtn);
    actions.add(refreshBtn);
    root.add(actions, BorderLayout.NORTH);

    // ===== Table =====
    JTable table = new JTable();
    JScrollPane scroll = new JScrollPane(table);
    root.add(scroll, BorderLayout.CENTER);

    Runnable loadDividends = () -> {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT d.id, s.name, d.amount, d.dividend_date " +
                     "FROM Dividends d JOIN Stocks s ON d.stock_id=s.id " +
                     "WHERE s.stock_holder_id=? ORDER BY d.dividend_date DESC")) {
            ps.setInt(1, user.getId());
            ResultSet rs = ps.executeQuery();

            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("ID");
            model.addColumn("Stock Name");
            model.addColumn("Amount");
            model.addColumn("Date");

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id"));
                row.add(rs.getString("name"));
                row.add(rs.getDouble("amount"));
                row.add(rs.getDate("dividend_date"));
                model.addRow(row);
            }
            table.setModel(model);
        } catch (SQLException e) { e.printStackTrace(); }
    };

    // ===== Add Dividend =====
    addDividendBtn.addActionListener(e -> {
        try (Connection con = DBConnection.getConnection()) {
            // Load user's stocks
            PreparedStatement psStocks = con.prepareStatement(
                    "SELECT id, name FROM Stocks WHERE stock_holder_id=?");
            psStocks.setInt(1, user.getId());
            ResultSet rsStocks = psStocks.executeQuery();

            java.util.List<Integer> stockIds = new java.util.ArrayList<>();
            java.util.List<String> stockNames = new java.util.ArrayList<>();
            while (rsStocks.next()) {
                stockIds.add(rsStocks.getInt("id"));
                stockNames.add(rsStocks.getString("name"));
            }

            if (stockIds.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No stocks to add dividend.");
                return;
            }

            JComboBox<String> stockBox = new JComboBox<>(stockNames.toArray(new String[0]));
            JTextField amountField = new JTextField();
            JTextField dateField   = new JTextField("YYYY-MM-DD");

            JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
            panel.add(new JLabel("Select Stock:")); panel.add(stockBox);
            panel.add(new JLabel("Dividend per Share:")); panel.add(amountField);
            panel.add(new JLabel("Dividend Date:")); panel.add(dateField);

            int result = JOptionPane.showConfirmDialog(this, panel, "Add Dividend", JOptionPane.OK_CANCEL_OPTION);
            if (result == JOptionPane.OK_OPTION) {
                int idx = stockBox.getSelectedIndex();
                int stockId = stockIds.get(idx);
                double dividendAmount = Double.parseDouble(amountField.getText().trim());
                Date dividendDate = Date.valueOf(dateField.getText().trim());

                con.setAutoCommit(false);
                try {
                    // Get investors who bought the stock
                    PreparedStatement psInvestors = con.prepareStatement(
                            "SELECT user_id, SUM(quantity) AS totalShares FROM Transactions " +
                            "WHERE stock_id=? AND transaction_type='Buy' GROUP BY user_id");
                    psInvestors.setInt(1, stockId);
                    ResultSet rsInvestors = psInvestors.executeQuery();

                    double totalPaid = 0;
                    while (rsInvestors.next()) {
                        int investorId = rsInvestors.getInt("user_id");
                        int shares = rsInvestors.getInt("totalShares");
                        double total = shares * dividendAmount;

                        // Add to investor wallet
                        PreparedStatement psWallet = con.prepareStatement(
                                "UPDATE Wallets SET balance = balance + ? WHERE user_id=?");
                        psWallet.setDouble(1, total);
                        psWallet.setInt(2, investorId);
                        psWallet.executeUpdate();

                        // Insert into Dividends
                        PreparedStatement psDiv = con.prepareStatement(
                                "INSERT INTO Dividends(stock_id, user_id, amount, dividend_date) VALUES (?, ?, ?, ?)");
                        psDiv.setInt(1, stockId);
                        psDiv.setInt(2, investorId);
                        psDiv.setDouble(3, total);
                        psDiv.setDate(4, dividendDate);
                        psDiv.executeUpdate();

                        totalPaid += total;
                    }

                    // Deduct from stock holder wallet
                    PreparedStatement psHolder = con.prepareStatement(
                            "UPDATE Wallets SET balance = balance - ? WHERE user_id=?");
                    psHolder.setDouble(1, totalPaid);
                    psHolder.setInt(2, user.getId());
                    psHolder.executeUpdate();

                    con.commit();
                    loadWallet();
                    JOptionPane.showMessageDialog(this, "Dividend added successfully!");
                    logSystem("Dividend added for stock ID " + stockId + ", total paid: " + totalPaid);
                    loadDividends.run();
                } catch (SQLException ex) {
                    con.rollback();
                    throw ex;
                } finally {
                    con.setAutoCommit(true);
                }
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    });

    // ===== Update Dividend =====
    updateDividendBtn.addActionListener(e -> {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a dividend row to update.");
            return;
        }
        int dividendId = (int) table.getValueAt(selectedRow, 0);
        double oldAmount = (double) table.getValueAt(selectedRow, 2);

        String newAmountStr = JOptionPane.showInputDialog(this, "Enter new dividend amount:", oldAmount);
        if (newAmountStr == null || newAmountStr.trim().isEmpty()) return;
        double newAmount = Double.parseDouble(newAmountStr.trim());

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                // Get dividend info
                PreparedStatement psDiv = con.prepareStatement(
                        "SELECT stock_id, user_id FROM Dividends WHERE id=?");
                psDiv.setInt(1, dividendId);
                ResultSet rsDiv = psDiv.executeQuery();
                if (rsDiv.next()) {
                    int stockId = rsDiv.getInt("stock_id");
                    int investorId = rsDiv.getInt("user_id");
                    double diff = newAmount - oldAmount;

                    // Update investor wallet
                    PreparedStatement psWallet = con.prepareStatement(
                            "UPDATE Wallets SET balance = balance + ? WHERE user_id=?");
                    psWallet.setDouble(1, diff);
                    psWallet.setInt(2, investorId);
                    psWallet.executeUpdate();

                    // Update stock holder wallet
                    PreparedStatement psHolder = con.prepareStatement(
                            "UPDATE Wallets SET balance = balance - ? WHERE user_id=?");
                    psHolder.setDouble(1, diff);
                    psHolder.setInt(2, user.getId());
                    psHolder.executeUpdate();

                    // Update Dividends table
                    PreparedStatement psUpdate = con.prepareStatement(
                            "UPDATE Dividends SET amount=? WHERE id=?");
                    psUpdate.setDouble(1, newAmount);
                    psUpdate.setInt(2, dividendId);
                    psUpdate.executeUpdate();

                    con.commit();
                    loadWallet();
                    JOptionPane.showMessageDialog(this, "Dividend updated successfully!");
                    logSystem("Dividend updated for ID " + dividendId + ", change: " + diff);
                    loadDividends.run();
                }
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    });

    refreshBtn.addActionListener(ev -> loadDividends.run());

    contentPanel.add(root, BorderLayout.CENTER);
    loadDividends.run();
    contentPanel.revalidate();
    contentPanel.repaint();
}

}
