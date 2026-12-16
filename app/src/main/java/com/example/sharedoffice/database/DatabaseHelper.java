package com.example.sharedoffice.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // =========================================================
    // DATABASE
    // =========================================================

    private static final String DATABASE_NAME = "SharedOffice.db";
    private static final int DATABASE_VERSION = 1;


    // =========================================================
    // TABLE NAMES
    // =========================================================

    public static final String TABLE_ROLES = "roles";
    public static final String TABLE_USERS = "users";
    public static final String TABLE_ROOM_TYPES = "room_types";
    public static final String TABLE_ROOMS = "rooms";
    public static final String TABLE_BOOKINGS = "bookings";
    public static final String TABLE_BOOKING_REQUESTS = "booking_requests";
    public static final String TABLE_CANCELLATIONS = "cancellations";


    // =========================================================
    // ROLES COLUMNS
    // =========================================================

    public static final String ROLE_ID = "role_id";
    public static final String ROLE_NAME = "role_name";


    // =========================================================
    // USERS COLUMNS
    // =========================================================

    public static final String USER_ID = "user_id";
    public static final String USER_ROLE_ID = "role_id";
    public static final String USER_USERNAME = "username";
    public static final String USER_PASSWORD = "password";
    public static final String USER_FULL_NAME = "full_name";
    public static final String USER_EMAIL = "email";
    public static final String USER_PHONE = "phone";
    public static final String USER_IS_ACTIVE = "is_active";
    public static final String USER_CREATED_AT = "created_at";


    // =========================================================
    // ROOM TYPES COLUMNS
    // =========================================================

    public static final String ROOM_TYPE_ID = "room_type_id";
    public static final String ROOM_TYPE_NAME = "type_name";
    public static final String ROOM_TYPE_DESCRIPTION = "description";


    // =========================================================
    // ROOMS COLUMNS
    // =========================================================

    public static final String ROOM_ID = "room_id";
    public static final String ROOM_ROOM_TYPE_ID = "room_type_id";
    public static final String ROOM_NAME = "room_name";
    public static final String ROOM_CAPACITY = "capacity";
    public static final String ROOM_LOCATION = "location";
    public static final String ROOM_EQUIPMENT = "equipment";
    public static final String ROOM_IS_ACTIVE = "is_active";


    // =========================================================
    // BOOKINGS COLUMNS
    // =========================================================

    public static final String BOOKING_ID = "booking_id";
    public static final String BOOKING_ROOM_ID = "room_id";
    public static final String BOOKING_BOOKED_BY = "booked_by";
    public static final String BOOKING_BOOKED_FOR = "booked_for";
    public static final String BOOKING_DATE = "booking_date";
    public static final String BOOKING_START_TIME = "start_time";
    public static final String BOOKING_END_TIME = "end_time";
    public static final String BOOKING_PURPOSE = "purpose";
    public static final String BOOKING_STATUS = "status";
    public static final String BOOKING_CREATED_AT = "created_at";


    // =========================================================
    // BOOKING REQUESTS COLUMNS
    // =========================================================

    public static final String REQUEST_ID = "request_id";
    public static final String REQUEST_EMPLOYEE_ID = "employee_id";
    public static final String REQUEST_ROOM_ID = "room_id";
    public static final String REQUEST_DATE = "booking_date";
    public static final String REQUEST_START_TIME = "start_time";
    public static final String REQUEST_END_TIME = "end_time";
    public static final String REQUEST_PURPOSE = "purpose";
    public static final String REQUEST_STATUS = "status";
    public static final String REQUESTED_AT = "requested_at";
    public static final String REQUEST_REVIEWED_BY = "reviewed_by";
    public static final String REQUEST_REVIEWED_AT = "reviewed_at";


    // =========================================================
    // CANCELLATIONS COLUMNS
    // =========================================================

    public static final String CANCELLATION_ID = "cancellation_id";
    public static final String CANCELLATION_BOOKING_ID = "booking_id";
    public static final String CANCELLATION_CANCELLED_BY = "cancelled_by";
    public static final String CANCELLATION_REASON = "cancellation_reason";
    public static final String CANCELLATION_CANCELLED_AT = "cancelled_at";


    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }


    // =========================================================
    // ON CREATE
    // =========================================================

    @Override
    public void onCreate(SQLiteDatabase db) {

        // Enable Foreign Keys
        db.execSQL("PRAGMA foreign_keys = ON");


        // =====================================================
        // 1. ROLES
        // =====================================================

        db.execSQL(
                "CREATE TABLE " + TABLE_ROLES + " (" +

                        ROLE_ID +
                        " INTEGER PRIMARY KEY AUTOINCREMENT, " +

                        ROLE_NAME +
                        " TEXT NOT NULL UNIQUE" +

                        ")"
        );


        // =====================================================
        // 2. USERS
        // =====================================================

        db.execSQL(
                "CREATE TABLE " + TABLE_USERS + " (" +

                        USER_ID +
                        " INTEGER PRIMARY KEY AUTOINCREMENT, " +

                        USER_ROLE_ID +
                        " INTEGER NOT NULL, " +

                        USER_USERNAME +
                        " TEXT NOT NULL UNIQUE, " +

                        USER_PASSWORD +
                        " TEXT NOT NULL, " +

                        USER_FULL_NAME +
                        " TEXT NOT NULL, " +

                        USER_EMAIL +
                        " TEXT NOT NULL UNIQUE, " +

                        USER_PHONE +
                        " TEXT, " +

                        USER_IS_ACTIVE +
                        " INTEGER DEFAULT 1, " +

                        USER_CREATED_AT +
                        " TEXT DEFAULT CURRENT_TIMESTAMP, " +

                        "FOREIGN KEY (" +
                        USER_ROLE_ID +
                        ") REFERENCES " +
                        TABLE_ROLES +
                        "(" +
                        ROLE_ID +
                        ")" +

                        ")"
        );


        // =====================================================
        // 3. ROOM TYPES
        // =====================================================

        db.execSQL(
                "CREATE TABLE " + TABLE_ROOM_TYPES + " (" +

                        ROOM_TYPE_ID +
                        " INTEGER PRIMARY KEY AUTOINCREMENT, " +

                        ROOM_TYPE_NAME +
                        " TEXT NOT NULL UNIQUE, " +

                        ROOM_TYPE_DESCRIPTION +
                        " TEXT" +

                        ")"
        );


        // =====================================================
        // 4. ROOMS
        // =====================================================

        db.execSQL(
                "CREATE TABLE " + TABLE_ROOMS + " (" +

                        ROOM_ID +
                        " INTEGER PRIMARY KEY AUTOINCREMENT, " +

                        ROOM_ROOM_TYPE_ID +
                        " INTEGER NOT NULL, " +

                        ROOM_NAME +
                        " TEXT NOT NULL UNIQUE, " +

                        ROOM_CAPACITY +
                        " INTEGER NOT NULL, " +

                        ROOM_LOCATION +
                        " TEXT, " +

                        ROOM_EQUIPMENT +
                        " TEXT, " +

                        ROOM_IS_ACTIVE +
                        " INTEGER DEFAULT 1, " +

                        "FOREIGN KEY (" +
                        ROOM_ROOM_TYPE_ID +
                        ") REFERENCES " +
                        TABLE_ROOM_TYPES +
                        "(" +
                        ROOM_TYPE_ID +
                        ")" +

                        ")"
        );


        // =====================================================
        // 5. BOOKINGS
        // =====================================================

        db.execSQL(
                "CREATE TABLE " + TABLE_BOOKINGS + " (" +

                        BOOKING_ID +
                        " INTEGER PRIMARY KEY AUTOINCREMENT, " +

                        BOOKING_ROOM_ID +
                        " INTEGER NOT NULL, " +

                        BOOKING_BOOKED_BY +
                        " INTEGER NOT NULL, " +

                        BOOKING_BOOKED_FOR +
                        " INTEGER NOT NULL, " +

                        BOOKING_DATE +
                        " TEXT NOT NULL, " +

                        BOOKING_START_TIME +
                        " TEXT NOT NULL, " +

                        BOOKING_END_TIME +
                        " TEXT NOT NULL, " +

                        BOOKING_PURPOSE +
                        " TEXT, " +

                        BOOKING_STATUS +
                        " TEXT DEFAULT 'Pending' " +
                        "CHECK (status IN " +
                        "('Pending','Approved','Cancelled','Rejected')), " +

                        BOOKING_CREATED_AT +
                        " TEXT DEFAULT CURRENT_TIMESTAMP, " +

                        "FOREIGN KEY (" +
                        BOOKING_ROOM_ID +
                        ") REFERENCES " +
                        TABLE_ROOMS +
                        "(" +
                        ROOM_ID +
                        "), " +

                        "FOREIGN KEY (" +
                        BOOKING_BOOKED_BY +
                        ") REFERENCES " +
                        TABLE_USERS +
                        "(" +
                        USER_ID +
                        "), " +

                        "FOREIGN KEY (" +
                        BOOKING_BOOKED_FOR +
                        ") REFERENCES " +
                        TABLE_USERS +
                        "(" +
                        USER_ID +
                        "), " +

                        "CHECK (" +
                        BOOKING_END_TIME +
                        " > " +
                        BOOKING_START_TIME +
                        ")" +

                        ")"
        );


        // =====================================================
        // 6. BOOKING REQUESTS
        // =====================================================

        db.execSQL(
                "CREATE TABLE " + TABLE_BOOKING_REQUESTS + " (" +

                        REQUEST_ID +
                        " INTEGER PRIMARY KEY AUTOINCREMENT, " +

                        REQUEST_EMPLOYEE_ID +
                        " INTEGER NOT NULL, " +

                        REQUEST_ROOM_ID +
                        " INTEGER NOT NULL, " +

                        REQUEST_DATE +
                        " TEXT NOT NULL, " +

                        REQUEST_START_TIME +
                        " TEXT NOT NULL, " +

                        REQUEST_END_TIME +
                        " TEXT NOT NULL, " +

                        REQUEST_PURPOSE +
                        " TEXT, " +

                        REQUEST_STATUS +
                        " TEXT DEFAULT 'Pending' " +
                        "CHECK (status IN " +
                        "('Pending','Approved','Rejected','Cancelled')), " +

                        REQUESTED_AT +
                        " TEXT DEFAULT CURRENT_TIMESTAMP, " +

                        REQUEST_REVIEWED_BY +
                        " INTEGER, " +

                        REQUEST_REVIEWED_AT +
                        " TEXT, " +

                        "FOREIGN KEY (" +
                        REQUEST_EMPLOYEE_ID +
                        ") REFERENCES " +
                        TABLE_USERS +
                        "(" +
                        USER_ID +
                        "), " +

                        "FOREIGN KEY (" +
                        REQUEST_ROOM_ID +
                        ") REFERENCES " +
                        TABLE_ROOMS +
                        "(" +
                        ROOM_ID +
                        "), " +

                        "FOREIGN KEY (" +
                        REQUEST_REVIEWED_BY +
                        ") REFERENCES " +
                        TABLE_USERS +
                        "(" +
                        USER_ID +
                        "), " +

                        "CHECK (" +
                        REQUEST_END_TIME +
                        " > " +
                        REQUEST_START_TIME +
                        ")" +

                        ")"
        );


        // =====================================================
        // 7. CANCELLATIONS
        // =====================================================

        db.execSQL(
                "CREATE TABLE " + TABLE_CANCELLATIONS + " (" +

                        CANCELLATION_ID +
                        " INTEGER PRIMARY KEY AUTOINCREMENT, " +

                        CANCELLATION_BOOKING_ID +
                        " INTEGER NOT NULL, " +

                        CANCELLATION_CANCELLED_BY +
                        " INTEGER NOT NULL, " +

                        CANCELLATION_REASON +
                        " TEXT, " +

                        CANCELLATION_CANCELLED_AT +
                        " TEXT DEFAULT CURRENT_TIMESTAMP, " +

                        "FOREIGN KEY (" +
                        CANCELLATION_BOOKING_ID +
                        ") REFERENCES " +
                        TABLE_BOOKINGS +
                        "(" +
                        BOOKING_ID +
                        "), " +

                        "FOREIGN KEY (" +
                        CANCELLATION_CANCELLED_BY +
                        ") REFERENCES " +
                        TABLE_USERS +
                        "(" +
                        USER_ID +
                        ")" +

                        ")"
        );


        // Insert initial data
        insertDefaultData(db);
    }


    // =========================================================
    // ON UPGRADE
    // =========================================================

    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion) {

        db.execSQL(
                "DROP TABLE IF EXISTS " +
                        TABLE_CANCELLATIONS
        );

        db.execSQL(
                "DROP TABLE IF EXISTS " +
                        TABLE_BOOKING_REQUESTS
        );

        db.execSQL(
                "DROP TABLE IF EXISTS " +
                        TABLE_BOOKINGS
        );

        db.execSQL(
                "DROP TABLE IF EXISTS " +
                        TABLE_ROOMS
        );

        db.execSQL(
                "DROP TABLE IF EXISTS " +
                        TABLE_ROOM_TYPES
        );

        db.execSQL(
                "DROP TABLE IF EXISTS " +
                        TABLE_USERS
        );

        db.execSQL(
                "DROP TABLE IF EXISTS " +
                        TABLE_ROLES
        );

        onCreate(db);
    }


    // =========================================================
    // DEFAULT DATA
    // =========================================================

    private void insertDefaultData(SQLiteDatabase db) {

        // -------------------------
        // Roles
        // -------------------------

        db.execSQL(
                "INSERT INTO roles (role_name) VALUES ('Manager')"
        );

        db.execSQL(
                "INSERT INTO roles (role_name) VALUES ('Employee')"
        );


        // -------------------------
        // Room Types
        // -------------------------

        db.execSQL(
                "INSERT INTO room_types " +
                        "(type_name, description) VALUES " +
                        "('Meeting Room', " +
                        "'Room for meetings and small group discussions')"
        );

        db.execSQL(
                "INSERT INTO room_types " +
                        "(type_name, description) VALUES " +
                        "('Seminar Room', " +
                        "'Large room for seminars and presentations')"
        );



        // -------------------------
        // Rooms
        // -------------------------

        db.execSQL(
                "INSERT INTO rooms " +
                        "(room_type_id, room_name, capacity, " +
                        "location, equipment, is_active) " +
                        "VALUES " +
                        "(1, 'Meeting Room 1', 6, " +
                        "'Floor 1', " +
                        "'TV, Whiteboard, WiFi', 1)"
        );

        db.execSQL(
                "INSERT INTO rooms " +
                        "(room_type_id, room_name, capacity, " +
                        "location, equipment, is_active) " +
                        "VALUES " +
                        "(1, 'Meeting Room 2', 8, " +
                        "'Floor 1', " +
                        "'Projector, Whiteboard, WiFi', 1)"
        );

        db.execSQL(
                "INSERT INTO rooms " +
                        "(room_type_id, room_name, capacity, " +
                        "location, equipment, is_active) " +
                        "VALUES " +
                        "(1, 'Meeting Room 3', 10, " +
                        "'Floor 2', " +
                        "'TV, Projector, WiFi', 1)"
        );

        db.execSQL(
                "INSERT INTO rooms " +
                        "(room_type_id, room_name, capacity, " +
                        "location, equipment, is_active) " +
                        "VALUES " +
                        "(1, 'Meeting Room 4', 6, " +
                        "'Floor 2', " +
                        "'TV, Whiteboard, WiFi', 1)"
        );

        db.execSQL(
                "INSERT INTO rooms " +
                        "(room_type_id, room_name, capacity, " +
                        "location, equipment, is_active) " +
                        "VALUES " +
                        "(1, 'Meeting Room 5', 12, " +
                        "'Floor 2', " +
                        "'Projector, TV, WiFi', 1)"
        );

        db.execSQL(
                "INSERT INTO rooms " +
                        "(room_type_id, room_name, capacity, " +
                        "location, equipment, is_active) " +
                        "VALUES " +
                        "(2, 'Seminar Room 1', 30, " +
                        "'Floor 3', " +
                        "'Projector, Microphone, WiFi', 1)"
        );

        db.execSQL(
                "INSERT INTO rooms " +
                        "(room_type_id, room_name, capacity, " +
                        "location, equipment, is_active) " +
                        "VALUES " +
                        "(2, 'Seminar Room 2', 50, " +
                        "'Floor 3', " +
                        "'Projector, Microphone, Sound System, WiFi', 1)"
        );

        // -----------------------------
        // Insert Users
        // -----------------------------
        db.execSQL(
                "INSERT INTO users " +
                        "(role_id, username, password, full_name, email, phone, is_active) " +
                        "VALUES " +
                        "(1, 'manager1', '123456', 'Office Manager', " +
                        "'manager@company.com', '0123456789', 1)"
        );

        db.execSQL(
                "INSERT INTO users " +
                        "(role_id, username, password, full_name, email, phone, is_active) " +
                        "VALUES " +
                        "(2, 'employee1', '123456', 'John Employee', " +
                        "'employee@company.com', '0123456788', 1)"
        );

        // =====================================================
// DEFAULT BOOKING DATA
// 2 Meeting Rooms + 1 Seminar Room = BOOKED
// =====================================================

// Meeting Room 1 - Booked
        db.execSQL(
                "INSERT INTO bookings " +
                        "(room_id, booked_by, booked_for, booking_date, start_time, end_time, purpose, status) " +
                        "VALUES (1, 1, 1, '2026-10-02', '09:00', '11:00', " +
                        "'Team Meeting', 'Approved')"
        );

// Meeting Room 2 - Booked
        db.execSQL(
                "INSERT INTO bookings " +
                        "(room_id, booked_by, booked_for, booking_date, start_time, end_time, purpose, status) " +
                        "VALUES (2, 2, 2, '2026-10-02', '10:00', '12:00', " +
                        "'Project Discussion', 'Approved')"
        );

// Seminar Room 1 - Booked
        db.execSQL(
                "INSERT INTO bookings " +
                        "(room_id, booked_by, booked_for, booking_date, start_time, end_time, purpose, status) " +
                        "VALUES (6, 1, 1, '2026-10-02', '14:00', '16:00', " +
                        "'Training Session', 'Approved')"
        );

        db.execSQL(
                "INSERT INTO " + TABLE_BOOKING_REQUESTS + " (" +
                        REQUEST_EMPLOYEE_ID + ", " +
                        REQUEST_ROOM_ID + ", " +
                        REQUEST_DATE + ", " +
                        REQUEST_START_TIME + ", " +
                        REQUEST_END_TIME + ", " +
                        REQUEST_PURPOSE + ", " +
                        REQUEST_STATUS +
                        ") VALUES (" +
                        "2, " +
                        "1, " +
                        "'2026-10-05', " +
                        "'10:00', " +
                        "'12:00', " +
                        "'Team Project Discussion', " +
                        "'Pending'" +
                        ")"
        );
    }
}