package com.example.sharedoffice.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

public class LocalDatabase {

    private final DatabaseHelper dbHelper;


    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public LocalDatabase(Context context) {
        dbHelper = new DatabaseHelper(context);
    }


    // =========================================================
    // USER FUNCTIONS
    // =========================================================

    // Login
    public Cursor loginUser(
            String username,
            String password) {

        SQLiteDatabase db =
                dbHelper.getReadableDatabase();

        String selection =
                "username = ? AND password = ? AND is_active = 1";

        String[] selectionArgs = {
                username,
                password
        };

        return db.query(
                DatabaseHelper.TABLE_USERS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                null
        );
    }


    // Register user
    public long registerUser(
            int roleId,
            String username,
            String password,
            String fullName,
            String email,
            String phone) {

        SQLiteDatabase db =
                dbHelper.getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put(
                DatabaseHelper.USER_ROLE_ID,
                roleId
        );

        values.put(
                DatabaseHelper.USER_USERNAME,
                username
        );

        values.put(
                DatabaseHelper.USER_PASSWORD,
                password
        );

        values.put(
                DatabaseHelper.USER_FULL_NAME,
                fullName
        );

        values.put(
                DatabaseHelper.USER_EMAIL,
                email
        );

        values.put(
                DatabaseHelper.USER_PHONE,
                phone
        );

        values.put(
                DatabaseHelper.USER_IS_ACTIVE,
                1
        );

        return db.insert(
                DatabaseHelper.TABLE_USERS,
                null,
                values
        );
    }


    // Get user by ID
    public Cursor getUserById(int userId) {

        SQLiteDatabase db =
                dbHelper.getReadableDatabase();

        return db.query(
                DatabaseHelper.TABLE_USERS,
                null,
                "user_id = ?",
                new String[]{
                        String.valueOf(userId)
                },
                null,
                null,
                null
        );
    }


    // Get all users
    public Cursor getAllUsers() {

        SQLiteDatabase db =
                dbHelper.getReadableDatabase();

        return db.query(
                DatabaseHelper.TABLE_USERS,
                null,
                null,
                null,
                null,
                null,
                "full_name ASC"
        );
    }


    // =========================================================
    // ROOM FUNCTIONS
    // =========================================================

    // Get all active rooms
    public Cursor getAllRooms() {

        SQLiteDatabase db =
                dbHelper.getReadableDatabase();

        return db.query(
                DatabaseHelper.TABLE_ROOMS,
                null,
                "is_active = 1",
                null,
                null,
                null,
                "room_name ASC"
        );
    }


    // Get room by ID
    public Cursor getRoomById(int roomId) {

        SQLiteDatabase db =
                dbHelper.getReadableDatabase();

        return db.query(
                DatabaseHelper.TABLE_ROOMS,
                null,
                "room_id = ?",
                new String[]{
                        String.valueOf(roomId)
                },
                null,
                null,
                null
        );
    }


    // Get rooms with room type
    public Cursor getRoomsWithType() {

        SQLiteDatabase db =
                dbHelper.getReadableDatabase();

        String sql =
                "SELECT r.*, rt.type_name, rt.description " +
                        "FROM rooms r " +
                        "INNER JOIN room_types rt " +
                        "ON r.room_type_id = rt.room_type_id " +
                        "WHERE r.is_active = 1 " +
                        "ORDER BY r.room_name ASC";

        return db.rawQuery(sql, null);
    }


    // Get room types
    public Cursor getAllRoomTypes() {

        SQLiteDatabase db =
                dbHelper.getReadableDatabase();

        return db.query(
                DatabaseHelper.TABLE_ROOM_TYPES,
                null,
                null,
                null,
                null,
                null,
                "type_name ASC"
        );
    }


    // =========================================================
    // BOOKING FUNCTIONS
    // =========================================================

    // Create booking
    public long createBooking(
            int roomId,
            int bookedBy,
            int bookedFor,
            String bookingDate,
            String startTime,
            String endTime,
            String purpose) {

        SQLiteDatabase db =
                dbHelper.getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put(
                DatabaseHelper.BOOKING_ROOM_ID,
                roomId
        );

        values.put(
                DatabaseHelper.BOOKING_BOOKED_BY,
                bookedBy
        );

        values.put(
                DatabaseHelper.BOOKING_BOOKED_FOR,
                bookedFor
        );

        values.put(
                DatabaseHelper.BOOKING_DATE,
                bookingDate
        );

        values.put(
                DatabaseHelper.BOOKING_START_TIME,
                startTime
        );

        values.put(
                DatabaseHelper.BOOKING_END_TIME,
                endTime
        );

        values.put(
                DatabaseHelper.BOOKING_PURPOSE,
                purpose
        );

        values.put(
                DatabaseHelper.BOOKING_STATUS,
                "Pending"
        );

        return db.insert(
                DatabaseHelper.TABLE_BOOKINGS,
                null,
                values
        );
    }


    // Get bookings for a user
    public Cursor getUserBookings(int userId) {

        SQLiteDatabase db =
                dbHelper.getReadableDatabase();

        String sql =
                "SELECT b.*, " +
                        "r.room_name, " +
                        "r.capacity, " +
                        "r.location, " +
                        "rt.type_name, " +
                        "u.full_name AS booked_for_name " +

                        "FROM bookings b " +

                        "INNER JOIN rooms r " +
                        "ON b.room_id = r.room_id " +

                        "INNER JOIN room_types rt " +
                        "ON r.room_type_id = rt.room_type_id " +

                        "INNER JOIN users u " +
                        "ON b.booked_for = u.user_id " +

                        "WHERE b.booked_by = ? " +

                        "ORDER BY b.booking_date DESC, " +
                        "b.start_time ASC";

        return db.rawQuery(
                sql,
                new String[]{
                        String.valueOf(userId)
                }
        );
    }


    // Get booking by ID
    public Cursor getBookingById(int bookingId) {

        SQLiteDatabase db =
                dbHelper.getReadableDatabase();

        String sql =
                "SELECT b.*, " +
                        "r.room_name, " +
                        "r.location, " +
                        "u.full_name " +
                        "FROM bookings b " +

                        "INNER JOIN rooms r " +
                        "ON b.room_id = r.room_id " +

                        "INNER JOIN users u " +
                        "ON b.booked_for = u.user_id " +

                        "WHERE b.booking_id = ?";

        return db.rawQuery(
                sql,
                new String[]{
                        String.valueOf(bookingId)
                }
        );
    }


    // =========================================================
    // CHECK ROOM AVAILABILITY
    // =========================================================

    public boolean isRoomAvailable(
            int roomId,
            String bookingDate,
            String startTime,
            String endTime) {

        SQLiteDatabase db =
                dbHelper.getReadableDatabase();

        String sql =
                "SELECT booking_id " +
                        "FROM bookings " +

                        "WHERE room_id = ? " +

                        "AND booking_date = ? " +

                        "AND status IN ('Pending', 'Approved') " +

                        "AND start_time < ? " +

                        "AND end_time > ?";

        Cursor cursor =
                db.rawQuery(
                        sql,
                        new String[]{
                                String.valueOf(roomId),
                                bookingDate,
                                endTime,
                                startTime
                        }
                );

        boolean available =
                !cursor.moveToFirst();

        cursor.close();

        return available;
    }


    // =========================================================
    // CANCEL BOOKING
    // =========================================================

    public int cancelBooking(
            int bookingId,
            int cancelledBy,
            String reason) {

        SQLiteDatabase db =
                dbHelper.getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put(
                DatabaseHelper.BOOKING_STATUS,
                "Cancelled"
        );

        int result =
                db.update(
                        DatabaseHelper.TABLE_BOOKINGS,
                        values,
                        "booking_id = ?",
                        new String[]{
                                String.valueOf(bookingId)
                        }
                );

        if (result > 0) {

            // Record cancellation
            ContentValues cancellation =
                    new ContentValues();

            cancellation.put(
                    DatabaseHelper.CANCELLATION_BOOKING_ID,
                    bookingId
            );

            cancellation.put(
                    DatabaseHelper.CANCELLATION_CANCELLED_BY,
                    cancelledBy
            );

            cancellation.put(
                    DatabaseHelper.CANCELLATION_REASON,
                    reason
            );

            db.insert(
                    DatabaseHelper.TABLE_CANCELLATIONS,
                    null,
                    cancellation
            );
        }

        return result;
    }


    // =========================================================
    // BOOKING REQUEST FUNCTIONS
    // =========================================================

    // Create booking request
    public long createBookingRequest(
            int employeeId,
            int roomId,
            String bookingDate,
            String startTime,
            String endTime,
            String purpose) {

        SQLiteDatabase db =
                dbHelper.getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put(
                DatabaseHelper.REQUEST_EMPLOYEE_ID,
                employeeId
        );

        values.put(
                DatabaseHelper.REQUEST_ROOM_ID,
                roomId
        );

        values.put(
                DatabaseHelper.REQUEST_DATE,
                bookingDate
        );

        values.put(
                DatabaseHelper.REQUEST_START_TIME,
                startTime
        );

        values.put(
                DatabaseHelper.REQUEST_END_TIME,
                endTime
        );

        values.put(
                DatabaseHelper.REQUEST_PURPOSE,
                purpose
        );

        values.put(
                DatabaseHelper.REQUEST_STATUS,
                "Pending"
        );

        return db.insert(
                DatabaseHelper.TABLE_BOOKING_REQUESTS,
                null,
                values
        );
    }


    // Get employee booking requests
    public Cursor getEmployeeRequests(
            int employeeId) {

        SQLiteDatabase db =
                dbHelper.getReadableDatabase();

        String sql =
                "SELECT br.*, " +
                        "r.room_name, " +
                        "r.location " +

                        "FROM booking_requests br " +

                        "INNER JOIN rooms r " +
                        "ON br.room_id = r.room_id " +

                        "WHERE br.employee_id = ? " +

                        "ORDER BY br.requested_at DESC";

        return db.rawQuery(
                sql,
                new String[]{
                        String.valueOf(employeeId)
                }
        );
    }


    // =========================================================
    // ADMIN / REVIEW BOOKING REQUEST
    // =========================================================

    // Get number of pending booking requests
    public int getPendingBookingRequestCount() {

        SQLiteDatabase db =
                dbHelper.getReadableDatabase();

        String sql =
                "SELECT COUNT(*) " +
                        "FROM " + DatabaseHelper.TABLE_BOOKING_REQUESTS + " " +
                        "WHERE " + DatabaseHelper.REQUEST_STATUS + " = 'Pending'";

        Cursor cursor =
                db.rawQuery(sql, null);

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }
    // Update booking request status
    public int updateBookingRequestStatus(
            int requestId,
            String status,
            int reviewedBy) {

        SQLiteDatabase db =
                dbHelper.getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put(
                DatabaseHelper.REQUEST_STATUS,
                status
        );

        values.put(
                DatabaseHelper.REQUEST_REVIEWED_BY,
                reviewedBy
        );

        values.put(
                DatabaseHelper.REQUEST_REVIEWED_AT,
                new java.text.SimpleDateFormat(
                        "yyyy-MM-dd HH:mm:ss",
                        java.util.Locale.getDefault()
                ).format(new java.util.Date())
        );

        return db.update(
                DatabaseHelper.TABLE_BOOKING_REQUESTS,
                values,
                "request_id = ?",
                new String[]{
                        String.valueOf(requestId)
                }
        );
    }

    // Get all booking requests for Manager
    public Cursor getAllBookingRequests() {

        SQLiteDatabase db =
                dbHelper.getReadableDatabase();

        String sql =
                "SELECT br.*, " +
                        "r.room_name, " +
                        "r.location, " +
                        "u.full_name AS employee_name " +

                        "FROM booking_requests br " +

                        "INNER JOIN rooms r " +
                        "ON br.room_id = r.room_id " +

                        "INNER JOIN users u " +
                        "ON br.employee_id = u.user_id " +

                        "ORDER BY " +
                        "CASE WHEN br.status = 'Pending' THEN 0 ELSE 1 END, " +
                        "br.requested_at DESC";

        return db.rawQuery(sql, null);
    }


    // Update booking status
    public int updateBookingStatus(
            int bookingId,
            String status) {

        SQLiteDatabase db =
                dbHelper.getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put(
                DatabaseHelper.BOOKING_STATUS,
                status
        );

        return db.update(
                DatabaseHelper.TABLE_BOOKINGS,
                values,
                "booking_id = ?",
                new String[]{
                        String.valueOf(bookingId)
                }
        );
    }
    // Get total number of meeting rooms
    public int getTotalMeetingRooms() {

        SQLiteDatabase db =
                dbHelper.getReadableDatabase();

        String sql =
                "SELECT COUNT(*) " +
                        "FROM rooms r " +
                        "INNER JOIN room_types rt " +
                        "ON r.room_type_id = rt.room_type_id " +
                        "WHERE r.is_active = 1 " +
                        "AND rt.type_name = 'Meeting Room'";

        Cursor cursor = db.rawQuery(sql, null);

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }


    // Get total number of seminar rooms
    public int getTotalSeminarRooms() {

        SQLiteDatabase db =
                dbHelper.getReadableDatabase();

        String sql =
                "SELECT COUNT(*) " +
                        "FROM rooms r " +
                        "INNER JOIN room_types rt " +
                        "ON r.room_type_id = rt.room_type_id " +
                        "WHERE r.is_active = 1 " +
                        "AND rt.type_name = 'Seminar Room'";

        Cursor cursor = db.rawQuery(sql, null);

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }
    // =========================================================
// DASHBOARD BOOKING STATUS
// =========================================================

    // Get number of booked meeting rooms
    public int getBookedMeetingRooms() {

        SQLiteDatabase db =
                dbHelper.getReadableDatabase();

        String sql =
                "SELECT COUNT(DISTINCT r.room_id) " +
                        "FROM rooms r " +
                        "INNER JOIN room_types rt " +
                        "ON r.room_type_id = rt.room_type_id " +
                        "INNER JOIN bookings b " +
                        "ON r.room_id = b.room_id " +
                        "WHERE r.is_active = 1 " +
                        "AND rt.type_name = 'Meeting Room' " +
                        "AND b.status IN ('Pending', 'Approved')";

        Cursor cursor = db.rawQuery(sql, null);

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }


    // Get number of booked seminar rooms
    public int getBookedSeminarRooms() {

        SQLiteDatabase db =
                dbHelper.getReadableDatabase();

        String sql =
                "SELECT COUNT(DISTINCT r.room_id) " +
                        "FROM rooms r " +
                        "INNER JOIN room_types rt " +
                        "ON r.room_type_id = rt.room_type_id " +
                        "INNER JOIN bookings b " +
                        "ON r.room_id = b.room_id " +
                        "WHERE r.is_active = 1 " +
                        "AND rt.type_name = 'Seminar Room' " +
                        "AND b.status IN ('Pending', 'Approved')";

        Cursor cursor = db.rawQuery(sql, null);

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }

    public Cursor getAvailableRooms() {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String sql =
                "SELECT r.*, rt.type_name " +
                        "FROM rooms r " +
                        "INNER JOIN room_types rt " +
                        "ON r.room_type_id = rt.room_type_id " +
                        "WHERE r.is_active = 1 " +
                        "AND r.room_id NOT IN (" +
                        "    SELECT DISTINCT room_id " +
                        "    FROM bookings " +
                        "    WHERE booking_date = date('now', 'localtime') " +
                        "    AND status IN ('Pending', 'Approved')" +
                        ") " +
                        "ORDER BY r.room_name ASC";

        return db.rawQuery(sql, null);
    }


    //EMPLOYEE Bookings

    // Get the next upcoming booking for an employee
    public Cursor getAllUpcomingBookingsForEmployee(int employeeId) {

        SQLiteDatabase db =
                dbHelper.getReadableDatabase();

        String sql =
                "SELECT b.*, " +
                        "r.room_name, " +
                        "r.location, " +
                        "r.capacity, " +
                        "rt.type_name " +

                        "FROM bookings b " +

                        "INNER JOIN rooms r " +
                        "ON b.room_id = r.room_id " +

                        "INNER JOIN room_types rt " +
                        "ON r.room_type_id = rt.room_type_id " +

                        "WHERE b.booked_for = ? " +

                        "AND b.status = 'Approved' " +

                        "AND ( " +
                        "b.booking_date > date('now', 'localtime') " +
                        "OR " +
                        "(b.booking_date = date('now', 'localtime') " +
                        "AND b.end_time > time('now', 'localtime')) " +
                        ") " +

                        "ORDER BY " +
                        "b.booking_date ASC, " +
                        "b.start_time ASC " ;

        return db.rawQuery(
                sql,
                new String[]{
                        String.valueOf(employeeId)
                }
        );
    }
    // =========================================================
    // CLOSE DATABASE
    // =========================================================


    public boolean isUsernameExists(String username) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                DatabaseHelper.TABLE_USERS,
                new String[]{DatabaseHelper.USER_ID},
                DatabaseHelper.USER_USERNAME + " = ?",
                new String[]{username},
                null, null, null
        );
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    public Cursor getActiveBookingsForRoom(int roomId, String date) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM " + DatabaseHelper.TABLE_BOOKINGS +
                        " WHERE " + DatabaseHelper.BOOKING_ROOM_ID + " = ?" +
                        " AND " + DatabaseHelper.BOOKING_DATE + " = ?" +
                        " AND " + DatabaseHelper.BOOKING_STATUS + " IN ('Pending','Approved')" +
                        " ORDER BY " + DatabaseHelper.BOOKING_ID + " DESC LIMIT 1",
                new String[]{String.valueOf(roomId), date}
        );
    }
    public void close() {
        dbHelper.close();
    }
}
