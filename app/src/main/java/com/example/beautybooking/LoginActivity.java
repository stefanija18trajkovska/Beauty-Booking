package com.example.beautybooking;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.beautybooking.databinding.ActivityLoginBinding;

public class LoginActivity extends AppCompatActivity {
    
    ActivityLoginBinding binding;
    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        //String email = binding.loginEmail.getText().toString();

        setContentView(binding.getRoot());
        
        databaseHelper = new DatabaseHelper(this);

        String email = binding.loginEmail.getText().toString();

        binding.loginButton.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {

                //Toast.makeText(LoginActivity.this, "Clicked login", Toast.LENGTH_SHORT).show();

                String email = binding.loginEmail.getText().toString().trim();
                String password = binding.loginPassword.getText().toString().trim();

                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Пополнете ги сите полиња", Toast.LENGTH_SHORT).show();
                    return;
                }

                boolean credentialsOk = databaseHelper.checkEmailPassword(email, password);

                if (!credentialsOk) {
                    Toast.makeText(LoginActivity.this, "Погрешен емаил или лозинка", Toast.LENGTH_SHORT).show();
                    return;
                }

                try {
                    String[] userData = databaseHelper.getUserData(email);
                    if (userData != null) {
                        String name = userData[0];
                        String lastName = userData[1];
                        String userType = userData[2];

                        Log.d("LOGIN_DEBUG", "userType = " + userType);

                        Intent intent;
                        if (userType.equalsIgnoreCase("Beauty salon")) {
                            intent = new Intent(getApplicationContext(), ProviderDashboardActivity.class);
                        } else {
                            intent = new Intent(getApplicationContext(), SeekerDashboardActivity.class);
                        }

                        intent.putExtra("email", email);
                        intent.putExtra("name", name);
                        intent.putExtra("last_name", lastName);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, "Грешка: userData == null", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    Log.e("LOGIN_ERROR", "Пад при login: " + e.getMessage(), e);
                    Toast.makeText(LoginActivity.this, "Настана грешка: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }

            }
        });

        binding.signupRedirectText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(LoginActivity.this, SingupActivity.class);
                startActivity(intent);
            }
        });
        
    }
}