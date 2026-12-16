package com.example.sharedoffice.activities;

import android.app.AlertDialog;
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
import com.example.sharedoffice.api.ApiConstants;
import com.example.sharedoffice.api.CourseworkApiService;
import com.example.sharedoffice.database.LocalDatabase;
import com.example.sharedoffice.utils.SessionManager;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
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

                        boolean available = localDatabase.isRoomAvailable(id, today, "09:00", "11:00");
                        String status = available ? "Vacant" : "Booked";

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
            row.setPadding(0, 16, 0, 16);

            TextView tv = new TextView(this);
            tv.setText(name + "\nCapacity: " + capacity + " · " + location + "\nStatus: " + status);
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

        final EditText edtDate = new EditText(this);
        edtDate.setHint("Date (yyyy-MM-dd)");
        edtDate.setText(today);

        final EditText edtStart = new EditText(this);
        edtStart.setHint("Start (HH:mm)");
        edtStart.setText("09:00");

        final EditText edtEnd = new EditText(this);
        edtEnd.setHint("End (HH:mm)");
        edtEnd.setText("11:00");

        final EditText edtForUser = new EditText(this);
        edtForUser.setHint("Booked For User ID");
        edtForUser.setText(String.valueOf(sessionManager.getUserId()));

        final EditText edtPurpose = new EditText(this);
        edtPurpose.setHint("Purpose");

        layout.addView(edtDate);
        layout.addView(edtStart);
        layout.addView(edtEnd);
        layout.addView(edtForUser);
        layout.addView(edtPurpose);

        new AlertDialog.Builder(this)
                .setTitle("Book " + roomName)
                .setView(layout)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Confirm", (dialog, which) -> {
                    String date = edtDate.getText().toString().trim();
                    String start = edtStart.getText().toString().trim();
                    String end = edtEnd.getText().toString().trim();
                    String purpose = edtPurpose.getText().toString().trim();

                    int bookedFor;
                    try {
                        bookedFor = Integer.parseInt(edtForUser.getText().toString().trim());
                    } catch (Exception e) {
                        bookedFor = sessionManager.getUserId();
                    }

                    if (date.isEmpty() || start.isEmpty() || end.isEmpty()) {
                        Toast.makeText(this, "Please complete date/time", Toast.LENGTH_SHORT).show();
                        return;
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
                                Toast.makeText(this, "Booking created", Toast.LENGTH_SHORT).show();
                                loadRooms();
                            } else {
                                Toast.makeText(this, "Booking failed", Toast.LENGTH_SHORT).show();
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

                        requests.add(new String[]{
                                String.valueOf(requestId),
                                employeeName,
                                roomName,
                                date,
                                start,
                                end,
                                status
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

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(0, 16, 0, 16);

            TextView tv = new TextView(this);
            tv.setText(employeeName + " · " + roomName + "\n" + date + " " + start + "-" + end + "\nStatus: " + status);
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
                } else {
                    Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void runApiCrudDemo() {
        CourseworkApiService api = new CourseworkApiService(this);
        String studentId = "BSCS2609126";

        JSONObject body = new JSONObject();
        try {
            body.put("name", "API Demo User");
            body.put("email", "demo@example.com");
        } catch (Exception ignored) {}

        api.createStudent(studentId, new JSONObject(), new CourseworkApiService.ApiCallback() {
            @Override
            public void onSuccess(Object response) {
                Toast.makeText(ManagerDashboardActivity.this, "createStudent OK", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(ManagerDashboardActivity.this, "createStudent: " + error, Toast.LENGTH_LONG).show();
            }
        });

        api.getAllUsers(studentId, new CourseworkApiService.ApiCallback() {
            @Override
            public void onSuccess(Object response) {
                Toast.makeText(ManagerDashboardActivity.this, "getAllUsers OK", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(ManagerDashboardActivity.this, "getAllUsers: " + error, Toast.LENGTH_LONG).show();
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