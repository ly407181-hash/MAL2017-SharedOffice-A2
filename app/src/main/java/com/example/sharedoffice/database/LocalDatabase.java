package com.example.sharedoffice.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class LocalDatabase {

    private final DatabaseHelper dbHelper;

    public LocalDatabase(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    private String now() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                .format(new Date());
    }

    // USER FUNCTIONS

    public Cursor loginUser(String username, String password) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        return db.query(
                DatabaseHelper.TABLE_USERS,
                null,
                "username = ? AND password = ? AND is_active = 1",
                new String[]{username, password},
                null, null, null
        );
    }

    public long registerUser(int roleId, String username, String password,
                             String fullName, String email, String phone) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.USER_ROLE_ID, roleId);
        values.put(DatabaseHelper.USER_USERNAME, username);
        values.put(DatabaseHelper.USER_PASSWORD, password);
        values.put(DatabaseHelper.USER_FULL_NAME, fullName);
        values.put(DatabaseHelper.USER_EMAIL, email);
        values.put(DatabaseHelper.USER_PHONE, phone);
        values.put(DatabaseHelper.USER_IS_ACTIVE, 1);

        return db.insert(DatabaseHelper.TABLE_USERS, null, values);
    }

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

    public Cursor getUserById(int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        return db.query(
                DatabaseHelper.TABLE_USERS,
                null,
                "user_id = ?",
                new String[]{String.valueOf(userId)},
                null, null, null
        );
    }

    public Cursor getAllUsers() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        return db.query(
                DatabaseHelper.TABLE_USERS,
                null, null, null, null, null,
                "full_name ASC"
        );
    }

    // ROOM FUNCTIONS

    public Cursor getAllRooms() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        return db.query(
                DatabaseHelper.TABLE_ROOMS,
                null,
                "is_active = 1",
                null, null, null,
                "room_name ASC"
        );
    }

    public Cursor getRoomById(int roomId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        return db.query(
                DatabaseHelper.TABLE_ROOMS,
                null,
                "room_id = ?",
                new String[]{String.valueOf(roomId)},
                null, null, null
        );
    }

    public Cursor getRoomsWithType() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT r.*, rt.type_name, rt.description " +
                "FROM rooms r " +
                "INNER JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
                "WHERE r.is_active = 1 " +
                "ORDER BY r.room_name ASC";
        return db.rawQuery(sql, null);
    }

    public Cursor getAllRoomTypes() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        return db.query(
                DatabaseHelper.TABLE_ROOM_TYPES,
                null, null, null, null, null,
                "type_name ASC"
        );
    }

    // BOOKING FUNCTIONS

    public long createBooking(int roomId, int bookedBy, int bookedFor,
                              String bookingDate, String startTime,
                              String endTime, String purpose) {

        if (!isRoomAvailable(roomId, bookingDate, startTime, endTime)) {
            return -1;
        }
        if (!isRoomRequestAvailable(roomId, bookingDate, startTime, endTime)) {
            return -1;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.BOOKING_ROOM_ID, roomId);
        values.put(DatabaseHelper.BOOKING_BOOKED_BY, bookedBy);
        values.put(DatabaseHelper.BOOKING_BOOKED_FOR, bookedFor);
        values.put(DatabaseHelper.BOOKING_DATE, bookingDate);
        values.put(DatabaseHelper.BOOKING_START_TIME, startTime);
        values.put(DatabaseHelper.BOOKING_END_TIME, endTime);
        values.put(DatabaseHelper.BOOKING_PURPOSE, purpose);
        values.put(DatabaseHelper.BOOKING_STATUS, "Approved");

        return db.insert(DatabaseHelper.TABLE_BOOKINGS, null, values);
    }

    public Cursor getUserBookings(int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String sql = "SELECT b.*, " +
                "r.room_name, r.capacity, r.location, rt.type_name, " +
                "u.full_name AS booked_for_name, " +
                "(SELECT COUNT(*) FROM booking_requests br " +
                "  WHERE br.request_type = 'Cancellation' " +
                "  AND br.target_booking_id = b.booking_id " +
                "  AND br.status = 'Pending') AS pending_cancel " +
                "FROM bookings b " +
                "INNER JOIN rooms r ON b.room_id = r.room_id " +
                "INNER JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
                "INNER JOIN users u ON b.booked_for = u.user_id " +
                "WHERE b.booked_for = ? " +
                "ORDER BY b.booking_date DESC, b.start_time ASC";

        return db.rawQuery(sql, new String[]{String.valueOf(userId)});
    }

    public Cursor getBookingById(int bookingId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT b.*, r.room_name, r.location, u.full_name " +
                "FROM bookings b " +
                "INNER JOIN rooms r ON b.room_id = r.room_id " +
                "INNER JOIN users u ON b.booked_for = u.user_id " +
                "WHERE b.booking_id = ?";
        return db.rawQuery(sql, new String[]{String.valueOf(bookingId)});
    }

    public boolean isRoomAvailable(int roomId, String bookingDate,
                                   String startTime, String endTime) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String sql = "SELECT booking_id FROM bookings " +
                "WHERE room_id = ? " +
                "AND booking_date = ? " +
                "AND status IN ('Pending','Approved') " +
                "AND start_time < ? " +
                "AND end_time > ?";

        Cursor cursor = db.rawQuery(sql, new String[]{
                String.valueOf(roomId), bookingDate, endTime, startTime
        });

        boolean available = !cursor.moveToFirst();
        cursor.close();
        return available;
    }

    private boolean isRoomRequestAvailable(int roomId, String bookingDate,
                                           String startTime, String endTime) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String sql = "SELECT request_id FROM booking_requests " +
                "WHERE room_id = ? " +
                "AND booking_date = ? " +
                "AND status IN ('Pending','Approved') " +
                "AND request_type = 'Booking' " +
                "AND start_time < ? " +
                "AND end_time > ?";

        Cursor cursor = db.rawQuery(sql, new String[]{
                String.valueOf(roomId), bookingDate, endTime, startTime
        });

        boolean available = !cursor.moveToFirst();
        cursor.close();
        return available;
    }

    public int cancelBooking(int bookingId, int cancelledBy, String reason) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.BOOKING_STATUS, "Cancelled");

        int result = db.update(
                DatabaseHelper.TABLE_BOOKINGS,
                values,
                "booking_id = ?",
                new String[]{String.valueOf(bookingId)}
        );

        if (result > 0) {
            ContentValues cancellation = new ContentValues();
            cancellation.put(DatabaseHelper.CANCELLATION_BOOKING_ID, bookingId);
            cancellation.put(DatabaseHelper.CANCELLATION_CANCELLED_BY, cancelledBy);
            cancellation.put(DatabaseHelper.CANCELLATION_REASON, reason);
            db.insert(DatabaseHelper.TABLE_CANCELLATIONS, null, cancellation);
        }

        return result;
    }

    // BOOKING REQUEST FUNCTIONS

    public long createBookingRequest(int employeeId, int roomId,
                                     String bookingDate, String startTime,
                                     String endTime, String purpose) {

        if (!isRoomAvailable(roomId, bookingDate, startTime, endTime)) {
            return -1;
        }
        if (!isRoomRequestAvailable(roomId, bookingDate, startTime, endTime)) {
            return -1;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.REQUEST_EMPLOYEE_ID, employeeId);
        values.put(DatabaseHelper.REQUEST_ROOM_ID, roomId);
        values.put(DatabaseHelper.REQUEST_DATE, bookingDate);
        values.put(DatabaseHelper.REQUEST_START_TIME, startTime);
        values.put(DatabaseHelper.REQUEST_END_TIME, endTime);
        values.put(DatabaseHelper.REQUEST_PURPOSE, purpose);
        values.put(DatabaseHelper.REQUEST_STATUS, "Pending");
        values.put(DatabaseHelper.REQUEST_TYPE, "Booking");
        values.put(DatabaseHelper.REQUEST_TARGET_BOOKING_ID, -1);

        return db.insert(DatabaseHelper.TABLE_BOOKING_REQUESTS, null, values);
    }

    public long createCancellationRequest(int employeeId, int bookingId, String reason) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        Cursor c = db.query(
                DatabaseHelper.TABLE_BOOKINGS,
                null,
                "booking_id = ?",
                new String[]{String.valueOf(bookingId)},
                null, null, null
        );

        if (c == null || !c.moveToFirst()) {
            if (c != null) c.close();
            return -1;
        }

        int roomId = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.BOOKING_ROOM_ID));
        String date = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.BOOKING_DATE));
        String start = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.BOOKING_START_TIME));
        String end = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.BOOKING_END_TIME));
        String status = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.BOOKING_STATUS));
        c.close();

        if (!"Approved".equals(status) && !"Pending".equals(status)) {
            return -1;
        }

        Cursor existing = db.rawQuery(
                "SELECT request_id FROM booking_requests " +
                        "WHERE request_type = 'Cancellation' " +
                        "AND target_booking_id = ? " +
                        "AND status = 'Pending'",
                new String[]{String.valueOf(bookingId)}
        );
        boolean alreadyPending = existing != null && existing.moveToFirst();
        if (existing != null) existing.close();
        if (alreadyPending) {
            return -1;
        }

        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.REQUEST_EMPLOYEE_ID, employeeId);
        values.put(DatabaseHelper.REQUEST_ROOM_ID, roomId);
        values.put(DatabaseHelper.REQUEST_DATE, date);
        values.put(DatabaseHelper.REQUEST_START_TIME, start);
        values.put(DatabaseHelper.REQUEST_END_TIME, end);
        values.put(DatabaseHelper.REQUEST_PURPOSE,
                reason == null ? "" : reason);
        values.put(DatabaseHelper.REQUEST_STATUS, "Pending");
        values.put(DatabaseHelper.REQUEST_TYPE, "Cancellation");
        values.put(DatabaseHelper.REQUEST_TARGET_BOOKING_ID, bookingId);

        return db.insert(DatabaseHelper.TABLE_BOOKING_REQUESTS, null, values);
    }

    public Cursor getEmployeeRequests(int employeeId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String sql = "SELECT br.*, r.room_name, r.location " +
                "FROM booking_requests br " +
                "INNER JOIN rooms r ON br.room_id = r.room_id " +
                "WHERE br.employee_id = ? " +
                "ORDER BY br.requested_at DESC";

        return db.rawQuery(sql, new String[]{String.valueOf(employeeId)});
    }

    public int getPendingBookingRequestCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String sql = "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_BOOKING_REQUESTS +
                " WHERE " + DatabaseHelper.REQUEST_STATUS + " = 'Pending'";

        Cursor cursor = db.rawQuery(sql, null);
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    public int updateBookingRequestStatus(int requestId, String status, int reviewedBy) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        Cursor reqCursor = db.rawQuery(
                "SELECT * FROM " + DatabaseHelper.TABLE_BOOKING_REQUESTS +
                        " WHERE " + DatabaseHelper.REQUEST_ID + " = ?",
                new String[]{String.valueOf(requestId)}
        );

        if (reqCursor == null || !reqCursor.moveToFirst()) {
            if (reqCursor != null) reqCursor.close();
            return 0;
        }

        int roomId = reqCursor.getInt(reqCursor.getColumnIndexOrThrow(DatabaseHelper.REQUEST_ROOM_ID));
        int employeeId = reqCursor.getInt(reqCursor.getColumnIndexOrThrow(DatabaseHelper.REQUEST_EMPLOYEE_ID));
        String date = reqCursor.getString(reqCursor.getColumnIndexOrThrow(DatabaseHelper.REQUEST_DATE));
        String start = reqCursor.getString(reqCursor.getColumnIndexOrThrow(DatabaseHelper.REQUEST_START_TIME));
        String end = reqCursor.getString(reqCursor.getColumnIndexOrThrow(DatabaseHelper.REQUEST_END_TIME));
        String purpose = reqCursor.getString(reqCursor.getColumnIndexOrThrow(DatabaseHelper.REQUEST_PURPOSE));
        String requestType = reqCursor.getString(reqCursor.getColumnIndexOrThrow(DatabaseHelper.REQUEST_TYPE));
        int targetBookingId = reqCursor.getInt(reqCursor.getColumnIndexOrThrow(DatabaseHelper.REQUEST_TARGET_BOOKING_ID));
        reqCursor.close();

        if ("Approved".equals(status)) {
            if ("Cancellation".equals(requestType)) {
                if (targetBookingId <= 0) return 0;
                int cancelResult = cancelBooking(
                        targetBookingId,
                        reviewedBy,
                        "Cancellation request approved"
                );
                if (cancelResult <= 0) return 0;
            } else {
                if (!isRoomAvailable(roomId, date, start, end)) {
                    return -1;
                }

                ContentValues bookingValues = new ContentValues();
                bookingValues.put(DatabaseHelper.BOOKING_ROOM_ID, roomId);
                bookingValues.put(DatabaseHelper.BOOKING_BOOKED_BY, reviewedBy);
                bookingValues.put(DatabaseHelper.BOOKING_BOOKED_FOR, employeeId);
                bookingValues.put(DatabaseHelper.BOOKING_DATE, date);
                bookingValues.put(DatabaseHelper.BOOKING_START_TIME, start);
                bookingValues.put(DatabaseHelper.BOOKING_END_TIME, end);
                bookingValues.put(DatabaseHelper.BOOKING_PURPOSE, purpose);
                bookingValues.put(DatabaseHelper.BOOKING_STATUS, "Approved");
                db.insert(DatabaseHelper.TABLE_BOOKINGS, null, bookingValues);
            }
        }

        ContentValues reqValues = new ContentValues();
        reqValues.put(DatabaseHelper.REQUEST_STATUS, status);
        reqValues.put(DatabaseHelper.REQUEST_REVIEWED_BY, reviewedBy);
        reqValues.put(DatabaseHelper.REQUEST_REVIEWED_AT, now());

        return db.update(
                DatabaseHelper.TABLE_BOOKING_REQUESTS,
                reqValues,
                DatabaseHelper.REQUEST_ID + " = ?",
                new String[]{String.valueOf(requestId)}
        );
    }

    public Cursor getAllBookingRequests() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String sql = "SELECT br.*, r.room_name, r.location, " +
                "u.full_name AS employee_name " +
                "FROM booking_requests br " +
                "INNER JOIN rooms r ON br.room_id = r.room_id " +
                "INNER JOIN users u ON br.employee_id = u.user_id " +
                "ORDER BY CASE WHEN br.status = 'Pending' THEN 0 ELSE 1 END, " +
                "br.requested_at DESC";

        return db.rawQuery(sql, null);
    }

    public int updateBookingStatus(int bookingId, String status) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.BOOKING_STATUS, status);

        return db.update(
                DatabaseHelper.TABLE_BOOKINGS,
                values,
                "booking_id = ?",
                new String[]{String.valueOf(bookingId)}
        );
    }

    // PHYSICAL DELETE (CRUD - Delete)

    public int deleteBooking(int bookingId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(
                DatabaseHelper.TABLE_BOOKINGS,
                "booking_id = ?",
                new String[]{String.valueOf(bookingId)}
        );
    }

    public int deleteBookingRequest(int requestId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(
                DatabaseHelper.TABLE_BOOKING_REQUESTS,
                "request_id = ?",
                new String[]{String.valueOf(requestId)}
        );
    }

    // DASHBOARD COUNTS

    public int getTotalMeetingRooms() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String sql = "SELECT COUNT(*) FROM rooms r " +
                "INNER JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
                "WHERE r.is_active = 1 AND rt.type_name = 'Meeting Room'";

        Cursor cursor = db.rawQuery(sql, null);
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    public int getTotalSeminarRooms() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String sql = "SELECT COUNT(*) FROM rooms r " +
                "INNER JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
                "WHERE r.is_active = 1 AND rt.type_name = 'Seminar Room'";

        Cursor cursor = db.rawQuery(sql, null);
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    public int getBookedMeetingRooms() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String sql = "SELECT COUNT(DISTINCT r.room_id) FROM rooms r " +
                "INNER JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
                "INNER JOIN bookings b ON r.room_id = b.room_id " +
                "WHERE r.is_active = 1 " +
                "AND rt.type_name = 'Meeting Room' " +
                "AND b.status IN ('Pending','Approved')";

        Cursor cursor = db.rawQuery(sql, null);
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    public int getBookedSeminarRooms() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String sql = "SELECT COUNT(DISTINCT r.room_id) FROM rooms r " +
                "INNER JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
                "INNER JOIN bookings b ON r.room_id = b.room_id " +
                "WHERE r.is_active = 1 " +
                "AND rt.type_name = 'Seminar Room' " +
                "AND b.status IN ('Pending','Approved')";

        Cursor cursor = db.rawQuery(sql, null);
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    public Cursor getAvailableRooms() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String sql = "SELECT r.*, rt.type_name " +
                "FROM rooms r " +
                "INNER JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
                "WHERE r.is_active = 1 " +
                "AND r.room_id NOT IN (" +
                "   SELECT DISTINCT room_id FROM bookings " +
                "   WHERE booking_date = date('now','localtime') " +
                "   AND status IN ('Pending','Approved') " +
                "   UNION " +
                "   SELECT DISTINCT room_id FROM booking_requests " +
                "   WHERE booking_date = date('now','localtime') " +
                "   AND status IN ('Pending','Approved') " +
                "   AND request_type = 'Booking'" +
                ") " +
                "ORDER BY r.room_name ASC";

        return db.rawQuery(sql, null);
    }

    public Cursor getAvailableRoomsForRange(String date, String startTime, String endTime) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String sql = "SELECT r.*, rt.type_name " +
                "FROM rooms r " +
                "INNER JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
                "WHERE r.is_active = 1 " +
                "AND r.room_id NOT IN (" +
                "   SELECT DISTINCT room_id FROM bookings " +
                "   WHERE booking_date = ? " +
                "   AND status IN ('Pending','Approved') " +
                "   AND start_time < ? " +
                "   AND end_time > ? " +
                "   UNION " +
                "   SELECT DISTINCT room_id FROM booking_requests " +
                "   WHERE booking_date = ? " +
                "   AND status IN ('Pending','Approved') " +
                "   AND request_type = 'Booking' " +
                "   AND start_time < ? " +
                "   AND end_time > ?" +
                ") " +
                "ORDER BY r.room_name ASC";

        return db.rawQuery(sql, new String[]{
                date, endTime, startTime, date, endTime, startTime
        });
    }

    public Cursor getAllUpcomingBookingsForEmployee(int employeeId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String sql = "SELECT b.*, r.room_name, r.location, r.capacity, rt.type_name " +
                "FROM bookings b " +
                "INNER JOIN rooms r ON b.room_id = r.room_id " +
                "INNER JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
                "WHERE b.booked_for = ? " +
                "AND b.status = 'Approved' " +
                "AND (b.booking_date > date('now','localtime') " +
                "OR (b.booking_date = date('now','localtime') " +
                "AND b.end_time > time('now','localtime'))) " +
                "ORDER BY b.booking_date ASC, b.start_time ASC";

        return db.rawQuery(sql, new String[]{String.valueOf(employeeId)});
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