import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class InvestorDashboard extends JFrame {
    private User user;
    private JLabel walletLabel;
    private JPanel contentPanel;

    public InvestorDashboard(User user) {
        this.user = user;

        setTitle("Investor Dashboard");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        // ===== Top Bar =====
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topBar.setBackground(Color.LIGHT_GRAY);

        JLabel welcomeLabel = new JLabel("Welcome, " + user.getUsername() + " (Investor)");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        topBar.add(welcomeLabel);

        walletLabel = new JLabel(" | Wallet Balance: ");
        topBar.add(walletLabel);

        JButton marketBtn = new JButton("Market");
        JButton myStocksBtn = new JButton("My Stocks");
        JButton dealsBtn = new JButton("Deals");
        JButton topupBtn = new JButton("Top-up Wallet");
        JButton logoutBtn = new JButton("Logout");

        topBar.add(marketBtn);
        topBar.add(myStocksBtn);
        topBar.add(dealsBtn);
        topBar.add(topupBtn);
        topBar.add(logoutBtn);

        add(topBar, BorderLayout.NORTH);

        // ===== Content Panel =====
        contentPanel = new JPanel(new BorderLayout());
        add(contentPanel, BorderLayout.CENTER);

        // Load Wallet
        loadWallet();

        // ===== Button Actions =====
        marketBtn.addActionListener(e -> showMarketPanel());
        myStocksBtn.addActionListener(e -> showMyStocksPanel());
        dealsBtn.addActionListener(e -> showDealsPanel());
        topupBtn.addActionListener(e -> topupWallet());
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        // Default Panel
        showMarketPanel();
    }

    // ==================== Wallet ====================
    private void loadWallet() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT balance FROM Wallets WHERE user_id=?")) {
            ps.setInt(1, user.getId());
            ResultSet rs = ps.executeQuery();
            if(rs.next()) {
                walletLabel.setText(" | Wallet Balance: " + rs.getDouble("balance"));
            } else {
                walletLabel.setText(" | Wallet Balance: 0.0");
            }
        } catch(SQLException e) { e.printStackTrace(); }
    }

    private void topupWallet() {
        String amountStr = JOptionPane.showInputDialog(this,"Enter amount to add:");
        if(amountStr != null) {
            double amount = Double.parseDouble(amountStr);
            try(Connection con = DBConnection.getConnection()) {

                // Check if wallet exists
                PreparedStatement check = con.prepareStatement("SELECT balance FROM Wallets WHERE user_id=?");
                check.setInt(1, user.getId());
                ResultSet rs = check.executeQuery();

                if(rs.next()) {
                    // Wallet exists → update
                    PreparedStatement ps = con.prepareStatement(
                            "UPDATE Wallets SET balance = balance + ? WHERE user_id=?");
                    ps.setDouble(1, amount);
                    ps.setInt(2, user.getId());
                    ps.executeUpdate();
                } else {
                    // Wallet does not exist → insert new record
                    PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO Wallets(user_id, balance) VALUES(?,?)");
                    ps.setInt(1, user.getId());
                    ps.setDouble(2, amount);
                    ps.executeUpdate();
                }

                loadWallet(); // Update label immediately

            } catch(SQLException e) { 
                e.printStackTrace(); 
            }
        }
    }

    // ==================== Market Panel ====================
    private void showMarketPanel() {
        contentPanel.removeAll();

        JTable table = new JTable();
        JScrollPane scroll = new JScrollPane(table);
        contentPanel.add(scroll, BorderLayout.CENTER);

        JButton buyBtn = new JButton("Buy Stock");
        JButton sellBtn = new JButton("Sell Stock");
        JPanel btnPanel = new JPanel();
        btnPanel.add(buyBtn);
        btnPanel.add(sellBtn);
        contentPanel.add(btnPanel, BorderLayout.SOUTH);

        buyBtn.addActionListener(e -> buyStock(table));
        sellBtn.addActionListener(e -> sellStock(table));

        try(Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "SELECT s.id, s.name, s.price, u.username as holder, " +
                "(SELECT new_price FROM StockPriceHistory WHERE stock_id=s.id ORDER BY change_date DESC LIMIT 1) as lastPrice " +
                "FROM Stocks s JOIN Users u ON s.stock_holder_id=u.id")) {

            ResultSet rs = ps.executeQuery();
            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("ID");
            model.addColumn("Stock Name");
            model.addColumn("Price");
            model.addColumn("Holder");
            model.addColumn("Change");

            while(rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id"));
                row.add(rs.getString("name"));
                double price = rs.getDouble("price");
                row.add(price);
                row.add(rs.getString("holder"));

                double lastPrice = rs.getDouble("lastPrice");
                if(lastPrice==0) lastPrice = price;
                row.add(price > lastPrice ? "Up" : (price < lastPrice ? "Down" : "No Change"));

                model.addRow(row);
            }
            table.setModel(model);
        } catch(SQLException e){ e.printStackTrace(); }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // ==================== Buy/Sell ====================
    private void buyStock(JTable table) {
        int row = table.getSelectedRow();
        if(row < 0) { JOptionPane.showMessageDialog(this,"Select a stock first!"); return; }

        int stockId = (int)table.getValueAt(row, 0);
        double price = (double)table.getValueAt(row, 2);
        String qtyStr = JOptionPane.showInputDialog(this,"Enter quantity to buy:");
        if(qtyStr == null) return;

        int qty = Integer.parseInt(qtyStr);
        double totalCost = price * qty;

        try(Connection con = DBConnection.getConnection()) {
            // Check wallet balance
            PreparedStatement check = con.prepareStatement("SELECT balance FROM Wallets WHERE user_id=?");
            check.setInt(1,user.getId());
            ResultSet rs = check.executeQuery();
            if(rs.next()) {
                double balance = rs.getDouble("balance");
                if(balance < totalCost) {
                    JOptionPane.showMessageDialog(this,"Insufficient balance! Cannot place buy request.");
                    return; 
                }
            } else {
                JOptionPane.showMessageDialog(this,"Wallet not found! Cannot place request.");
                return;
            }

            // Deduct wallet immediately
            PreparedStatement updateWallet = con.prepareStatement(
                    "UPDATE Wallets SET balance = balance - ? WHERE user_id=?");
            updateWallet.setDouble(1,totalCost);
            updateWallet.setInt(2,user.getId());
            updateWallet.executeUpdate();
            loadWallet();

            // Insert into Deals table as pending buy request
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO Deals(user_id, stock_id, quantity, order_type, status, order_date) VALUES(?,?,?,?,?,NOW())");
            ps.setInt(1,user.getId());
            ps.setInt(2,stockId);
            ps.setInt(3,qty);
            ps.setString(4,"Buy");
            ps.setString(5,"Pending");
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,"Buy request sent to Admin! Amount deducted temporarily.");
        } catch(SQLException e){ 
            e.printStackTrace(); 
            JOptionPane.showMessageDialog(this,"Error occurred while placing request.");
        }
    }

    private void sellStock(JTable table) {
        int row = table.getSelectedRow();
        if(row<0) { JOptionPane.showMessageDialog(this,"Select a stock first!"); return; }

        int stockId = (int)table.getValueAt(row,0);
        String qtyStr = JOptionPane.showInputDialog(this,"Enter quantity to sell:");
        if(qtyStr == null) return;

        int qty = Integer.parseInt(qtyStr);

        try(Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO Deals(user_id, stock_id, quantity, order_type, status, order_date) VALUES(?,?,?,?,?,NOW())");
            ps.setInt(1,user.getId());
            ps.setInt(2,stockId);
            ps.setInt(3,qty);
            ps.setString(4,"Sell");
            ps.setString(5,"Pending");
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,"Sell request sent to Admin for approval!");
        } catch(SQLException e){ e.printStackTrace(); }
    }

    // ==================== My Stocks Panel ====================
  private void showMyStocksPanel() {
    contentPanel.removeAll();

    JTable table = new JTable();
    JScrollPane scroll = new JScrollPane(table);
    contentPanel.add(scroll, BorderLayout.CENTER);

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(
             "SELECT s.id, s.name, s.price AS current_price, " +
             "       (SELECT new_price FROM StockPriceHistory h WHERE h.stock_id=s.id ORDER BY change_date DESC LIMIT 1) AS previous_price, " +
             "       IFNULL(SUM(t.quantity),0) AS total_qty, " +
             "       IFNULL((SELECT SUM(d.amount) FROM Dividends d WHERE d.user_id=? AND d.stock_id=s.id),0) AS total_dividend " +
             "FROM Transactions t " +
             "JOIN Stocks s ON t.stock_id = s.id " +
             "WHERE t.user_id=? " +
             "GROUP BY s.id, s.name, s.price " +
             "ORDER BY s.name"
         )) {

        ps.setInt(1, user.getId()); // For Dividends sum
        ps.setInt(2, user.getId()); // For Transactions filter
        ResultSet rs = ps.executeQuery();

        DefaultTableModel model = new DefaultTableModel();
        model.addColumn("Stock Name");
        model.addColumn("Current Price");
        model.addColumn("Previous Price");
        model.addColumn("Change");
        model.addColumn("Quantity Owned");
        model.addColumn("Total Dividend");

        while (rs.next()) {
            Vector<Object> row = new Vector<>();
            row.add(rs.getString("name"));

            double currentPrice = rs.getDouble("current_price");
            double previousPrice = rs.getDouble("previous_price");
            row.add(currentPrice);
            row.add(previousPrice);

            String change;
            if(previousPrice==0) change = "No Change";
            else if(currentPrice > previousPrice) change = "Up";
            else if(currentPrice < previousPrice) change = "Down";
            else change = "No Change";
            row.add(change);

            row.add(rs.getInt("total_qty"));
            row.add(rs.getDouble("total_dividend"));

            model.addRow(row);
        }

        table.setModel(model);

    } catch (SQLException e) {
        e.printStackTrace();
    }

    contentPanel.revalidate();
    contentPanel.repaint();
}



    // ==================== Deals Panel ====================
    private void showDealsPanel() {
        contentPanel.removeAll();

        JTable table = new JTable();
        JScrollPane scroll = new JScrollPane(table);
        contentPanel.add(scroll, BorderLayout.CENTER);

        try(Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "SELECT d.id, s.name, d.quantity, d.order_type, d.status, d.order_date " +
                        "FROM Deals d JOIN Stocks s ON d.stock_id=s.id WHERE d.user_id=?")) {

            ps.setInt(1,user.getId());
            ResultSet rs = ps.executeQuery();

            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("ID");
            model.addColumn("Stock Name");
            model.addColumn("Quantity");
            model.addColumn("Order Type");
            model.addColumn("Status");
            model.addColumn("Order Date");

            while(rs.next()) {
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

        } catch(SQLException e){ e.printStackTrace(); }

        contentPanel.revalidate();
        contentPanel.repaint();
    }
}
