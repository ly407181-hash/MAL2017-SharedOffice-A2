
package com.example.sharedoffice.activities;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sharedoffice.R;
import com.example.sharedoffice.database.LocalDatabase;
import com.example.sharedoffice.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername;
    private EditText etPassword;
    private Button btnLogin;
    private Button btnRegister;

    private LocalDatabase localDatabase;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_login);

        // Initialize UI
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
       btnRegister= findViewById(R.id.btnRegister);
        // Initialize database and session
        localDatabase = new LocalDatabase(this);
        sessionManager = new SessionManager(this);

        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Action to perform when clicked
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);

                // 2. Start the new activity
                startActivity(intent);
            }
        });
        // Login button
        btnLogin.setOnClickListener(v -> loginUser());

        // If already logged in, open correct dashboard
        if (sessionManager.isLoggedIn()) {
            openCorrectDashboard();
        }
    }




    // =========================================================
    // LOGIN USER
    // =========================================================

    private void loginUser() {

        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Validate username
        if (username.isEmpty()) {
            etUsername.setError("Please enter username");
            etUsername.requestFocus();
            return;
        }

        // Validate password
        if (password.isEmpty()) {
            etPassword.setError("Please enter password");
            etPassword.requestFocus();
            return;
        }

        Cursor cursor = null;

        try {

            // Check username and password
            cursor = localDatabase.loginUser(username, password);

            if (cursor != null && cursor.moveToFirst()) {

                int userId = cursor.getInt(
                        cursor.getColumnIndexOrThrow("user_id")
                );

                int roleId = cursor.getInt(
                        cursor.getColumnIndexOrThrow("role_id")
                );

                String dbUsername = cursor.getString(
                        cursor.getColumnIndexOrThrow("username")
                );

                String fullName = cursor.getString(
                        cursor.getColumnIndexOrThrow("full_name")
                );

                String email = cursor.getString(
                        cursor.getColumnIndexOrThrow("email")
                );

                // Get role name
                String roleName = getRoleName(roleId);

                // Check role
                if (roleName.isEmpty()) {

                    Toast.makeText(
                            this,
                            "Unknown user role",
                            Toast.LENGTH_SHORT
                    ).show();

                    sessionManager.logout();
                    return;
                }

                // Save session
                sessionManager.createSession(
                        userId,
                        dbUsername,
                        fullName,
                        email,
                        roleId,
                        roleName
                );

                Toast.makeText(
                        this,
                        "Login successful",
                        Toast.LENGTH_SHORT
                ).show();

                // Open dashboard only once
                openCorrectDashboard();

            } else {

                Toast.makeText(
                        this,
                        "Invalid username or password",
                        Toast.LENGTH_SHORT
                ).show();
            }

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Login error: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();

        } finally {

            if (cursor != null) {
                cursor.close();
            }
        }
    }

    // =========================================================
    // GET ROLE NAME
    // =========================================================

    private String getRoleName(int roleId) {

        if (roleId == 1) {
            return "Manager";
        }

        if (roleId == 2) {
            return "Employee";
        }

        return "";
    }

    // =========================================================
    // OPEN CORRECT DASHBOARD
    // =========================================================

    private void openCorrectDashboard() {

        String role = sessionManager.getRoleName();

        Intent intent;

        if ("Manager".equalsIgnoreCase(role)) {

            intent = new Intent(
                    LoginActivity.this,
                    ManagerDashboardActivity.class
            );

        } else if ("Employee".equalsIgnoreCase(role)) {

            intent = new Intent(
                    LoginActivity.this,
                    EmployeeHomeActivity.class
            );

        } else {

            Toast.makeText(
                    this,
                    "Unknown user role",
                    Toast.LENGTH_LONG
            ).show();

            sessionManager.logout();
            return;
        }

        startActivity(intent);

        // Prevent returning to LoginActivity
        finish();
    }

    // =========================================================
    // CLOSE DATABASE
    // =========================================================

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (localDatabase != null) {
            localDatabase.close();
        }
    }
}

