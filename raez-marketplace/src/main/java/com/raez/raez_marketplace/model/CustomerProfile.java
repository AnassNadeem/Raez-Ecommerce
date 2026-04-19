package com.raez.raez_marketplace.model;

public class CustomerProfile {

    private int    id;
    private int    userId;
    private String phone;
    private String address;
    private String idCardPath;

    // ── Constructors ──────────────────────────────────────────
    public CustomerProfile() {}

    public CustomerProfile(int id, int userId, String phone, String address) {
        this.id      = id;
        this.userId  = userId;
        this.phone   = phone;
        this.address = address;
    }

    // ── Getters & Setters ─────────────────────────────────────
    public int    getId()                       { return id;             }
    public void   setId(int id)                 { this.id = id;          }

    public int    getUserId()                   { return userId;         }
    public void   setUserId(int userId)         { this.userId = userId;  }

    public String getPhone()                    { return phone;          }
    public void   setPhone(String phone)        { this.phone = phone;    }

    public String getAddress()                  { return address;        }
    public void   setAddress(String address)    { this.address = address;}

    public String getIdCardPath()               { return idCardPath;     }
    public void   setIdCardPath(String path)    { this.idCardPath = path;}

    // Returns just the filename from the full path
    public String getIdCardFileName() {
        if (idCardPath == null || idCardPath.isEmpty()) return "No ID card uploaded";
        java.io.File file = new java.io.File(idCardPath);
        return file.getName();
    }

    @Override
    public String toString() {
        return "CustomerProfile{userId=" + userId +
               ", phone='" + phone + "', address='" + address +
               "', idCardPath='" + idCardPath + "'}";
    }
}