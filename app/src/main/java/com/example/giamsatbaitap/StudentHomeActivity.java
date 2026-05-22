package com.example.giamsatbaitap;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TabHost;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.giamsatbaitap.session.SessionManager;
import com.example.giamsatbaitap.session.Constant;

import org.json.JSONObject;

import java.util.ArrayList;

public class StudentHomeActivity extends AppCompatActivity {
    TabHost studentTabHost;
    ListView lvAssignmentList;
    ArrayList<String> listDisplay;//listDisplay la data, kich thuoc data luon thay doi khi giao vien them bai tap, nen kieu du lieu cua data la ArrayList,k dung array dc vi array co kich thuoc co dịnh
                                  //listDisplay:chứa title-thoi gian
                                 //String la kieu du lieu cua moi ptu(title-thoi gian)

    ArrayList<JSONObject> listOrginalData;
    ArrayAdapter<String> adapter;//Adapter chi quan tam kieu du lieu cua ptu trong data, chu k qtam kieu du lieu cua data


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_student_home);
        String studentId= SessionManager.currentUserId;
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        anhXaStudent();
        createStudentTab();
        setUpAdapter();
        navigateSpecificAssignment();
        showAssignmentList();


    }

    public void anhXaStudent() {
        studentTabHost = findViewById(R.id.studentTabHost);
        lvAssignmentList=findViewById(R.id.lvAssignmentList);
    }
    public void createStudentTab(){
        studentTabHost.setup();

        TabHost.TabSpec stuSpec1,stuSpec2,stuSpec3;

        stuSpec1=studentTabHost.newTabSpec("stuT1");
        stuSpec1.setContent(R.id.studenttab1);
        stuSpec1.setIndicator("Bài tập còn hạn");
        studentTabHost.addTab(stuSpec1);


        stuSpec2=studentTabHost.newTabSpec("stuT2");
        stuSpec2.setContent(R.id.studenttab2);
        stuSpec2.setIndicator("Bài tập hết hạn");
        studentTabHost.addTab(stuSpec2);


        stuSpec3=studentTabHost.newTabSpec("stuT3");
        stuSpec3.setContent(R.id.studenttab3);
        stuSpec3.setIndicator("Hỏi đáp giáo viên");
        studentTabHost.addTab(stuSpec3);

    }
    private void setUpAdapter() {
        listDisplay = new ArrayList<>();
        listOrginalData=new ArrayList<>();
        adapter = new ArrayAdapter<>(StudentHomeActivity.this, android.R.layout.simple_list_item_1,listDisplay);
        lvAssignmentList.setAdapter(adapter);
    }
    private void navigateSpecificAssignment() {
        lvAssignmentList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                JSONObject selectedAssignment = listOrginalData.get(position);
                Intent intent = new Intent(StudentHomeActivity.this,SpecificAssignmentActivity.class);
                intent.putExtra("assignmentInformation",selectedAssignment.toString());
                startActivity(intent);
            }
        });
    }
}