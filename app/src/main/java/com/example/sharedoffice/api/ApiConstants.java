
package com.example.sharedoffice.api;

public class ApiConstants {

    // =====================================
    // SHARED OFFICE SPACE API
    // =====================================

    public static final String BASE_URL =
            "http://10.0.2.2:5000/api/";

    // AUTHENTICATION
    public static final String LOGIN =
            BASE_URL + "login";

    public static final String REGISTER =
            BASE_URL + "register";

    // USERS
    public static final String USERS =
            BASE_URL + "users";

    public static String USER_BY_ID(int userId) {
        return USERS + "/" + userId;
    }

    // ROOMS
    public static final String ROOMS =
            BASE_URL + "rooms";

    public static String ROOM_BY_ID(int roomId) {
        return ROOMS + "/" + roomId;
    }

    // ROOM TYPES
    public static final String ROOM_TYPES =
            BASE_URL + "room-types";

    // BOOKINGS
    public static final String BOOKINGS =
            BASE_URL + "bookings";

    public static String BOOKING_BY_ID(int bookingId) {
        return BOOKINGS + "/" + bookingId;
    }

    public static String USER_BOOKINGS(int userId) {
        return BOOKINGS + "/user/" + userId;
    }

    public static String CHECK_ROOM_AVAILABILITY(int roomId) {
        return ROOMS + "/" + roomId + "/availability";
    }

    // BOOKING REQUESTS
    public static final String BOOKING_REQUESTS =
            BASE_URL + "booking-requests";

    public static String EMPLOYEE_REQUESTS(int employeeId) {
        return BOOKING_REQUESTS + "/employee/" + employeeId;
    }

    public static String APPROVE_REQUEST(int requestId) {
        return BOOKING_REQUESTS + "/" + requestId + "/approve";
    }

    public static String REJECT_REQUEST(int requestId) {
        return BOOKING_REQUESTS + "/" + requestId + "/reject";
    }

    // CANCELLATIONS
    public static final String CANCELLATIONS =
            BASE_URL + "cancellations";

    public static String CANCEL_BOOKING(int bookingId) {
        return BOOKINGS + "/" + bookingId + "/cancel";
    }


    // =====================================
    // COMP2000 COURSEWORK API
    // =====================================

    public static final String COURSEWORK_BASE_URL =
            "http://10.240.72.28/comp2000/coursework/";

    // CREATE STUDENT DATABASE
    public static String CREATE_STUDENT(String studentId) {
        return COURSEWORK_BASE_URL +
                "create_student/" + studentId;
    }

    // CREATE USER
    public static String CREATE_USER(String studentId) {
        return COURSEWORK_BASE_URL +
                "create_user/" + studentId;
    }

    // READ ALL USERS
    public static String READ_ALL_USERS(String studentId) {
        return COURSEWORK_BASE_URL +
                "read_all_users/" + studentId;
    }

    // READ SPECIFIC USER
    public static String READ_USER(
            String studentId,
            String userId) {

        return COURSEWORK_BASE_URL +
                "read_user/" + studentId + "/" + userId;
    }

    // UPDATE USER
    public static String UPDATE_USER(
            String studentId,
            String userId) {

        return COURSEWORK_BASE_URL +
                "update_user/" + studentId + "/" + userId;
    }

    // DELETE USER
    public static String DELETE_USER(
            String studentId,
            String userId) {

        return COURSEWORK_BASE_URL +
                "delete_user/" + studentId + "/" + userId;
    }


    // =====================================
    // REQUEST TIMEOUT
    // =====================================

    public static final int REQUEST_TIMEOUT = 10000;

    private ApiConstants() {
        // Prevent object creation
    }
}
