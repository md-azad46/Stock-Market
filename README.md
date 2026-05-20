# Stock-Market

---

```markdown
# 📊 Stock Market Trading System

[![Java](https://img.shields.io/badge/Java-17-blue.svg)](https://www.oracle.com/java/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-orange.svg)](https://www.mysql.com/)
[![Swing](https://img.shields.io/badge/GUI-Swing-green.svg)](https://docs.oracle.com/javase/tutorial/uiswing/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

## 🎯 Project Overview

A **complete Desktop-based Stock Trading System** built with Java Swing and MySQL. This application simulates a real-world stock exchange where **Admins**, **Stock Holders**, and **Investors** can interact, trade stocks, manage wallets, and distribute dividends.

> ⚡ **Live Demo:** *Run locally using Java Swing GUI*

---

## 📸 Screenshots

| Login Screen | Admin Dashboard | Investor Dashboard |
|--------------|----------------|---------------------|
| *Login Interface* | *Admin Controls* | *Trading Interface* |

---

## ✨ Features

### 🔐 Authentication System
- Secure Login & Registration
- Role-based Access Control (Admin, Stock Holder, Investor)
- Session Management

### 👑 Admin Dashboard
- ✅ **User Management** - Add/Update/Delete users
- ✅ **Stock Management** - Add/Update/Delete stocks
- ✅ **Deal Management** - Approve/Reject buy/sell requests
- ✅ **System Logs** - Track all user activities

### 🏢 Stock Holder Dashboard
- ✅ **My Stocks** - View and manage own stocks
- ✅ **Stock Requests** - Request new stock issuance
- ✅ **Price Updates** - Request stock price changes
- ✅ **Dividends** - Distribute profits to investors
- ✅ **Wallet** - Top-up and check balance
- ✅ **Transaction History** - View all stock transactions

### 👨‍💼 Investor Dashboard
- ✅ **Market View** - Browse available stocks with live prices
- ✅ **Buy Stocks** - Purchase stocks using wallet balance
- ✅ **Sell Stocks** - Sell owned stocks from portfolio
- ✅ **My Portfolio** - Track owned stocks and profit/loss
- ✅ **My Deals** - View pending and completed orders
- ✅ **Dividends** - Receive company dividends
- ✅ **Wallet** - Add funds and check balance

### 💰 Financial Features
- ✅ **Virtual Wallet System** - Manage digital money
- ✅ **Real-time Balance Updates**
- ✅ **Transaction Recording** - Complete history of all trades
- ✅ **Dividend Distribution** - Automatic profit sharing
- ✅ **Price Tracking** - Historical price changes

---

## 🏗️ System Architecture

```
┌─────────────────────────────────────────────────────────┐
│                    UI LAYER (Java Swing)                 │
│            LoginFrame, AdminDashboard, etc.             │
└─────────────────────────────────────────────────────────┘
                            ⬇️
┌─────────────────────────────────────────────────────────┐
│                   LOGIC LAYER (DAO Pattern)              │
│         UserDAO, StockDAO, TransactionDAO, etc.         │
└─────────────────────────────────────────────────────────┘
                            ⬇️
┌─────────────────────────────────────────────────────────┐
│                  DATABASE LAYER (MySQL)                  │
│            Users, Stocks, Wallets, Transactions          │
└─────────────────────────────────────────────────────────┘
```

---

## 👥 User Roles & Permissions

| Feature | Admin | Stock Holder | Investor |
|---------|-------|--------------|----------|
| Manage Users | ✅ | ❌ | ❌ |
| Manage Stocks | ✅ | ✅ (Own only) | ❌ |
| Buy Stocks | ❌ | ❌ | ✅ |
| Sell Stocks | ❌ | ❌ | ✅ |
| Request New Stock | ❌ | ✅ | ❌ |
| Distribute Dividends | ❌ | ✅ | ❌ |
| Receive Dividends | ❌ | ❌ | ✅ |
| View System Logs | ✅ | ❌ | ❌ |
| Wallet Management | ❌ | ✅ | ✅ |

---

## 🗄️ Database Schema

```sql
stock_market/
├── Users          - User information (id, username, password, role)
├── Stocks         - Stock details (id, name, price, stock_holder_id)
├── Wallets        - User wallet balances (user_id, balance)
├── Transactions   - Trade history (user_id, stock_id, quantity, type, date)
├── Deals          - Pending buy/sell requests (status, order_type)
├── Dividends      - Dividend records (stock_id, user_id, amount, date)
├── StockPriceHistory - Price change tracking
└── SystemLogs     - User activity logs
```

---

## 🛠️ Technologies Used

| Technology | Version | Purpose |
|------------|---------|---------|
| **Java** | 17 | Core programming language |
| **Java Swing** | - | GUI framework |
| **MySQL** | 8.0 | Database management |
| **JDBC** | - | Database connectivity |
| **NetBeans** | 20 | IDE (optional) |

---

## 📥 Installation Guide

### Prerequisites

- ✅ Java JDK 17 or higher
- ✅ MySQL Server 8.0 (or XAMPP/WAMP)
- ✅ MySQL Connector JAR file
- ✅ Git (optional, for cloning)

### Step 1: Clone the Repository

```bash
git clone https://github.com/md-azad46/Stock-Market.git
cd Stock-Market
```

### Step 2: Setup Database

1. Open **phpMyAdmin** or MySQL command line
2. Create database:
```sql
CREATE DATABASE stock_market;
USE stock_market;
```

3. Run the provided SQL script to create tables
4. Insert default users:
```sql
INSERT INTO Users (username, password, role) VALUES 
('admin', '123', 'Admin'),
('holder1', '123', 'Stock Holder'),
('investor1', '123', 'Investor');
```

### Step 3: Configure Database Connection

Update `DBConnection.java` with your MySQL credentials:
```java
private static final String URL = "jdbc:mysql://localhost:3306/stock_market";
private static final String USER = "root";
private static final String PASS = "";
```

### Step 4: Add MySQL Connector

- Download `mysql-connector-j-8.0.33.jar`
- Add it to your project's classpath

### Step 5: Run the Application

```bash
# Compile
javac -cp "mysql-connector-j-8.0.33.jar;." src/stackHolder/*.java

# Run
java -cp "mysql-connector-j-8.0.33.jar;src" stackHolder.LoginFrame
```

---

## 🔑 Default Login Credentials

| Role | Username | Password |
|------|----------|----------|
| 👑 **Admin** | `admin` | `123` |
| 🏢 **Stock Holder** | `holder1` | `123` |
| 👨‍💼 **Investor** | `investor1` | `123` |

---

## 🎮 How to Use

### For Admin:
1. Login with `admin/123`
2. Navigate through tabs (Users, Stocks, Deals, Logs)
3. Add/Update/Delete users and stocks
4. Approve or reject buy/sell requests
5. Monitor system activity

### For Stock Holder:
1. Login with `holder1/123`
2. View your stocks in "My Stocks"
3. Request new stock issuance
4. Request price updates for existing stocks
5. Distribute dividends to investors
6. Top-up wallet for transactions

### For Investor:
1. Login with `investor1/123`
2. Browse market and buy stocks
3. Check portfolio in "My Stocks"
4. Sell stocks for profit
5. Receive dividends automatically
6. Track all deals and transactions

---

## 📊 Workflow Example

### Buying a Stock:
```
Investor → Market → Select Stock → Enter Quantity 
    → Check Wallet Balance → Place Buy Request 
    → Admin Approves → Stock Added to Portfolio 
    → Money Deducted from Wallet
```

### Selling a Stock:
```
Investor → My Stocks → Select Stock → Enter Quantity 
    → Place Sell Request → Admin Approves 
    → Stock Removed from Portfolio 
    → Money Added to Wallet
```

### Distributing Dividends:
```
Stock Holder → Dividends → Select Stock 
    → Enter Amount per Share → System Calculates 
    → Deduct from Holder's Wallet 
    → Add to All Investors' Wallets
```

---

## 📁 Project Structure

```
Stock-Market/
├── src/
│   └── stackHolder/
│       ├── LoginFrame.java          # Login UI
│       ├── AdminDashboard.java      # Admin panel
│       ├── StockHolderDashboard.java # Stock holder panel
│       ├── InvestorDashboard.java   # Investor panel
│       ├── RegisterFrame.java       # Registration UI
│       ├── DBConnection.java        # Database connection
│       ├── User.java                # User model
│       ├── UserDAO.java             # User CRUD operations
│       ├── Stock.java               # Stock model
│       ├── StockDAO.java            # Stock CRUD operations
│       ├── Transaction.java         # Transaction model
│       ├── TransactionDAO.java      # Transaction operations
│       ├── Wallet.java              # Wallet model
│       └── Utils.java               # Utility functions
├── README.md                         # Project documentation
└── build.xml                         # NetBeans build file
```

---

## 🚀 Future Enhancements

- [ ] Add real-time stock price charts (JFreeChart)
- [ ] Implement email notifications for deals
- [ ] Add stock market news feed
- [ ] Mobile app version (Android/iOS)
- [ ] Add more advanced technical analysis tools
- [ ] Implement stop-loss and limit orders
- [ ] Add multi-language support
- [ ] Export reports as PDF/Excel

---

## 🤝 Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

## 📞 Contact

**Developer:** Md. Azad  
**GitHub:** [github.com/md-azad46](https://github.com/md-azad46)  
**Project Link:** [github.com/md-azad46/Stock-Market](https://github.com/md-azad46/Stock-Market)

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## ⭐ Show Your Support

If you found this project helpful, please give it a ⭐ on GitHub!

---

## 🙏 Acknowledgments

- Java Swing documentation
- MySQL community
- All contributors and testers

---

**Made with ❤️ by Md. Azad**
```

---
ি আপনার GitHub রিপোজিটরিতে যোগ করুন। আপনার প্রজেক্ট এখন **পেশাদার** দেখাবে! 🚀
