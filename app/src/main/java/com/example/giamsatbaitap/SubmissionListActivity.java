package com.example.giamsatbaitap;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.giamsatbaitap.network.SupabaseManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;

public class SubmissionListActivity extends AppCompatActivity {
    TextView tv_assignmentTitleTeacher, tv_assignmentDeadlineTeacher;
    String urlSpecificAssignment;//JSONObject k có hàm nào lấy đc uri de cho vao ham xem bai tap tu uri, nên phải lấy string rồi chuyển về uri
    String classId,assignmentId;
    ArrayList<String> Submission_Question, Unsubmission;
    ArrayAdapter<String> adapter_Submission_Question, adapter_Unsubmission;
    ListView lvSubmission, lvUnsubmission;
    Button btnBackTea;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_submission_list);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        anhXaSpecificAssignment();
        getAssignmentInformation();
        setUpAdapter();
        showSubmissionAndUnsubmission(classId,assignmentId);
        btnBackTeaHome();
    }



    private void anhXaSpecificAssignment() {
        tv_assignmentTitleTeacher = findViewById(R.id.tv_assignmentTitleTeacher);
        tv_assignmentDeadlineTeacher = findViewById(R.id.tv_assignmentDeadlineTeacher);
        lvSubmission=findViewById(R.id.lvSubmission);
        lvUnsubmission=findViewById(R.id.lvUnSubmission);
        btnBackTea=findViewById(R.id.btnBackTea);
    }

    private void getAssignmentInformation() {
        Intent intenSpecificAssignment = getIntent();
        String assignmentInformation = intenSpecificAssignment.getStringExtra("assignmentInformation");
        try {
            JSONObject objectSpecific = new JSONObject(assignmentInformation);
            String titleSpecific = objectSpecific.getString("assignmentTitle");
            String deadlineSpecific = Utilities.formatTime(objectSpecific.getLong("assignmentDeadline"));
            assignmentId = objectSpecific.getString("assignmentId");
            classId = objectSpecific.getString("classId");

            tv_assignmentTitleTeacher.setText(titleSpecific);
            tv_assignmentDeadlineTeacher.setText("Hạn nộp: " + deadlineSpecific);

        } catch (Exception e) {
            Log.e("Error", "Lỗi đọc dữ liệu từ JSON", e);
        }
    }


    private void setUpAdapter() {
        Submission_Question=new ArrayList<>();
        Unsubmission= new ArrayList<>();
        adapter_Submission_Question = new ArrayAdapter<>(SubmissionListActivity.this, android.R.layout.simple_list_item_1,Submission_Question);
        adapter_Unsubmission= new ArrayAdapter<>(SubmissionListActivity.this, android.R.layout.simple_list_item_1,Unsubmission);
        lvSubmission.setAdapter(adapter_Submission_Question);
        lvUnsubmission.setAdapter(adapter_Unsubmission);
    }


    private void showSubmissionAndUnsubmission(String classId, String assignmentId) {
        SupabaseManager.getStudentByClass(classId, new SupabaseManager.SupabaseCallback() {
            @Override
            public void onSuccess(String studentList) {
                SupabaseManager.getSubmissionsOfAAssignemt(assignmentId, new SupabaseManager.SupabaseCallback() {
                            @Override
                            public void onSuccess(String submissionList) {
                                try {
                                    JSONArray allStudent = new JSONArray(studentList);
                                    JSONArray allSubmission = new JSONArray(submissionList);

                                    HashSet<String> studentSubmission = new HashSet<>();

                                    Submission_Question.clear();
                                    Unsubmission.clear();

                                    Boolean isLate;
                                    for (int i = 0; i < allSubmission.length(); i++) {
                                        JSONObject submissionObject = allSubmission.getJSONObject(i);
                                        JSONObject assignmentObject = submissionObject.getJSONObject("assignments");
                                        JSONObject profileObject   = submissionObject.getJSONObject("profiles");

                                        String studentId = submissionObject.getString("studentId");
                                        String studentName = profileObject.getString("full_name");
                                        String question = submissionObject.optString("question","Không có câu hỏi");
                                        long submissionTime = submissionObject.getLong("submissionTime");
                                        long assignmentDeadline = assignmentObject.getLong("assignmentDeadline");

                                       isLate = submissionTime > assignmentDeadline;
                                        Submission_Question.add(studentName + (isLate?"(NỘP MUỘN)":"") +"\n" + "( " + question+" )");
                                        studentSubmission.add(studentId);
                                    }


                                    for (int i = 0; i < allStudent.length(); i++) {
                                        JSONObject studentObject = allStudent.getJSONObject(i);
                                        String studentId = studentObject.getString("studentId");

                                        JSONObject profileObject = studentObject.getJSONObject("profiles");
                                        String studentName = profileObject.getString("full_name");

                                        if (!studentSubmission.contains(studentId)) {
                                            Unsubmission.add(studentName);
                                        }
                                    }
                                    runOnUiThread(() -> {
                                        adapter_Unsubmission.notifyDataSetChanged();
                                        adapter_Submission_Question.notifyDataSetChanged();
                                    });

                                } catch (Exception e) {
                                    Log.e("Supabase", "Lỗi đọc dữ liệu JSON từ Database server ", e);
                                    runOnUiThread(() -> Toast.makeText(SubmissionListActivity.this,
                                            "Lỗi đọc dữ liệu: " + e.getMessage(), Toast.LENGTH_LONG).show());
                                }
                            }

                            @Override
                            public void onError(String errorMessage) {
                                runOnUiThread(() -> Toast.makeText(SubmissionListActivity.this, errorMessage, Toast.LENGTH_LONG).show());
                            }
                        }
                );
            }

                @Override
                public void onError (String errorMessage){
                    runOnUiThread(()-> Toast.makeText(SubmissionListActivity.this,errorMessage,Toast.LENGTH_LONG).show());
                }
            }
        );
    }
    private void btnBackTeaHome() {
        btnBackTea.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }


}
