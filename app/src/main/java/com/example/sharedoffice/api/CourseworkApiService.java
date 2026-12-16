package com.example.sharedoffice.api;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;

public class CourseworkApiService {

    private final RequestQueue requestQueue;

    public CourseworkApiService(android.content.Context context) {
        requestQueue = ApiClient
                .getInstance(context)
                .getRequestQueue();
    }

    private String parseError(VolleyError error) {
        if (error.networkResponse != null && error.networkResponse.data != null) {
            return "HTTP " + error.networkResponse.statusCode + ": "
                    + new String(error.networkResponse.data, StandardCharsets.UTF_8);
        }
        return error.toString();
    }

    // CREATE STUDENT
    public void createStudent(String studentId, JSONObject jsonBody, ApiCallback callback) {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                ApiConstants.CREATE_STUDENT(studentId),
                jsonBody,
                response -> callback.onSuccess(response),
                error -> callback.onError(parseError(error))
        );
        requestQueue.add(request);
    }

    // CREATE USER
    public void createUser(String studentId, JSONObject jsonBody, ApiCallback callback) {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                ApiConstants.CREATE_USER(studentId),
                jsonBody,
                response -> callback.onSuccess(response),
                error -> callback.onError(parseError(error))
        );
        requestQueue.add(request);
    }

    // READ ALL USERS
    public void getAllUsers(String studentId, ApiCallback callback) {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                ApiConstants.READ_ALL_USERS(studentId),
                null,
                response -> callback.onSuccess(response),
                error -> callback.onError(parseError(error))
        );
        requestQueue.add(request);
    }

    // READ ONE USER
    public void getUser(String studentId, String username, ApiCallback callback) {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                ApiConstants.READ_USER(studentId, username),
                null,
                response -> callback.onSuccess(response),
                error -> callback.onError(parseError(error))
        );
        requestQueue.add(request);
    }

    // UPDATE USER (use StringRequest so empty/non-JSON response does not cause ParseError)
    public void updateUser(String studentId, String username, JSONObject jsonBody, ApiCallback callback) {
        String url = ApiConstants.UPDATE_USER(studentId, username);

        StringRequest request = new StringRequest(
                Request.Method.PUT,
                url,
                response -> callback.onSuccess(response),
                error -> callback.onError(parseError(error))
        ) {
            @Override
            public byte[] getBody() {
                return jsonBody.toString().getBytes(StandardCharsets.UTF_8);
            }

            @Override
            public String getBodyContentType() {
                return "application/json; charset=utf-8";
            }
        };

        requestQueue.add(request);
    }

    // DELETE USER
    public void deleteUser(String studentId, String username, ApiCallback callback) {
        StringRequest request = new StringRequest(
                Request.Method.DELETE,
                ApiConstants.DELETE_USER(studentId, username),
                response -> callback.onSuccess(response),
                error -> callback.onError(parseError(error))
        );
        requestQueue.add(request);
    }

    public interface ApiCallback {
        void onSuccess(Object response);
        void onError(String error);
    }
}