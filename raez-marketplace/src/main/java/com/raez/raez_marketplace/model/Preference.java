package com.raez.raez_marketplace.model;

public class Preference {

    private int    id;
    private int    userId;
    private String preferredCategories;
    private String deliveryNotes;

    // ── Constructors ──────────────────────────────────────────
    public Preference() {}

    public Preference(int id, int userId,
                      String preferredCategories, String deliveryNotes) {
        this.id                   = id;
        this.userId               = userId;
        this.preferredCategories  = preferredCategories;
        this.deliveryNotes        = deliveryNotes;
    }

    // ── Getters & Setters ─────────────────────────────────────
    public int    getId()                           { return id;                      }
    public void   setId(int id)                     { this.id = id;                   }

    public int    getUserId()                       { return userId;                  }
    public void   setUserId(int userId)             { this.userId = userId;           }

    public String getPreferredCategories()          { return preferredCategories;     }
    public void   setPreferredCategories(String c)  { this.preferredCategories = c;   }

    public String getDeliveryNotes()                { return deliveryNotes;           }
    public void   setDeliveryNotes(String d)        { this.deliveryNotes = d;         }

    @Override
    public String toString() {
        return "Preference{userId=" + userId +
               ", categories='" + preferredCategories +
               "', deliveryNotes='" + deliveryNotes + "'}";
    }
}
