package com.example.sharedoffice.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sharedoffice.R;
import com.example.sharedoffice.database.LocalDatabase;

public class RegisterActivity extends AppCompatActivity {

    private EditText edtFullName;
    private EditText edtUsername;
    private EditText edtEmail;
    private EditText edtPhone;
    private EditText edtPassword;
    private EditText edtConfirmPassword;

    private Button btnRegister;
    private Button btnBackToLogin;

    private LocalDatabase localDatabase;

    // IMPORTANT:
    // Confirm that role_id = 2 represents Employee
    // in your DatabaseHelper role seed data.
    private static final int EMPLOYEE_ROLE_ID = 2;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_register);

        // Initialise database
        localDatabase = new LocalDatabase(this);

        // Connect XML components
        edtFullName = findViewById(R.id.edtRegisterFullName);
        edtUsername = findViewById(R.id.edtRegisterUsername);
        edtEmail = findViewById(R.id.edtRegisterEmail);
        edtPhone = findViewById(R.id.edtRegisterPhone);
        edtPassword = findViewById(R.id.edtRegisterPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);

        btnRegister = findViewById(R.id.btnRegister);
        btnBackToLogin = findViewById(R.id.btnBackToLogin);

        // Register button
        btnRegister.setOnClickListener(v -> registerAccount());

        // Back to Login
        btnBackToLogin.setOnClickListener(v -> finish());
    }


    // =====================================================
    // REGISTER NEW EMPLOYEE ACCOUNT
    // =====================================================

    private void registerAccount() {

        String fullName =
                edtFullName.getText().toString().trim();

        String username =
                edtUsername.getText().toString().trim();

        String email =
                edtEmail.getText().toString().trim();

        String phone =
                edtPhone.getText().toString().trim();

        String password =
                edtPassword.getText().toString();

        String confirmPassword =
                edtConfirmPassword.getText().toString();


        // 1. Validate empty fields

        if (fullName.isEmpty() ||
                username.isEmpty() ||
                email.isEmpty() ||
                phone.isEmpty() ||
                password.isEmpty() ||
                confirmPassword.isEmpty()) {

            Toast.makeText(
                    this,
                    "Please complete all fields",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }


        // 2. Validate email

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

            edtEmail.setError("Enter a valid email address");
            edtEmail.requestFocus();

            return;
        }


        // 3. Validate password length

        if (password.length() < 6) {

            edtPassword.setError(
                    "Password must contain at least 6 characters"
            );

            edtPassword.requestFocus();

            return;
        }


        // 4. Confirm password

        if (!password.equals(confirmPassword)) {

            edtConfirmPassword.setError(
                    "Passwords do not match"
            );

            edtConfirmPassword.requestFocus();

            return;
        }


        // 5. Check duplicate username

        if (localDatabase.isUsernameExists(username)) {

            edtUsername.setError(
                    "Username already exists"
            );

            edtUsername.requestFocus();

            return;
        }


        // 6. Insert new employee into SQLite

        long result = localDatabase.registerUser(
                EMPLOYEE_ROLE_ID,
                username,
                password,
                fullName,
                email,
                phone
        );


        // 7. Check registration result

        if (result != -1) {

            Toast.makeText(
                    this,
                    "Registration successful! Please login.",
                    Toast.LENGTH_LONG
            ).show();

            // Return to LoginActivity
            Intent intent = new Intent(
                    RegisterActivity.this,
                    LoginActivity.class
            );

            // Remove registration screen from back stack
            intent.setFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP |
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

            startActivity(intent);
            finish();

        } else {

            Toast.makeText(
                    this,
                    "Registration failed. Please try again.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (localDatabase != null) {
            localDatabase.close();
        }
    }
}
