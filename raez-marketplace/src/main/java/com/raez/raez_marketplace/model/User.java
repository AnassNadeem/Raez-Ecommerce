package com.raez.raez_marketplace.model;

public class User {

    private int    id;
    private String name;
    private String email;
    private String passwordHash;
    private String role;
    private String status;
    private String createdAt;
    private String customerCode;

    // ── Constructors ──────────────────────────────────────────
    public User() {}

    public User(int id, String name, String email,
                String passwordHash, String role, String status) {
        this.id           = id;
        this.name         = name;
        this.email        = email;
        this.passwordHash = passwordHash;
        this.role         = role;
        this.status       = status;
    }

    // ── Getters & Setters ─────────────────────────────────────
    public int    getId()                      { return id;           }
    public void   setId(int id)                { this.id = id;        }

    public String getName()                    { return name;         }
    public void   setName(String name)         { this.name = name;    }

    public String getEmail()                   { return email;        }
    public void   setEmail(String email)       { this.email = email;  }

    public String getPasswordHash()            { return passwordHash; }
    public void   setPasswordHash(String p)    { this.passwordHash=p; }

    public String getRole()                    { return role;         }
    public void   setRole(String role)         { this.role = role;    }

    public String getStatus()                  { return status;       }
    public void   setStatus(String status)     { this.status = status;}

    public String getCreatedAt()               { return createdAt;    }
    public void   setCreatedAt(String c)       { this.createdAt = c;  }

    public String getCustomerCode()            { return customerCode; }
    public void   setCustomerCode(String c)    { this.customerCode=c; }

    // ── Helper methods ────────────────────────────────────────
    public boolean isActive()      { return "ACTIVE".equals(status);      }
    public boolean isCustomer()    { return "CUSTOMER".equals(role);      }
    public boolean isStaff()       { return "STAFF".equals(role);         }
    public boolean isSuperAdmin()  { return "SUPER_ADMIN".equals(role);   }

    // Returns customer code if available, otherwise generates from ID
    public String getDisplayId() {
        if (customerCode != null && !customerCode.isEmpty()) {
            return customerCode;
        }
        return String.format("CUST-%03d", id);
    }

    @Override
    public String toString() {
        return "User{id=" + id + ", name='" + name + "', email='" + email +
               "', role='" + role + "', status='" + status +
               "', customerCode='" + customerCode + "'}";
    }
}