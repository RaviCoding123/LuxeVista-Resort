package extended.ui.myfoodapp.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import extended.ui.myfoodapp.data.Booking;

import java.util.ArrayList;

public class DBHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "resort.db";
    public static final int DB_VERSION = 4; // bumped version for schema change

    public static final String T_BOOKINGS = "bookings";
    public static final String T_USERS = "users";
    public static final String T_CONTACTS = "contacts";  // ✅ NEW

    public DBHelper(Context ctx) {
        super(ctx, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // BOOKINGS table
        String createBookings = "CREATE TABLE " + T_BOOKINGS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT," +
                "phone TEXT," +
                "email TEXT," +
                "roomType TEXT," +
                "service TEXT," +
                "checkIn TEXT," +
                "checkOut TEXT," +
                "guests INTEGER," +
                "notes TEXT," +
                "createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")";
        db.execSQL(createBookings);

        // USERS table
        String createUsers = "CREATE TABLE " + T_USERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "fullname TEXT," +
                "email TEXT UNIQUE," +
                "password TEXT," +
                "profilePic BLOB" +
                ")";
        db.execSQL(createUsers);

        // ✅ CONTACTS table
        String createContacts = "CREATE TABLE " + T_CONTACTS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT," +
                "email TEXT," +
                "message TEXT," +
                "createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")";
        db.execSQL(createContacts);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + T_BOOKINGS);
        db.execSQL("DROP TABLE IF EXISTS " + T_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + T_CONTACTS); // ✅ DROP contacts on upgrade
        onCreate(db);
    }

    // ---------- USERS ----------

    public boolean registerUser(String fullname, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("fullname", fullname);
        cv.put("email", email);
        cv.put("password", password);

        long result = db.insert(T_USERS, null, cv);
        return result != -1;
    }

    public boolean registerUser(String fullname, String email, String password, byte[] profilePic) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("fullname", fullname);
        cv.put("email", email);
        cv.put("password", password);
        cv.put("profilePic", profilePic);

        long result = db.insert(T_USERS, null, cv);
        return result != -1;
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + T_USERS + " WHERE email=? AND password=?",
                new String[]{email, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public Cursor getUserByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + T_USERS + " WHERE email=?", new String[]{email});
    }

    // ---------- BOOKINGS ----------

    public long insertBooking(Booking b) {
        SQLiteDatabase db = null;
        long newId = -1;
        try {
            db = this.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put("name", b.name);
            cv.put("phone", b.phone);
            cv.put("email", b.email);
            cv.put("roomType", b.roomType);
            cv.put("service", b.service);
            cv.put("checkIn", b.checkIn);
            cv.put("checkOut", b.checkOut);
            cv.put("guests", b.guests);
            cv.put("notes", b.notes);
            newId = db.insert(T_BOOKINGS, null, cv);
        } finally {
            if (db != null) {
                // SQLiteOpenHelper manages DB closing
            }
        }
        return newId;
    }

    public ArrayList<Booking> getAllBookings() {
        ArrayList<Booking> list = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor c = null;
        try {
            db = this.getReadableDatabase();
            c = db.rawQuery("SELECT * FROM " + T_BOOKINGS + " ORDER BY id DESC", null);
            if (c != null && c.moveToFirst()) {
                do {
                    Booking b = new Booking();
                    b.id = c.getLong(c.getColumnIndexOrThrow("id"));
                    b.name = c.getString(c.getColumnIndexOrThrow("name"));
                    b.phone = c.getString(c.getColumnIndexOrThrow("phone"));
                    b.email = c.getString(c.getColumnIndexOrThrow("email"));
                    b.roomType = c.getString(c.getColumnIndexOrThrow("roomType"));
                    b.service = c.getString(c.getColumnIndexOrThrow("service"));
                    b.checkIn = c.getString(c.getColumnIndexOrThrow("checkIn"));
                    b.checkOut = c.getString(c.getColumnIndexOrThrow("checkOut"));
                    b.guests = c.getInt(c.getColumnIndexOrThrow("guests"));
                    b.notes = c.getString(c.getColumnIndexOrThrow("notes"));
                    list.add(b);
                } while (c.moveToNext());
            }
        } finally {
            if (c != null) c.close();
        }
        return list;
    }

    public boolean deleteBooking(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(T_BOOKINGS, "id=?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    // ---------- CONTACT MESSAGES ----------

    public boolean insertContactMessage(String name, String email, String message) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("email", email);
        cv.put("message", message);
        long result = db.insert(T_CONTACTS, null, cv);
        return result != -1;
    }

    // (Optional) Get all contact messages
    public Cursor getAllContactMessages() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + T_CONTACTS + " ORDER BY id DESC", null);
    }
}
