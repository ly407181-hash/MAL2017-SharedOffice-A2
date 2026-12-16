package com.example.sharedoffice.activities;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sharedoffice.R;
import com.example.sharedoffice.api.CourseworkApiService;
import com.example.sharedoffice.database.LocalDatabase;
import com.example.sharedoffice.utils.SessionManager;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ManagerDashboardActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private LocalDatabase localDatabase;

    private LinearLayout llManagerRooms;
    private LinearLayout llManagerRequests;
    private TextView tvManagerWelcome;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manager_dashboard);

        sessionManager = new SessionManager(this);
        localDatabase = new LocalDatabase(this);

        tvManagerWelcome = findViewById(R.id.tvManagerWelcome);
        llManagerRooms = findViewById(R.id.llManagerRooms);
        llManagerRequests = findViewById(R.id.llManagerRequests);

        tvManagerWelcome.setText("Manager: " + sessionManager.getFullName());

        findViewById(R.id.btnRefreshManager).setOnClickListener(v -> {
            loadRooms();
            loadRequests();
        });

        findViewById(R.id.btnApiCrudDemo).setOnClickListener(v -> runApiCrudDemo());

        findViewById(R.id.btnLogoutManager).setOnClickListener(v -> {
            sessionManager.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        loadRooms();
        loadRequests();
    }

    private void applyCardStyle(LinearLayout row) {
        row.setBackgroundResource(R.drawable.bg_card);
        row.setPadding(24, 20, 24, 20);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.setMargins(0, 0, 0, 20);
        row.setLayoutParams(lp);
    }

    private int getStatusColor(String status) {
        if (status == null) return 0xFF0F172A;
        switch (status) {
            case "Vacant":
            case "Approved":
                return 0xFF166534;
            case "Booked":
            case "Rejected":
                return 0xFF991B1B;
            case "Pending":
                return 0xFFB45309;
            case "Cancelled":
                return 0xFF64748B;
            default:
                return 0xFF0F172A;
        }
    }

    // ROOMS

    private void loadRooms() {
        executor.execute(() -> {
            List<String[]> rooms = new ArrayList<>();
            Cursor cursor = null;
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

            try {
                cursor = localDatabase.getAllRooms();

                if (cursor != null) {
                    while (cursor.moveToNext()) {
                        int id = cursor.getInt(cursor.getColumnIndexOrThrow("room_id"));
                        String name = cursor.getString(cursor.getColumnIndexOrThrow("room_name"));
                        int capacity = cursor.getInt(cursor.getColumnIndexOrThrow("capacity"));
                        String location = cursor.getString(cursor.getColumnIndexOrThrow("location"));

                        boolean booked = false;
                        Cursor active = null;
                        try {
                            active = localDatabase.getActiveBookingsForRoom(id, today);
                            booked = active != null && active.moveToFirst();
                        } finally {
                            if (active != null) active.close();
                        }

                        String status = booked ? "Booked" : "Vacant";

                        rooms.add(new String[]{
                                String.valueOf(id),
                                name,
                                String.valueOf(capacity),
                                location == null ? "" : location,
                                status
                        });
                    }
                }
            } finally {
                if (cursor != null) cursor.close();
            }

            mainHandler.post(() -> renderRooms(rooms, today));
        });
    }

    private void renderRooms(List<String[]> rooms, String today) {
        llManagerRooms.removeAllViews();

        for (String[] r : rooms) {
            int roomId = Integer.parseInt(r[0]);
            String name = r[1];
            String capacity = r[2];
            String location = r[3];
            String status = r[4];

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            applyCardStyle(row);

            TextView tv = new TextView(this);
            tv.setText(name + "\nCapacity: " + capacity + " · " + location + "\nStatus: " + status);
            tv.setTextColor(getStatusColor(status));
            row.addView(tv);

            Button btnBook = new Button(this);
            btnBook.setText("Book Room");
            btnBook.setOnClickListener(v -> showManagerBookDialog(roomId, name, today));
            row.addView(btnBook);

            if ("Booked".equals(status)) {
                Button btnCancel = new Button(this);
                btnCancel.setText("Cancel Active Booking");
                btnCancel.setOnClickListener(v -> showManagerCancelDialog(roomId, today));
                row.addView(btnCancel);
            }

            llManagerRooms.addView(row);
        }
    }

    private void showManagerBookDialog(int roomId, String roomName, String today) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 16, 32, 16);

        final String[] selectedDate = {today};
        final String[] selectedStart = {"09:00"};
        final String[] selectedEnd = {"11:00"};

        final Button btnDate = new Button(this);
        btnDate.setText("Date: " + selectedDate[0]);
        btnDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                selectedDate[0] = String.format(Locale.getDefault(),
                        "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                btnDate.setText("Date: " + selectedDate[0]);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH),
                    c.get(Calendar.DAY_OF_MONTH)).show();
        });

        final Button btnStart = new Button(this);
        btnStart.setText("Start: " + selectedStart[0]);
        btnStart.setOnClickListener(v -> {
            new TimePickerDialog(this, (view, hour, minute) -> {
                selectedStart[0] = String.format(Locale.getDefault(),
                        "%02d:%02d", hour, minute);
                btnStart.setText("Start: " + selectedStart[0]);
            }, 9, 0, true).show();
        });

        final Button btnEnd = new Button(this);
        btnEnd.setText("End: " + selectedEnd[0]);
        btnEnd.setOnClickListener(v -> {
            new TimePickerDialog(this, (view, hour, minute) -> {
                selectedEnd[0] = String.format(Locale.getDefault(),
                        "%02d:%02d", hour, minute);
                btnEnd.setText("End: " + selectedEnd[0]);
            }, 11, 0, true).show();
        });

        final EditText edtForUser = new EditText(this);
        edtForUser.setHint("Booked For User ID (self = "
                + sessionManager.getUserId() + ")");
        edtForUser.setText(String.valueOf(sessionManager.getUserId()));

        final EditText edtPurpose = new EditText(this);
        edtPurpose.setHint("Purpose");

        layout.addView(btnDate);
        layout.addView(btnStart);
        layout.addView(btnEnd);
        layout.addView(edtForUser);
        layout.addView(edtPurpose);

        new AlertDialog.Builder(this)
                .setTitle("Book Room - " + roomName)
                .setView(layout)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Confirm", (dialog, which) -> {
                    String date = selectedDate[0];
                    String start = selectedStart[0];
                    String end = selectedEnd[0];
                    String purpose = edtPurpose.getText().toString().trim();

                    int bookedFor;
                    try {
                        bookedFor = Integer.parseInt(
                                edtForUser.getText().toString().trim());
                    } catch (Exception e) {
                        bookedFor = sessionManager.getUserId();
                    }

                    int managerId = sessionManager.getUserId();
                    int finalBookedFor = bookedFor;

                    executor.execute(() -> {
                        long result = localDatabase.createBooking(
                                roomId, managerId, finalBookedFor,
                                date, start, end, purpose
                        );

                        mainHandler.post(() -> {
                            if (result != -1) {
                                Toast.makeText(this, "Booking created",
                                        Toast.LENGTH_SHORT).show();
                                loadRooms();
                            } else {
                                Toast.makeText(this,
                                        "Booking failed / room unavailable",
                                        Toast.LENGTH_SHORT).show();
                            }
                        });
                    });
                })
                .show();
    }

    private void showManagerCancelDialog(int roomId, String today) {
        executor.execute(() -> {
            Cursor cursor = null;
            int bookingId = -1;

            try {
                cursor = localDatabase.getActiveBookingsForRoom(roomId, today);
                if (cursor != null && cursor.moveToFirst()) {
                    bookingId = cursor.getInt(cursor.getColumnIndexOrThrow("booking_id"));
                }
            } finally {
                if (cursor != null) cursor.close();
            }

            int finalBookingId = bookingId;

            mainHandler.post(() -> {
                if (finalBookingId == -1) {
                    Toast.makeText(this, "No active booking found", Toast.LENGTH_SHORT).show();
                    return;
                }

                new AlertDialog.Builder(this)
                        .setTitle("Cancel Booking")
                        .setMessage("Cancel this booking?")
                        .setNegativeButton("No", null)
                        .setPositiveButton("Yes, Cancel", (dialog, which) -> {
                            executor.execute(() -> {
                                int result = localDatabase.cancelBooking(
                                        finalBookingId,
                                        sessionManager.getUserId(),
                                        "Cancelled by manager"
                                );

                                mainHandler.post(() -> {
                                    if (result > 0) {
                                        Toast.makeText(this, "Booking cancelled", Toast.LENGTH_SHORT).show();
                                        loadRooms();
                                    } else {
                                        Toast.makeText(this, "Cancel failed", Toast.LENGTH_SHORT).show();
                                    }
                                });
                            });
                        })
                        .show();
            });
        });
    }

    // REQUESTS

    private void loadRequests() {
        executor.execute(() -> {
            List<String[]> requests = new ArrayList<>();
            Cursor cursor = null;

            try {
                cursor = localDatabase.getAllBookingRequests();

                if (cursor != null) {
                    while (cursor.moveToNext()) {
                        int requestId = cursor.getInt(cursor.getColumnIndexOrThrow("request_id"));
                        String employeeName = cursor.getString(cursor.getColumnIndexOrThrow("employee_name"));
                        String roomName = cursor.getString(cursor.getColumnIndexOrThrow("room_name"));
                        String date = cursor.getString(cursor.getColumnIndexOrThrow("booking_date"));
                        String start = cursor.getString(cursor.getColumnIndexOrThrow("start_time"));
                        String end = cursor.getString(cursor.getColumnIndexOrThrow("end_time"));
                        String status = cursor.getString(cursor.getColumnIndexOrThrow("status"));
                        String requestType = cursor.getString(cursor.getColumnIndexOrThrow("request_type"));

                        requests.add(new String[]{
                                String.valueOf(requestId),
                                employeeName,
                                roomName,
                                date,
                                start,
                                end,
                                status,
                                requestType
                        });
                    }
                }
            } finally {
                if (cursor != null) cursor.close();
            }

            mainHandler.post(() -> renderRequests(requests));
        });
    }

    private void renderRequests(List<String[]> requests) {
        llManagerRequests.removeAllViews();

        if (requests.isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText("No employee requests.");
            llManagerRequests.addView(tv);
            return;
        }

        for (String[] req : requests) {
            int requestId = Integer.parseInt(req[0]);
            String employeeName = req[1];
            String roomName = req[2];
            String date = req[3];
            String start = req[4];
            String end = req[5];
            String status = req[6];
            String requestType = req[7];

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            applyCardStyle(row);

            TextView tv = new TextView(this);
            tv.setText(employeeName + " · " + roomName
                    + "\nType: " + requestType
                    + "\n" + date + " " + start + "-" + end
                    + "\nStatus: " + status);
            tv.setTextColor(getStatusColor(status));
            row.addView(tv);

            if ("Pending".equals(status)) {
                Button btnApprove = new Button(this);
                btnApprove.setText("Approve");
                btnApprove.setOnClickListener(v -> updateRequest(requestId, "Approved"));
                row.addView(btnApprove);

                Button btnReject = new Button(this);
                btnReject.setText("Reject");
                btnReject.setOnClickListener(v -> updateRequest(requestId, "Rejected"));
                row.addView(btnReject);
            } else {
                Button btnDelete = new Button(this);
                btnDelete.setText("Delete Request");
                btnDelete.setOnClickListener(v -> {
                    executor.execute(() -> {
                        int result = localDatabase.deleteBookingRequest(requestId);
                        mainHandler.post(() -> {
                            if (result > 0) {
                                Toast.makeText(this, "Request deleted", Toast.LENGTH_SHORT).show();
                                loadRequests();
                            } else {
                                Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show();
                            }
                        });
                    });
                });
                row.addView(btnDelete);
            }

            llManagerRequests.addView(row);
        }
    }

    private void updateRequest(int requestId, String status) {
        executor.execute(() -> {
            int result = localDatabase.updateBookingRequestStatus(
                    requestId,
                    status,
                    sessionManager.getUserId()
            );

            mainHandler.post(() -> {
                if (result > 0) {
                    Toast.makeText(this, "Request " + status, Toast.LENGTH_SHORT).show();
                    loadRequests();
                    loadRooms();
                } else if (result == -1) {
                    Toast.makeText(this, "Room unavailable for this request", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    // API CRUD DEMO

    private void runApiCrudDemo() {
        CourseworkApiService api = new CourseworkApiService(this);
        String studentId = "BSCS2609126";
        String demoUsername = "apiuser" + (System.currentTimeMillis() % 100000);

        JSONObject createBody = new JSONObject();
        try {
            createBody.put("username", demoUsername);
            createBody.put("password", "123456");
            createBody.put("firstname", "API");
            createBody.put("lastname", "Demo");
            createBody.put("email", demoUsername + "@example.com");
            createBody.put("contact", "0123456789");
            createBody.put("usertype", "employee");
        } catch (Exception ignored) {}

        api.createUser(studentId, createBody, new CourseworkApiService.ApiCallback() {
            @Override
            public void onSuccess(Object response) {
                Toast.makeText(ManagerDashboardActivity.this, "Create OK", Toast.LENGTH_SHORT).show();

                api.getAllUsers(studentId, new CourseworkApiService.ApiCallback() {
                    @Override
                    public void onSuccess(Object res) {
                        Toast.makeText(ManagerDashboardActivity.this, "Read All OK", Toast.LENGTH_SHORT).show();

                        api.getUser(studentId, demoUsername, new CourseworkApiService.ApiCallback() {
                            @Override
                            public void onSuccess(Object r) {
                                Toast.makeText(ManagerDashboardActivity.this, "Read One OK", Toast.LENGTH_SHORT).show();

                                JSONObject updateBody = new JSONObject();
                                try {
                                    updateBody.put("username", demoUsername);
                                    updateBody.put("password", "123456");
                                    updateBody.put("firstname", "Updated");
                                    updateBody.put("lastname", "User");
                                    updateBody.put("email", "updated_" + demoUsername + "@example.com");
                                    updateBody.put("contact", "0987654321");
                                    updateBody.put("usertype", "employee");
                                } catch (Exception ignored) {}

                                api.updateUser(studentId, demoUsername, updateBody, new CourseworkApiService.ApiCallback() {
                                    @Override
                                    public void onSuccess(Object u) {
                                        Toast.makeText(ManagerDashboardActivity.this, "Update OK", Toast.LENGTH_SHORT).show();

                                        api.deleteUser(studentId, demoUsername, new CourseworkApiService.ApiCallback() {
                                            @Override
                                            public void onSuccess(Object d) {
                                                Toast.makeText(ManagerDashboardActivity.this, "Delete OK", Toast.LENGTH_SHORT).show();
                                            }

                                            @Override
                                            public void onError(String error) {
                                                Toast.makeText(ManagerDashboardActivity.this, "Delete: " + error, Toast.LENGTH_LONG).show();
                                            }
                                        });
                                    }

                                    @Override
                                    public void onError(String error) {
                                        Toast.makeText(ManagerDashboardActivity.this, "Update: " + error, Toast.LENGTH_LONG).show();
                                    }
                                });
                            }

                            @Override
                            public void onError(String error) {
                                Toast.makeText(ManagerDashboardActivity.this, "Read One: " + error, Toast.LENGTH_LONG).show();
                            }
                        });
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(ManagerDashboardActivity.this, "Read All: " + error, Toast.LENGTH_LONG).show();
                    }
                });
            }

            @Override
            public void onError(String error) {
                Toast.makeText(ManagerDashboardActivity.this, "Create: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
        if (localDatabase != null) localDatabase.close();
    }
}