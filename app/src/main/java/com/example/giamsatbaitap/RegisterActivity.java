package com.example.giamsatbaitap;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.giamsatbaitap.network.SupabaseManager;
import com.example.giamsatbaitap.session.Constant;

import org.json.JSONObject;

public class RegisterActivity extends AppCompatActivity {
    EditText edtName, edtEmailReg, edtPassReg, edtClass, edtStuCode;
    Spinner spiRole;
    Button btnRegis2;
    String roleSelected;
    private boolean isRegistering = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        edtName = findViewById(R.id.edtName);
        edtEmailReg = findViewById(R.id.edtEmailReg);
        edtPassReg = findViewById(R.id.edtPassReg);
        edtClass = findViewById(R.id.edtClass);
        edtStuCode = findViewById(R.id.edtStuCode); // studentCode của con (dành cho phụ huynh)
        spiRole = findViewById(R.id.spiRole);
        btnRegis2 = findViewById(R.id.btnRegis2);

        setupSpinner();
        btnRegis2.setOnClickListener(v -> performRegister());
    }

    private void setupSpinner() {
        // Hiển thị tiếng Việt cho người dùng nhưng map sang Constant bên trong
        String[] roles = {"Học sinh", "Giáo viên", "Phụ huynh"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, roles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spiRole.setAdapter(adapter);

        spiRole.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = parent.getSelectedItem().toString();
                // Map tiếng Việt → Constant
                switch (selected) {
                    case "Học sinh":  roleSelected = Constant.ROLE_STUDENT; break;
                    case "Giáo viên": roleSelected = Constant.ROLE_TEACHER; break;
                    case "Phụ huynh": roleSelected = Constant.ROLE_PARENT;  break;
                }
                edtClass.setText("");
                edtStuCode.setText("");

                // Hiện/ẩn trường tuỳ role
                if (Constant.ROLE_TEACHER.equals(roleSelected)) {
                    edtClass.setVisibility(View.VISIBLE);
                    edtStuCode.setVisibility(View.GONE);
                } else if (Constant.ROLE_PARENT.equals(roleSelected)) {
                    edtClass.setVisibility(View.GONE);
                    edtStuCode.setVisibility(View.VISIBLE);
                } else { // student
                    edtClass.setVisibility(View.VISIBLE);
                    edtStuCode.setVisibility(View.VISIBLE);
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void performRegister() {
        if (isRegistering == true) return;
        isRegistering = true;

        String fullName = edtName.getText().toString().trim();
        String email    = edtEmailReg.getText().toString().trim();
        String password = edtPassReg.getText().toString().trim();
        String classId  = edtClass.getText().toString().trim();
        String studentCode = edtStuCode.getText().toString().trim();

        if (fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ họ tên, email và mật khẩu", Toast.LENGTH_LONG).show();
            return;
        }
        if (Constant.ROLE_STUDENT.equals(roleSelected) && (classId.isEmpty() || studentCode.isEmpty())) {
            Toast.makeText(this, "Vui lòng nhập mã học sinh và tên lớp", Toast.LENGTH_LONG).show();
            return;
        }
        if (Constant.ROLE_TEACHER.equals(roleSelected) && classId.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập tên lớp", Toast.LENGTH_LONG).show();
            return;
        }
        if (Constant.ROLE_PARENT.equals(roleSelected) && studentCode.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập mã học sinh của con", Toast.LENGTH_LONG).show();
            return;
        }

        btnRegis2.setEnabled(false);
        // Bước 1: Tạo tài khoản Auth
        SupabaseManager.register(email, password, new SupabaseManager.SupabaseCallback() {
            @Override
            public void onSuccess(String successMessage) {
                try {
                    JSONObject json = new JSONObject(successMessage);
                    // Kiểm tra null trước
                    if (json.isNull("user")) {
                        runOnUiThread(() ->{
                                isRegistering = false;
                                btnRegis2.setEnabled(true);
                                Toast.makeText(RegisterActivity.this,
                                "Đăng ký thất bại: user null, kiểm tra Email Confirmation", Toast.LENGTH_LONG).show();
                        });
                         return;
                    }
                    String userId = json.getJSONObject("user").getString("id");//auth cua supabase tu cung cap id trong object user khi dang ki thanh cong
                    String accessToken = json.getString("access_token"); //auth cua supabase tu gan accesstoken trong response tra ve khi user dang ky thanh cong

                    // Bước 2: Lưu profiles sau khi Auth thành công
                    insertProfiles(userId, fullName, classId, studentCode,accessToken);
                } catch (Exception e) {
                    Log.e("Register", "Lỗi parse JSON auth", e);
                    runOnUiThread(() -> {
                        isRegistering = false;
                        btnRegis2.setEnabled(true);
                    });
                }
            }

            @Override
            public void onError(String errorMessage) {
                runOnUiThread(() -> {
                        isRegistering = false;
                        btnRegis2.setEnabled(true);
                    Toast.makeText(RegisterActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void insertProfiles(String userId, String fullName, String classId, String studentCode,String accessToken) {
        // Bước 2: Insert vào bảng profiles
        // Dùng Handler trên Main Thread để tránh lỗi
        // "Can't create handler inside thread" từ luồng OkHttp
        Log.d("Register", "insertProfiles được gọi, userId=" + userId);
        runOnUiThread(()-> {
            try {
                JSONObject profiles = new JSONObject();
                profiles.put("id", userId);           // foreign key → auth.users.id
                profiles.put("full_name", fullName); // tên hiển thị
                profiles.put("user_role", roleSelected); // "student"/"teacher"/"parent"
                Log.d("Register", "Chuẩn bị gọi insertData profiles: " + profiles.toString());

                SupabaseManager.insertDataWithToken("profiles", profiles, accessToken, new SupabaseManager.SupabaseCallback() {
                    @Override
                    public void onSuccess(String successMessage) {
                        // Bước 3: Insert vào bảng role cụ thể
                        Log.d("Register", "insertData profiles thành công");
                        runOnUiThread(() -> insertSpecificRole(userId, classId, studentCode, accessToken));
                    }

                    @Override
                    public void onError(String errorMessage) {
                        Log.e("Register", "insertData profiles lỗi: " + errorMessage);
                        runOnUiThread(() -> {
                            isRegistering = false;
                            btnRegis2.setEnabled(true);
                            Toast.makeText(RegisterActivity.this,
                                    errorMessage, Toast.LENGTH_LONG).show();
                        });
                    }
                });
            }
             catch (Exception e) {
                Log.e("Register", "Lỗi tạo JSON profiles", e);
            }
        }); // delay 1 giây chờ Supabase Auth commit xong
    }

    private void insertSpecificRole(String userId, String classId, String studentCode,String accessToken) {
        // Bước 3: Insert vào bảng students / teachers / parents
        try {
            JSONObject json = new JSONObject();
            String tableName;

            switch (roleSelected) {
                case Constant.ROLE_STUDENT:
                    tableName = "students";
                    json.put("studentId", userId);   // foreign key → profiles.id
                    json.put("studentCode",studentCode);
                    json.put("classId", classId);
                    break;
                case Constant.ROLE_TEACHER:
                    tableName = "teachers";
                    json.put("teacherId", userId);   // foreign key → profiles.id
                    json.put("classId", classId);
                    break;
                case Constant.ROLE_PARENT:
                    tableName = "parents";
                    json.put("parentId", userId);    // foreign key → profiles.id
                    json.put("studentCode", studentCode); // studentId của đứa con
                    break;
                default:
                    return;
            }

            SupabaseManager.insertDataWithToken(tableName, json,accessToken, new SupabaseManager.SupabaseCallback() {
                @Override
                public void onSuccess(String successMessage) {
                    runOnUiThread(() -> {
                        Toast.makeText(RegisterActivity.this,
                                "Đăng ký thành công!", Toast.LENGTH_LONG).show();
                        startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                        finish();
                    });
                }

                @Override
                public void onError(String errorMessage) {
                    runOnUiThread(() ->{
                            isRegistering = false;
                            btnRegis2.setEnabled(true);
                            Toast.makeText(RegisterActivity.this,
                            errorMessage, Toast.LENGTH_LONG).show();
                            });
                }
            });

        } catch (Exception e) {
            Log.e("Register", "Lỗi tạo JSON role cụ thể", e);
        }
    }

}