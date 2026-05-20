import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    // Get all transactions for a specific user
    public static List<Transaction> getTransactionsByUser(int userId) {
        List<Transaction> transactions = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT t.id, t.user_id, s.name as stock_name, t.quantity, t.transaction_type, t.transaction_date " +
                             "FROM Transactions t JOIN Stocks s ON t.stock_id=s.id WHERE t.user_id=?"
             )) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while(rs.next()) {
                Transaction t = new Transaction(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getString("stock_name"),
                        rs.getInt("quantity"),
                        rs.getString("transaction_type"),
                        rs.getDate("transaction_date")
                );
                transactions.add(t);
            }
        } catch(SQLException e) {
            e.printStackTrace();
        }
        return transactions;
    }

    // Add a new transaction (buy/sell)
    public static boolean addTransaction(Transaction transaction, int stockId) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO Transactions(user_id, stock_id, quantity, transaction_type, transaction_date) " +
                             "VALUES(?,?,?,?,?)"
             )) {
            ps.setInt(1, transaction.getUserId());
            ps.setInt(2, stockId);
            ps.setInt(3, transaction.getQuantity());
            ps.setString(4, transaction.getType());
            ps.setDate(5, new java.sql.Date(transaction.getDate().getTime()));
            return ps.executeUpdate() > 0;
        } catch(SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Optional: Get transaction by ID
    public static Transaction getTransactionById(int id) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT t.id, t.user_id, s.name as stock_name, t.quantity, t.transaction_type, t.transaction_date " +
                             "FROM Transactions t JOIN Stocks s ON t.stock_id=s.id WHERE t.id=?"
             )) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if(rs.next()) {
                return new Transaction(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getString("stock_name"),
                        rs.getInt("quantity"),
                        rs.getString("transaction_type"),
                        rs.getDate("transaction_date")
                );
            }
        } catch(SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
