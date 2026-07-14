package com.example.giamsatbaitap;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TabHost;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.giamsatbaitap.network.SupabaseManager;
import com.example.giamsatbaitap.session.SessionManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;

public class StudentHomeActivity extends AppCompatActivity {
    Button btnLogoutStu;
    TabHost studentTabHost;

    ListView lvUnSubmissionOnTime, lvSubmissionLate, lvUnSubmissionLate;
    ArrayList<String> unSubmissionOnTimeDisplay, submissionLateDisplay, unSubmissionLateDisplay;
    ArrayList<JSONObject> unSubmissionOnTimeOrginal, submissionLateOrginal, unSubmissionLateOrginal;
    ArrayAdapter<String> unSubmissionOnTimeAdapter, submissionLateAdapter, unSubmissionLateAdapter;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_student_home);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        anhXaStudent();
        createStudentTab();
        setUpAdapter();
        navigateSpecificAssignment();
        showAssigmentList(SessionManager.currentClassId, SessionManager.currentUserId);
        logoutStu();

    }



    private void anhXaStudent() {
        btnLogoutStu=findViewById(R.id.btnLogoutStu);
        studentTabHost = findViewById(R.id.studentTabHost);
        lvUnSubmissionOnTime = findViewById(R.id.lvUnSubmissionOnTime);
        lvSubmissionLate = findViewById(R.id.lvSubmissionLate);
        lvUnSubmissionLate = findViewById(R.id.lvUnSubmissionLate);
    }

    private void createStudentTab() {
        studentTabHost.setup();

        TabHost.TabSpec stuSpec1, stuSpec2;

        stuSpec1 = studentTabHost.newTabSpec("stuT1");
        stuSpec1.setContent(R.id.studenttab1);
        stuSpec1.setIndicator("Bài tập còn hạn");
        studentTabHost.addTab(stuSpec1);


        stuSpec2 = studentTabHost.newTabSpec("stuT2");
        stuSpec2.setContent(R.id.studenttab2);
        stuSpec2.setIndicator("Bài tập hết hạn");
        studentTabHost.addTab(stuSpec2);



    }

    private void setUpAdapter() {
        unSubmissionOnTimeDisplay = new ArrayList<>();
        submissionLateDisplay = new ArrayList<>();
        unSubmissionLateDisplay = new ArrayList<>();

        unSubmissionOnTimeOrginal = new ArrayList<>();
        submissionLateOrginal = new ArrayList<>();
        unSubmissionLateOrginal = new ArrayList<>();

        unSubmissionOnTimeAdapter = new ArrayAdapter<>(StudentHomeActivity.this, android.R.layout.simple_list_item_1, unSubmissionOnTimeDisplay);
        submissionLateAdapter = new ArrayAdapter<>(StudentHomeActivity.this, android.R.layout.simple_list_item_1, submissionLateDisplay);
        unSubmissionLateAdapter = new ArrayAdapter<>(StudentHomeActivity.this, android.R.layout.simple_list_item_1, unSubmissionLateDisplay);

        lvUnSubmissionOnTime.setAdapter(unSubmissionOnTimeAdapter);
        lvSubmissionLate.setAdapter(submissionLateAdapter);
        lvUnSubmissionLate.setAdapter(unSubmissionLateAdapter);
    }

    private void showAssigmentList(String classId, String studentId) {
        SupabaseManager.getAssignmentsList(classId, new SupabaseManager.SupabaseCallback() {
                    @Override
                    public void onSuccess(String assignmentList) {
                        SupabaseManager.getSubmissionsOfAStudent(studentId, new SupabaseManager.SupabaseCallback() {
                                    @Override
                                    public void onSuccess(String submissionList) {
                                        try {
                                            JSONArray allAssignment = new JSONArray(assignmentList);
                                            JSONArray allSubmission = new JSONArray(submissionList);

                                            HashSet<String> submissionOnTime = new HashSet<>();//đã nộp đúng hạn
                                            HashSet<String> submissionLate = new HashSet<>();//đã nộp muộn hạn
                                            HashSet<String> unSubmissionOnTime = new HashSet<>();//chưa nộp còn hạn
                                            HashSet<String> unSubmissionLate = new HashSet<>();//chưa nộp hết hạn


                                            unSubmissionOnTimeDisplay.clear();
                                            submissionLateDisplay.clear();
                                            unSubmissionLateDisplay.clear();

                                            unSubmissionOnTimeOrginal.clear();
                                            submissionLateOrginal.clear();
                                            unSubmissionLateOrginal.clear();


                                            for (int i = 0; i < allSubmission.length(); i++) {

                                                JSONObject submissionObject = allSubmission.getJSONObject(i);
                                                long submissionTime = submissionObject.getLong("submissionTime");


                                                JSONObject assignmentObject = submissionObject.getJSONObject("assignments");
                                                String assignmentTitle = assignmentObject.getString("assignmentTitle");
                                                long assignmentDeadline = assignmentObject.getLong("assignmentDeadline");
                                                String assignmentId= assignmentObject.getString("assignmentId");


                                                if (submissionTime > assignmentDeadline) {
                                                    submissionLate.add(assignmentId);
                                                    submissionLateDisplay.add(assignmentTitle);
                                                    submissionLateOrginal.add(assignmentObject);

                                                } else{
                                                    submissionOnTime.add(assignmentId);
                                                }
                                            }


                                            for (int i = 0; i < allAssignment.length(); i++) {
                                                JSONObject assignmentObject = allAssignment.getJSONObject(i);
                                                String assignmentTitle = assignmentObject.getString("assignmentTitle");
                                                String assignmentId = assignmentObject.getString("assignmentId");
                                                long assignmentDeadline = assignmentObject.getLong("assignmentDeadline");

                                                if (!submissionLate.contains(assignmentId) && !submissionOnTime.contains(assignmentId)) {
                                                    if (System.currentTimeMillis() > assignmentDeadline) {
                                                        unSubmissionLate.add(assignmentId);
                                                        unSubmissionLateDisplay.add(assignmentTitle);
                                                        unSubmissionLateOrginal.add(assignmentObject);
                                                    }
                                                    else {
                                                        unSubmissionOnTime.add(assignmentId);
                                                        unSubmissionOnTimeDisplay.add(assignmentTitle);
                                                        unSubmissionOnTimeOrginal.add(assignmentObject);
                                                    }
                                                }
                                            }
                                            runOnUiThread(() -> {
                                                unSubmissionOnTimeAdapter.notifyDataSetChanged();
                                                submissionLateAdapter.notifyDataSetChanged();
                                                unSubmissionLateAdapter.notifyDataSetChanged();
                                            });

                                        } catch (Exception e) {
                                            Log.e("Supabase", "Lỗi đọc dữ liệu JSON từ Database server ", e);
                                        }
                                    }

                                    @Override
                                    public void onError(String errorMessage) {
                                        runOnUiThread(() -> Toast.makeText(StudentHomeActivity.this, errorMessage, Toast.LENGTH_LONG).show());
                                    }
                                }
                        );
                    }

                    @Override
                    public void onError(String errorMessage) {
                        runOnUiThread(() -> Toast.makeText(StudentHomeActivity.this, errorMessage, Toast.LENGTH_LONG).show());
                    }
                }
        );
    }


    private void navigateSpecificAssignment() {
        lvUnSubmissionOnTime.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                JSONObject selectedAssignment = unSubmissionOnTimeOrginal.get(position);
                Intent intentStudentHome = new Intent(StudentHomeActivity.this, SpecificAssignmentActivity.class);
                intentStudentHome.putExtra("assignmentInformation", selectedAssignment.toString());
                startActivity(intentStudentHome);
            }
        });

        lvSubmissionLate.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                JSONObject selectedAssignment = submissionLateOrginal.get(position);
                Intent intentStudentHome = new Intent(StudentHomeActivity.this, SpecificAssignmentActivity.class);
                intentStudentHome.putExtra("assignmentInformation", selectedAssignment.toString());
                startActivity(intentStudentHome);
            }
        });

        lvUnSubmissionLate.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                JSONObject selectedAssignment = unSubmissionLateOrginal.get(position);
                Intent intentStudentHome = new Intent(StudentHomeActivity.this, SpecificAssignmentActivity.class);
                intentStudentHome.putExtra("assignmentInformation", selectedAssignment.toString());
                startActivity(intentStudentHome);
            }
        });
    }
    private void logoutStu() {
        btnLogoutStu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(StudentHomeActivity.this, LoginActivity.class));
                finish();
            }
        });
    }

}


