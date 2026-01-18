package com.example.myhotel.model;

public class User {
    private String uid;   // מזהה ייחודי של פיירבייס
    private String fname; // שם פרטי
    private String lname; // שם משפחה
    private String phone; // טלפון
    private String email; // אימייל
    private String pass;  // סיסמה

    // בנאי ריק (חובה בשביל פיירבייס!)
    public User() {
    }

    // בנאי מלא ליצירת משתמש חדש
    public User(String uid, String fname, String lname, String phone, String email, String pass) {
        this.uid = uid;
        this.fname = fname;
        this.lname = lname;
        this.phone = phone;
        this.email = email;
        this.pass = pass;
    }

    // פעולות Get ו-Set (חובה כדי שפיירבייס יוכל לקרוא ולכתוב)
    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getFname() { return fname; }
    public void setFname(String fname) { this.fname = fname; }

    public String getLname() { return lname; }
    public void setLname(String lname) { this.lname = lname; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPass() { return pass; }
    public void setPass(String pass) { this.pass = pass; }
}