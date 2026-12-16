package com.example.sharedoffice.api;


import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONObject;

public class CourseworkApiService {

    private final RequestQueue requestQueue;

    public CourseworkApiService(android.content.Context context) {

        requestQueue = ApiClient
                .getInstance(context)
                .getRequestQueue();
    }

    // =====================================================
    // CREATE STUDENT
    // =====================================================

    public void createStudent(
            String studentId,
            JSONObject jsonBody,
            ApiCallback callback) {

        JsonObjectRequest request =
                new JsonObjectRequest(
                        Request.Method.POST,
                        ApiConstants.CREATE_STUDENT(studentId),
                        jsonBody,

                        response -> callback.onSuccess(response),

                        error -> callback.onError(error.toString())
                );

        requestQueue.add(request);
    }

    // =====================================================
    // CREATE USER
    // =====================================================

    public void createUser(
            String studentId,
            JSONObject jsonBody,
            ApiCallback callback) {

        JsonObjectRequest request =
                new JsonObjectRequest(
                        Request.Method.POST,
                        ApiConstants.CREATE_USER(studentId),
                        jsonBody,

                        response -> callback.onSuccess(response),

                        error -> callback.onError(error.toString())
                );

        requestQueue.add(request);
    }

    // =====================================================
    // READ ALL USERS
    // =====================================================

    public void getAllUsers(
            String studentId,
            ApiCallback callback) {

        JsonArrayRequest request =
                new JsonArrayRequest(
                        Request.Method.GET,
                        ApiConstants.READ_ALL_USERS(studentId),
                        null,

                        response -> callback.onSuccess(response),

                        error -> callback.onError(error.toString())
                );

        requestQueue.add(request);
    }

    // =====================================================
    // READ ONE USER
    // =====================================================

    public void getUser(
            String studentId,
            String userId,
            ApiCallback callback) {

        JsonObjectRequest request =
                new JsonObjectRequest(
                        Request.Method.GET,
                        ApiConstants.READ_USER(studentId, userId),
                        null,

                        response -> callback.onSuccess(response),

                        error -> callback.onError(error.toString())
                );

        requestQueue.add(request);
    }

    // =====================================================
    // UPDATE USER
    // =====================================================

    public void updateUser(
            String studentId,
            String userId,
            JSONObject jsonBody,
            ApiCallback callback) {

        JsonObjectRequest request =
                new JsonObjectRequest(
                        Request.Method.PUT,
                        ApiConstants.UPDATE_USER(studentId, userId),
                        jsonBody,

                        response -> callback.onSuccess(response),

                        error -> callback.onError(error.toString())
                );

        requestQueue.add(request);
    }

    // =====================================================
    // DELETE USER
    // =====================================================

    public void deleteUser(
            String studentId,
            String userId,
            ApiCallback callback) {

        JsonObjectRequest request =
                new JsonObjectRequest(
                        Request.Method.DELETE,
                        ApiConstants.DELETE_USER(studentId, userId),
                        null,

                        response -> callback.onSuccess(response),

                        error -> callback.onError(error.toString())
                );

        requestQueue.add(request);
    }

    // =====================================================
    // CALLBACK
    // =====================================================

    public interface ApiCallback {

        void onSuccess(Object response);

        void onError(String error);
    }
}
