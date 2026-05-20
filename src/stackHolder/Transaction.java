import java.util.Date;

public class Transaction {
    private int id;
    private int userId;
    private String stockName;
    private int quantity;
    private String type;
    private Date date;

    public Transaction(int id, int userId, String stockName, int quantity, String type, Date date) {
        this.id = id;
        this.userId = userId;
        this.stockName = stockName;
        this.quantity = quantity;
        this.type = type;
        this.date = date;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getStockName() { return stockName; }
    public int getQuantity() { return quantity; }
    public String getType() { return type; }
    public Date getDate() { return date; }
}
