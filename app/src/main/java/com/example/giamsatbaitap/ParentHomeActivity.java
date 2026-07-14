package com.example.giamsatbaitap;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TabHost;
import android.widget.TextView;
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

public class ParentHomeActivity extends AppCompatActivity {
    Button btnLogoutPar;
    ListView lvUnSubmissionOnTime, lvSubmissionLate, lvUnSubmissionLate;
    ArrayList<String> unSubmissionOnTimeDisplay, submissionLateDisplay, unSubmissionLateDisplay;
    ArrayAdapter<String> unSubmissionOnTimeAdapter, submissionLateAdapter, unSubmissionLateAdapter;
    TabHost parentTabHost;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_parent_home);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        anhXaParent();
        createParentTab();
        setUpAdapter();
        showAssigmentList(SessionManager.currentClassId, SessionManager.currentUserId);
        logoutPar();
    }


    private void anhXaParent() {
        btnLogoutPar= findViewById(R.id.btnLogoutPar);
        parentTabHost = findViewById(R.id.parentTabHost);
        lvUnSubmissionOnTime = findViewById(R.id.lvUnSubmissionOnTime);
        lvSubmissionLate = findViewById(R.id.lvSubmissionLate);
        lvUnSubmissionLate = findViewById(R.id.lvUnSubmissionLate);
    }

    private void createParentTab() {
        parentTabHost.setup();

        TabHost.TabSpec parSpec1, parSpec2;

        parSpec1 = parentTabHost.newTabSpec("parT1");
        parSpec1.setContent(R.id.parenttab1);
        parSpec1.setIndicator("Bài tập còn hạn");
        parentTabHost.addTab(parSpec1);

        parSpec2 = parentTabHost.newTabSpec("parT2");
        parSpec2.setContent(R.id.parenttab2);
        parSpec2.setIndicator("Bài tập trễ hạn");
        parentTabHost.addTab(parSpec2);

    }

    private void setUpAdapter() {
        unSubmissionOnTimeDisplay = new ArrayList<>();
        submissionLateDisplay = new ArrayList<>();
        unSubmissionLateDisplay = new ArrayList<>();

        unSubmissionOnTimeAdapter = new ArrayAdapter<>(ParentHomeActivity.this, android.R.layout.simple_list_item_1, unSubmissionOnTimeDisplay);
        submissionLateAdapter = new ArrayAdapter<>(ParentHomeActivity.this, android.R.layout.simple_list_item_1, submissionLateDisplay);
        unSubmissionLateAdapter = new ArrayAdapter<>(ParentHomeActivity.this, android.R.layout.simple_list_item_1, unSubmissionLateDisplay);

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

                                            HashSet<String> submissionOnTime = new HashSet<>();
                                            HashSet<String> submissionLate = new HashSet<>();
                                            HashSet<String> unSubmissionOnTime = new HashSet<>();
                                            HashSet<String> unSubmissionLate = new HashSet<>();


                                            unSubmissionOnTimeDisplay.clear();
                                            submissionLateDisplay.clear();
                                            unSubmissionLateDisplay.clear();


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

                                                    } else {
                                                        unSubmissionOnTime.add(assignmentId);
                                                        unSubmissionOnTimeDisplay.add(assignmentTitle);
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
                                        runOnUiThread(() -> Toast.makeText(ParentHomeActivity.this, errorMessage, Toast.LENGTH_LONG).show());
                                    }
                                }
                        );
                    }

                    @Override
                    public void onError(String errorMessage) {
                        runOnUiThread(() -> Toast.makeText(ParentHomeActivity.this, errorMessage, Toast.LENGTH_LONG).show());
                    }
                }
        );
    }

    private void logoutPar() {
        btnLogoutPar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ParentHomeActivity.this,LoginActivity.class));
                finish();
            }
        });

    }

}