package com.raez.raez_marketplace.model;

public class Order {

    private int    id;
    private int    userId;
    private String orderDate;
    private String status;
    private double totalAmount;

    // For display — joined from product table
    private String productName;

    // ── Constructors ──────────────────────────────────────────
    public Order() {}

    public Order(int id, int userId, String orderDate,
                 String status, double totalAmount) {
        this.id          = id;
        this.userId      = userId;
        this.orderDate   = orderDate;
        this.status      = status;
        this.totalAmount = totalAmount;
    }

    public Order(int id, int userId, String orderDate,
                 String status, double totalAmount, String productName) {
        this(id, userId, orderDate, status, totalAmount);
        this.productName = productName;
    }

    // ── Getters & Setters ─────────────────────────────────────
    public int    getId()                        { return id;              }
    public void   setId(int id)                  { this.id = id;           }

    public int    getUserId()                    { return userId;          }
    public void   setUserId(int userId)          { this.userId = userId;   }

    public String getOrderDate()                 { return orderDate;       }
    public void   setOrderDate(String orderDate) { this.orderDate=orderDate;}

    public String getStatus()                    { return status;          }
    public void   setStatus(String status)       { this.status = status;   }

    public double getTotalAmount()               { return totalAmount;     }
    public void   setTotalAmount(double amount)  { this.totalAmount=amount;}

    public String getProductName()               { return productName;     }
    public void   setProductName(String p)       { this.productName = p;   }

    // ── Helper ────────────────────────────────────────────────
    public String getFormattedAmount() {
        return "$" + String.format("%,.2f", totalAmount);
    }

    @Override
    public String toString() {
        return "Order{id=" + id + ", userId=" + userId +
               ", status='" + status + "', amount=" + totalAmount + "}";
    }
}
