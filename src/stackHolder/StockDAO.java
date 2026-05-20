import java.sql.*;
import java.util.ArrayList;

public class StockDAO {

    public static ArrayList<Stock> getAllStocks() {
        ArrayList<Stock> stocks = new ArrayList<>();
        String sql = "SELECT * FROM Stocks";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                stocks.add(new Stock(rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("price")));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stocks;
    }
}
