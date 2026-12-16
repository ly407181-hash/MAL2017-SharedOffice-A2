package com.example.sharedoffice.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sharedoffice.R;
import com.example.sharedoffice.database.LocalDatabase;
import com.example.sharedoffice.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EmployeeHomeActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private LocalDatabase localDatabase;

    private LinearLayout llAvailableRooms;
    private LinearLayout llMyBookings;
    private TextView tvEmployeeWelcome;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee_home);

        sessionManager = new SessionManager(this);
        localDatabase = new LocalDatabase(this);

        tvEmployeeWelcome = findViewById(R.id.tvEmployeeWelcome);
        llAvailableRooms = findViewById(R.id.llAvailableRooms);
        llMyBookings = findViewById(R.id.llMyBookings);

        tvEmployeeWelcome.setText("Employee: " + sessionManager.getFullName());

        findViewById(R.id.btnRefreshEmployee).setOnClickListener(v -> {
            loadAvailableRooms();
            loadMyBookings();
        });

        findViewById(R.id.btnLogoutEmployee).setOnClickListener(v -> {
            sessionManager.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        loadAvailableRooms();
        loadMyBookings();
    }

    private void loadAvailableRooms() {
        executor.execute(() -> {
            List<String[]> rooms = new ArrayList<>();
            Cursor cursor = null;

            try {
                cursor = localDatabase.getAvailableRooms();

                if (cursor != null) {
                    while (cursor.moveToNext()) {
                        int id = cursor.getInt(cursor.getColumnIndexOrThrow("room_id"));
                        String name = cursor.getString(cursor.getColumnIndexOrThrow("room_name"));
                        int capacity = cursor.getInt(cursor.getColumnIndexOrThrow("capacity"));
                        String location = cursor.getString(cursor.getColumnIndexOrThrow("location"));

                        rooms.add(new String[]{
                                String.valueOf(id),
                                name,
                                String.valueOf(capacity),
                                location == null ? "" : location
                        });
                    }
                }
            } finally {
                if (cursor != null) cursor.close();
            }

            mainHandler.post(() -> renderAvailableRooms(rooms));
        });
    }

    private void renderAvailableRooms(List<String[]> rooms) {
        llAvailableRooms.removeAllViews();

        if (rooms.isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText("No available rooms today.");
            llAvailableRooms.addView(tv);
            return;
        }

        for (String[] room : rooms) {
            int roomId = Integer.parseInt(room[0]);
            String roomName = room[1];
            String capacity = room[2];
            String location = room[3];

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(0, 16, 0, 16);

            TextView tv = new TextView(this);
            tv.setText(roomName + "\nCapacity: " + capacity + " · " + location);
            row.addView(tv);

            Button btnRequest = new Button(this);
            btnRequest.setText("Request Booking");
            btnRequest.setOnClickListener(v ->
                    showBookingRequestDialog(roomId, roomName)
            );
            row.addView(btnRequest);

            llAvailableRooms.addView(row);
        }
    }

    private void showBookingRequestDialog(int roomId, String roomName) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 16, 32, 16);

        final EditText edtDate = new EditText(this);
        edtDate.setHint("Date (yyyy-MM-dd)");
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        edtDate.setText(today);

        final EditText edtStart = new EditText(this);
        edtStart.setHint("Start (HH:mm)");
        edtStart.setText("10:00");

        final EditText edtEnd = new EditText(this);
        edtEnd.setHint("End (HH:mm)");
        edtEnd.setText("11:00");

        final EditText edtPurpose = new EditText(this);
        edtPurpose.setHint("Purpose");

        layout.addView(edtDate);
        layout.addView(edtStart);
        layout.addView(edtEnd);
        layout.addView(edtPurpose);

        new AlertDialog.Builder(this)
                .setTitle("Request " + roomName)
                .setView(layout)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Submit", (dialog, which) -> {
                    String date = edtDate.getText().toString().trim();
                    String start = edtStart.getText().toString().trim();
                    String end = edtEnd.getText().toString().trim();
                    String purpose = edtPurpose.getText().toString().trim();

                    if (date.isEmpty() || start.isEmpty() || end.isEmpty()) {
                        Toast.makeText(this, "Please complete date/time", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int employeeId = sessionManager.getUserId();

                    executor.execute(() -> {
                        long result = localDatabase.createBookingRequest(
                                employeeId, roomId, date, start, end, purpose
                        );

                        mainHandler.post(() -> {
                            if (result != -1) {
                                Toast.makeText(this, "Request submitted", Toast.LENGTH_SHORT).show();
                                loadMyBookings();
                            } else {
                                Toast.makeText(this, "Failed to submit request", Toast.LENGTH_SHORT).show();
                            }
                        });
                    });
                })
                .show();
    }

    private void loadMyBookings() {
        executor.execute(() -> {
            List<String[]> bookings = new ArrayList<>();
            Cursor cursor = null;

            try {
                cursor = localDatabase.getUserBookings(sessionManager.getUserId());

                if (cursor != null) {
                    while (cursor.moveToNext()) {
                        int bookingId = cursor.getInt(cursor.getColumnIndexOrThrow("booking_id"));
                        String roomName = cursor.getString(cursor.getColumnIndexOrThrow("room_name"));
                        String date = cursor.getString(cursor.getColumnIndexOrThrow("booking_date"));
                        String start = cursor.getString(cursor.getColumnIndexOrThrow("start_time"));
                        String end = cursor.getString(cursor.getColumnIndexOrThrow("end_time"));
                        String status = cursor.getString(cursor.getColumnIndexOrThrow("status"));

                        bookings.add(new String[]{
                                String.valueOf(bookingId),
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

            mainHandler.post(() -> renderMyBookings(bookings));
        });
    }

    private void renderMyBookings(List<String[]> bookings) {
        llMyBookings.removeAllViews();

        if (bookings.isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText("No bookings yet.");
            llMyBookings.addView(tv);
            return;
        }

        for (String[] b : bookings) {
            int bookingId = Integer.parseInt(b[0]);
            String roomName = b[1];
            String date = b[2];
            String start = b[3];
            String end = b[4];
            String status = b[5];

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(0, 16, 0, 16);

            TextView tv = new TextView(this);
            tv.setText(roomName + "\n" + date + " " + start + "-" + end + "\nStatus: " + status);
            row.addView(tv);

            Button btnCancel = new Button(this);
            btnCancel.setText("Cancel Booking");
            btnCancel.setOnClickListener(v -> showCancelDialog(bookingId));
            row.addView(btnCancel);

            llMyBookings.addView(row);
        }
    }

    private void showCancelDialog(int bookingId) {
        new AlertDialog.Builder(this)
                .setTitle("Cancel Booking")
                .setMessage("Are you sure you want to cancel this booking?")
                .setNegativeButton("No", null)
                .setPositiveButton("Yes", (dialog, which) -> {
                    executor.execute(() -> {
                        int result = localDatabase.cancelBooking(
                                bookingId,
                                sessionManager.getUserId(),
                                "Cancelled by employee"
                        );

                        mainHandler.post(() -> {
                            if (result > 0) {
                                Toast.makeText(this, "Booking cancelled", Toast.LENGTH_SHORT).show();
                                loadMyBookings();
                                loadAvailableRooms();
                            } else {
                                Toast.makeText(this, "Cancel failed", Toast.LENGTH_SHORT).show();
                            }
                        });
                    });
                })
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
        if (localDatabase != null) localDatabase.close();
    }
}