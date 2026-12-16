package com.example.sharedoffice.api;

import android.content.Context;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.JsonArrayRequest;

import org.json.JSONArray;
import org.json.JSONObject;

public class ApiService {

    private final RequestQueue requestQueue;

    public ApiService(Context context) {

        requestQueue =
                ApiClient
                        .getInstance(context)
                        .getRequestQueue();
    }


    // =====================================================
    // LOGIN
    // =====================================================

    public void login(
            String username,
            String password,
            ApiCallback callback) {

        try {

            JSONObject jsonBody = new JSONObject();

            jsonBody.put(
                    "username",
                    username
            );

            jsonBody.put(
                    "password",
                    password
            );

            JsonObjectRequest request =
                    new JsonObjectRequest(
                            Request.Method.POST,
                            ApiConstants.LOGIN,
                            jsonBody,

                            response -> {

                                callback.onSuccess(
                                        response
                                );
                            },

                            error -> {

                                callback.onError(
                                        error.toString()
                                );
                            }
                    );

            requestQueue.add(request);

        } catch (Exception e) {

            callback.onError(
                    e.getMessage()
            );
        }
    }


    // =====================================================
    // REGISTER
    // =====================================================

    public void register(
            String username,
            String password,
            String fullName,
            String email,
            String phone,
            ApiCallback callback) {

        try {

            JSONObject jsonBody =
                    new JSONObject();

            jsonBody.put(
                    "username",
                    username
            );

            jsonBody.put(
                    "password",
                    password
            );

            jsonBody.put(
                    "full_name",
                    fullName
            );

            jsonBody.put(
                    "email",
                    email
            );

            jsonBody.put(
                    "phone",
                    phone
            );

            // Employee = role 2
            jsonBody.put(
                    "role_id",
                    2
            );

            JsonObjectRequest request =
                    new JsonObjectRequest(
                            Request.Method.POST,
                            ApiConstants.REGISTER,
                            jsonBody,

                            response ->
                                    callback.onSuccess(
                                            response
                                    ),

                            error ->
                                    callback.onError(
                                            error.toString()
                                    )
                    );

            requestQueue.add(request);

        } catch (Exception e) {

            callback.onError(
                    e.getMessage()
            );
        }
    }


    // =====================================================
    // GET ALL ROOMS
    // =====================================================

    public void getRooms(
            ApiCallback callback) {

        JsonArrayRequest request =
                new JsonArrayRequest(
                        Request.Method.GET,
                        ApiConstants.ROOMS,
                        null,

                        response ->
                                callback.onSuccess(
                                        response
                                ),

                        error ->
                                callback.onError(
                                        error.toString()
                                )
                );

        requestQueue.add(request);
    }


    // =====================================================
    // GET ROOM BY ID
    // =====================================================

    public void getRoom(
            int roomId,
            ApiCallback callback) {

        JsonObjectRequest request =
                new JsonObjectRequest(
                        Request.Method.GET,
                        ApiConstants.ROOM_BY_ID(roomId),
                        null,

                        response ->
                                callback.onSuccess(
                                        response
                                ),

                        error ->
                                callback.onError(
                                        error.toString()
                                )
                );

        requestQueue.add(request);
    }


    // =====================================================
    // GET USER BOOKINGS
    // =====================================================

    public void getUserBookings(
            int userId,
            ApiCallback callback) {

        JsonArrayRequest request =
                new JsonArrayRequest(
                        Request.Method.GET,
                        ApiConstants.USER_BOOKINGS(userId),
                        null,

                        response ->
                                callback.onSuccess(
                                        response
                                ),

                        error ->
                                callback.onError(
                                        error.toString()
                                )
                );

        requestQueue.add(request);
    }


    // =====================================================
    // CREATE BOOKING REQUEST
    // =====================================================

    public void createBookingRequest(
            int employeeId,
            int roomId,
            String bookingDate,
            String startTime,
            String endTime,
            String purpose,
            ApiCallback callback) {

        try {

            JSONObject jsonBody =
                    new JSONObject();

            jsonBody.put(
                    "employee_id",
                    employeeId
            );

            jsonBody.put(
                    "room_id",
                    roomId
            );

            jsonBody.put(
                    "booking_date",
                    bookingDate
            );

            jsonBody.put(
                    "start_time",
                    startTime
            );

            jsonBody.put(
                    "end_time",
                    endTime
            );

            jsonBody.put(
                    "purpose",
                    purpose
            );

            JsonObjectRequest request =
                    new JsonObjectRequest(
                            Request.Method.POST,
                            ApiConstants.BOOKING_REQUESTS,
                            jsonBody,

                            response ->
                                    callback.onSuccess(
                                            response
                                    ),

                            error ->
                                    callback.onError(
                                            error.toString()
                                    )
                    );

            requestQueue.add(request);

        } catch (Exception e) {

            callback.onError(
                    e.getMessage()
            );
        }
    }


    // =====================================================
    // GET EMPLOYEE REQUESTS
    // =====================================================

    public void getEmployeeRequests(
            int employeeId,
            ApiCallback callback) {

        JsonArrayRequest request =
                new JsonArrayRequest(
                        Request.Method.GET,
                        ApiConstants.EMPLOYEE_REQUESTS(
                                employeeId
                        ),
                        null,

                        response ->
                                callback.onSuccess(
                                        response
                                ),

                        error ->
                                callback.onError(
                                        error.toString()
                                )
                );

        requestQueue.add(request);
    }


    // =====================================================
    // APPROVE REQUEST
    // =====================================================

    public void approveRequest(
            int requestId,
            int adminId,
            ApiCallback callback) {

        try {

            JSONObject jsonBody =
                    new JSONObject();

            jsonBody.put(
                    "reviewed_by",
                    adminId
            );

            JsonObjectRequest request =
                    new JsonObjectRequest(
                            Request.Method.PUT,
                            ApiConstants.APPROVE_REQUEST(
                                    requestId
                            ),
                            jsonBody,

                            response ->
                                    callback.onSuccess(
                                            response
                                    ),

                            error ->
                                    callback.onError(
                                            error.toString()
                                    )
                    );

            requestQueue.add(request);

        } catch (Exception e) {

            callback.onError(
                    e.getMessage()
            );
        }
    }


    // =====================================================
    // REJECT REQUEST
    // =====================================================

    public void rejectRequest(
            int requestId,
            int adminId,
            ApiCallback callback) {

        try {

            JSONObject jsonBody =
                    new JSONObject();

            jsonBody.put(
                    "reviewed_by",
                    adminId
            );

            JsonObjectRequest request =
                    new JsonObjectRequest(
                            Request.Method.PUT,
                            ApiConstants.REJECT_REQUEST(
                                    requestId
                            ),
                            jsonBody,

                            response ->
                                    callback.onSuccess(
                                            response
                                    ),

                            error ->
                                    callback.onError(
                                            error.toString()
                                    )
                    );

            requestQueue.add(request);

        } catch (Exception e) {

            callback.onError(
                    e.getMessage()
            );
        }
    }


    // =====================================================
    // CANCEL BOOKING
    // =====================================================

    public void cancelBooking(
            int bookingId,
            int cancelledBy,
            String reason,
            ApiCallback callback) {

        try {

            JSONObject jsonBody =
                    new JSONObject();

            jsonBody.put(
                    "cancelled_by",
                    cancelledBy
            );

            jsonBody.put(
                    "cancellation_reason",
                    reason
            );

            JsonObjectRequest request =
                    new JsonObjectRequest(
                            Request.Method.POST,
                            ApiConstants.CANCEL_BOOKING(
                                    bookingId
                            ),
                            jsonBody,

                            response ->
                                    callback.onSuccess(
                                            response
                                    ),

                            error ->
                                    callback.onError(
                                            error.toString()
                                    )
                    );

            requestQueue.add(request);

        } catch (Exception e) {

            callback.onError(
                    e.getMessage()
            );
        }
    }


    // =====================================================
    // CALLBACK INTERFACE
    // =====================================================

    public interface ApiCallback {

        void onSuccess(Object response);

        void onError(String error);
    }
}