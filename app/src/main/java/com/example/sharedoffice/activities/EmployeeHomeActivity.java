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
import com.example.sharedoffice.database.LocalDatabase;
import com.example.sharedoffice.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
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
    private Button btnFilterDate;
    private Button btnFilterStart;
    private Button btnFilterEnd;

    private String selectedDate;
    private String selectedStart;
    private String selectedEnd;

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
        btnFilterDate = findViewById(R.id.btnFilterDate);
        btnFilterStart = findViewById(R.id.btnFilterStart);
        btnFilterEnd = findViewById(R.id.btnFilterEnd);

        tvEmployeeWelcome.setText("Employee: " + sessionManager.getFullName());

        selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(new Date());
        selectedStart = "10:00";
        selectedEnd = "11:00";
        updateFilterButtons();

        btnFilterDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                selectedDate = String.format(Locale.getDefault(),
                        "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                updateFilterButtons();
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH),
                    c.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnFilterStart.setOnClickListener(v -> {
            new TimePickerDialog(this, (view, hour, minute) -> {
                selectedStart = String.format(Locale.getDefault(),
                        "%02d:%02d", hour, minute);
                updateFilterButtons();
            }, 10, 0, true).show();
        });

        btnFilterEnd.setOnClickListener(v -> {
            new TimePickerDialog(this, (view, hour, minute) -> {
                selectedEnd = String.format(Locale.getDefault(),
                        "%02d:%02d", hour, minute);
                updateFilterButtons();
            }, 11, 0, true).show();
        });

        findViewById(R.id.btnApplyFilter).setOnClickListener(v -> loadAvailableRooms());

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

    private void updateFilterButtons() {
        btnFilterDate.setText("Date: " + selectedDate);
        btnFilterStart.setText("Start: " + selectedStart);
        btnFilterEnd.setText("End: " + selectedEnd);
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

    private void loadAvailableRooms() {
        final String date = selectedDate;
        final String start = selectedStart;
        final String end = selectedEnd;

        executor.execute(() -> {
            List<String[]> rooms = new ArrayList<>();
            Cursor cursor = null;

            try {
                cursor = localDatabase.getAvailableRoomsForRange(date, start, end);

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
            tv.setText("No available rooms for "
                    + selectedDate + " " + selectedStart + "-" + selectedEnd);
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
            applyCardStyle(row);

            TextView tv = new TextView(this);
            tv.setText(roomName + "\nCapacity: " + capacity + " · " + location);
            tv.setTextColor(0xFF0F172A);
            row.addView(tv);

            Button btnRequest = new Button(this);
            btnRequest.setText("Request Booking");
            btnRequest.setOnClickListener(v -> showBookingRequestDialog(roomId, roomName));
            row.addView(btnRequest);

            llAvailableRooms.addView(row);
        }
    }

    private void showBookingRequestDialog(int roomId, String roomName) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 16, 32, 16);

        final String[] dialogDate = {selectedDate};
        final String[] dialogStart = {selectedStart};
        final String[] dialogEnd = {selectedEnd};

        final Button btnDate = new Button(this);
        btnDate.setText("Date: " + dialogDate[0]);
        btnDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                dialogDate[0] = String.format(Locale.getDefault(),
                        "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                btnDate.setText("Date: " + dialogDate[0]);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH),
                    c.get(Calendar.DAY_OF_MONTH)).show();
        });

        final Button btnStart = new Button(this);
        btnStart.setText("Start: " + dialogStart[0]);
        btnStart.setOnClickListener(v -> {
            new TimePickerDialog(this, (view, hour, minute) -> {
                dialogStart[0] = String.format(Locale.getDefault(),
                        "%02d:%02d", hour, minute);
                btnStart.setText("Start: " + dialogStart[0]);
            }, 10, 0, true).show();
        });

        final Button btnEnd = new Button(this);
        btnEnd.setText("End: " + dialogEnd[0]);
        btnEnd.setOnClickListener(v -> {
            new TimePickerDialog(this, (view, hour, minute) -> {
                dialogEnd[0] = String.format(Locale.getDefault(),
                        "%02d:%02d", hour, minute);
                btnEnd.setText("End: " + dialogEnd[0]);
            }, 11, 0, true).show();
        });

        final EditText edtPurpose = new EditText(this);
        edtPurpose.setHint("Purpose");

        layout.addView(btnDate);
        layout.addView(btnStart);
        layout.addView(btnEnd);
        layout.addView(edtPurpose);

        new AlertDialog.Builder(this)
                .setTitle("Request " + roomName)
                .setView(layout)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Submit", (dialog, which) -> {
                    String date = dialogDate[0];
                    String start = dialogStart[0];
                    String end = dialogEnd[0];
                    String purpose = edtPurpose.getText().toString().trim();

                    int employeeId = sessionManager.getUserId();

                    executor.execute(() -> {
                        long result = localDatabase.createBookingRequest(
                                employeeId, roomId, date, start, end, purpose
                        );

                        mainHandler.post(() -> {
                            if (result != -1) {
                                Toast.makeText(this, "Request submitted",
                                        Toast.LENGTH_SHORT).show();
                                loadMyBookings();
                            } else {
                                Toast.makeText(this,
                                        "Room unavailable for selected time",
                                        Toast.LENGTH_SHORT).show();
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
                        int pendingCancel = cursor.getInt(cursor.getColumnIndexOrThrow("pending_cancel"));

                        bookings.add(new String[]{
                                String.valueOf(bookingId),
                                roomName,
                                date,
                                start,
                                end,
                                status,
                                String.valueOf(pendingCancel)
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
            int pendingCancel = Integer.parseInt(b[6]);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            applyCardStyle(row);

            TextView tv = new TextView(this);
            tv.setText(roomName + "\n" + date + " " + start + "-" + end + "\nStatus: " + status);
            tv.setTextColor(getStatusColor(status));
            row.addView(tv);

            if ("Cancelled".equals(status)) {
                Button btnRemove = new Button(this);
                btnRemove.setText("Remove");
                btnRemove.setOnClickListener(v -> {
                    executor.execute(() -> {
                        int result = localDatabase.deleteBooking(bookingId);
                        mainHandler.post(() -> {
                            if (result > 0) {
                                Toast.makeText(this, "Booking removed", Toast.LENGTH_SHORT).show();
                                loadMyBookings();
                            } else {
                                Toast.makeText(this, "Remove failed", Toast.LENGTH_SHORT).show();
                            }
                        });
                    });
                });
                row.addView(btnRemove);
            } else if (pendingCancel > 0) {
                TextView tvPending = new TextView(this);
                tvPending.setText("Cancellation requested - waiting for manager approval");
                tvPending.setTextColor(0xFFB45309);
                row.addView(tvPending);
            } else {
                Button btnCancel = new Button(this);
                btnCancel.setText("Cancel Booking");
                btnCancel.setOnClickListener(v -> showCancelDialog(bookingId));
                row.addView(btnCancel);
            }

            llMyBookings.addView(row);
        }
    }

    private void showCancelDialog(int bookingId) {
        new AlertDialog.Builder(this)
                .setTitle("Cancel Booking")
                .setMessage("Submit a cancellation request to the manager?")
                .setNegativeButton("No", null)
                .setPositiveButton("Yes", (dialog, which) -> {
                    executor.execute(() -> {
                        long result = localDatabase.createCancellationRequest(
                                sessionManager.getUserId(),
                                bookingId,
                                "Cancellation requested by employee"
                        );

                        mainHandler.post(() -> {
                            if (result != -1) {
                                Toast.makeText(this, "Cancellation request submitted",
                                        Toast.LENGTH_SHORT).show();
                                loadMyBookings();
                                loadAvailableRooms();
                            } else {
                                Toast.makeText(this,
                                        "Cannot submit cancellation request",
                                        Toast.LENGTH_SHORT).show();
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