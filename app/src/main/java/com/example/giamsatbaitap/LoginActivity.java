package com.example.giamsatbaitap;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.giamsatbaitap.network.SupabaseManager;
import com.example.giamsatbaitap.session.Constant;
import com.example.giamsatbaitap.session.SessionManager;

import org.json.JSONArray;
import org.json.JSONObject;

public class LoginActivity extends AppCompatActivity {
    EditText edtEmailLogin, edtPassLogin;
    Button btnLogin, btnRegis1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        edtEmailLogin = findViewById(R.id.edtEmailLogin);
        edtPassLogin = findViewById(R.id.edtPassLogin);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegis1 = findViewById(R.id.btnRegis1);

        btnLogin.setOnClickListener(v -> performLogin());
        btnRegis1.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void performLogin() {
        String email = edtEmailLogin.getText().toString().trim();
        String password = edtPassLogin.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ email và mật khẩu", Toast.LENGTH_LONG).show();
            return;
        }

        SupabaseManager.login(email, password, new SupabaseManager.SupabaseCallback() {
            @Override
            public void onSuccess(String successMessage) {
                try {
                    JSONObject json = new JSONObject(successMessage);
                    // Lấy userId từ Supabase Auth
                    String userId = json.getJSONObject("user").getString("id");

                    // Lưu userId vào SharedPreferences để SplashActivity dùng khi mở lại app
                    SharedPreferences prefs = getSharedPreferences("USER", MODE_PRIVATE);
                    prefs.edit().putString("user_id", userId).apply();

                    // Lấy role từ bảng profiles (dùng userId làm khóa)
                    loadUserRole(userId);

                } catch (Exception e) {
                    Log.e("Login", "Lỗi parse JSON", e);
                }
            }

            @Override
            public void onError(String errorMessage) {
                runOnUiThread(() -> Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_LONG).show());
            }
        });
    }

    private void loadUserRole(String userId) {
        SupabaseManager.getData("profiles", "id", userId, new SupabaseManager.SupabaseCallback() {
            @Override
            public void onSuccess(String successMessage) {
                try {
                    JSONArray arr = new JSONArray(successMessage);
                    if (arr.length() == 0) {
                        runOnUiThread(() -> Toast.makeText(LoginActivity.this,
                                "Không tìm thấy thông tin người dùng", Toast.LENGTH_LONG).show());
                        return;
                    }

                    String role = arr.getJSONObject(0).getString("user_role");
                    SessionManager.currentUserId = userId;
                    SessionManager.currentRole = role;

                    // Tuỳ role điều hướng khác nhau
                    runOnUiThread(() -> {
                        switch (role) {
                            case Constant.ROLE_STUDENT: loadStudentInfo(userId); break;
                            case Constant.ROLE_TEACHER: loadTeacherInfo(userId); break;
                            case Constant.ROLE_PARENT:  loadParentInfo(userId);  break;
                            default: Toast.makeText(LoginActivity.this, "Role không hợp lệ", Toast.LENGTH_LONG).show();
                        }
                    });

                } catch (Exception e) {
                    Log.e("Login", "Lỗi parse profiles", e);
                }
            }

            @Override
            public void onError(String errorMessage) {
                runOnUiThread(() -> Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_LONG).show());
            }
        });
    }

    private void loadStudentInfo(String userId) {
        // Bảng students dùng studentId = userId (foreign key → profiles.id)
        SupabaseManager.getData("students", "studentId", userId, new SupabaseManager.SupabaseCallback() {
            @Override
            public void onSuccess(String successMessage) {
                try {
                    JSONArray arr = new JSONArray(successMessage);
                    if (arr.length() > 0) {
                        SessionManager.currentClassId = arr.getJSONObject(0).getString("classId");
                        runOnUiThread(() -> {
                            startActivity(new Intent(LoginActivity.this, StudentHomeActivity.class));
                            finish();
                        });
                    }
                    else {
                        // Học sinh chưa có trong bảng students
                        runOnUiThread(() -> Toast.makeText(LoginActivity.this,
                                "Không tìm thấy thông tin học sinh", Toast.LENGTH_LONG).show());
                    }
                } catch (Exception e) {
                    Log.e("Login", "Lỗi parse students", e);
                }
            }

            @Override
            public void onError(String errorMessage) {
                runOnUiThread(() -> Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_LONG).show());
            }
        });
    }

    private void loadTeacherInfo(String userId) {
        SupabaseManager.getData("teachers", "teacherId", userId, new SupabaseManager.SupabaseCallback() {
            @Override
            public void onSuccess(String successMessage) {
                try {
                    JSONArray arr = new JSONArray(successMessage);
                    if (arr.length() > 0) {
                        SessionManager.currentClassId = arr.getJSONObject(0).getString("classId");
                    }
                    runOnUiThread(() -> {
                        startActivity(new Intent(LoginActivity.this, TeacherHomeActivity.class));
                        finish();
                    });
                } catch (Exception e) {
                    Log.e("Login", "Lỗi parse teachers", e);
                }
            }

            @Override
            public void onError(String errorMessage) {
                runOnUiThread(() -> Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_LONG).show());
            }
        });
    }

    private void loadParentInfo(String userId) {
        SupabaseManager.getData("parents", "parentId", userId, new SupabaseManager.SupabaseCallback() {
            @Override
            public void onSuccess(String successMessage) {
                try {
                    JSONArray arr = new JSONArray(successMessage);
                    if (arr.length() == 0) {
                        runOnUiThread(() -> Toast.makeText(LoginActivity.this,
                                "Không tìm thấy thông tin phụ huynh", Toast.LENGTH_LONG).show());
                        return;
                    }


                    String studentCode = arr.getJSONObject(0).getString("studentCode");

                    // Dùng studentCode để tìm trong bảng students
                    SupabaseManager.getData("students", "studentCode", studentCode,
                            new SupabaseManager.SupabaseCallback() {
                                @Override
                                public void onSuccess(String successMessage) {
                                    try {
                                        JSONArray arr2 = new JSONArray(successMessage);
                                        if (arr2.length() == 0) {
                                            runOnUiThread(() -> Toast.makeText(LoginActivity.this,
                                                    "Không tìm thấy học sinh với mã này", Toast.LENGTH_LONG).show());
                                            return;
                                        }
                                        // Lấy studentId và classId của con
                                        String studentId = arr2.getJSONObject(0).getString("studentId");
                                        String classId   = arr2.getJSONObject(0).getString("classId");

                                        // Phụ huynh dùng studentId của con để xem bài
                                        SessionManager.currentUserId  = studentId;
                                        SessionManager.currentClassId = classId;

                                        runOnUiThread(() -> {
                                            startActivity(new Intent(LoginActivity.this, ParentHomeActivity.class));
                                            finish();
                                        });
                                    } catch (Exception e) {
                                        Log.e("Login", "Lỗi parse students của phụ huynh", e);
                                    }
                                }
                                @Override
                                public void onError(String errorMessage) {
                                    runOnUiThread(() -> Toast.makeText(LoginActivity.this,
                                            errorMessage, Toast.LENGTH_LONG).show());
                                }
                            });

                } catch (Exception e) {
                    Log.e("Login", "Lỗi parse parents", e);
                }
            }
            @Override
            public void onError(String errorMessage) {
                runOnUiThread(() -> Toast.makeText(LoginActivity.this,
                        errorMessage, Toast.LENGTH_LONG).show());
            }
        });
    }
}