package com.example.giamsatbaitap;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.giamsatbaitap.session.Constant;
import com.example.giamsatbaitap.session.SessionManager;

public class FakeLoginActivity extends AppCompatActivity {
    Button btnlogintea, btnloginstu;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_fakelogin);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        btnloginstu=findViewById(R.id.btnloginstu);
        btnlogintea=findViewById(R.id.btnlogintea);
        btnloginstu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SessionManager.currentRole= Constant.ROLE_STUDENT;
                SessionManager.currentUserId="student_01";
                Intent stuIntent=new Intent(FakeLoginActivity.this, StudentHomeActivity.class);
                startActivity(stuIntent);
                finish();//k ve lai man fakelogin

            }
        });
        btnlogintea.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SessionManager.currentRole= Constant.ROLE_TEACHER;
                SessionManager.currentUserId="teacher_01";
                Intent teaIntent=new Intent(FakeLoginActivity.this, TeacherHomeActivity.class);
                startActivity(teaIntent);
                finish();//k ve lai man fakelogin
            }
        });


    }
}