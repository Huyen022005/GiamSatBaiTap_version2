package com.example.giamsatbaitap;



import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TabHost;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.giamsatbaitap.network.SupabaseManager;
import com.example.giamsatbaitap.session.SessionManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.UUID;

public class TeacherHomeActivity extends AppCompatActivity {
    Button btnLogoutTea;
    TabHost teacherTabHost;
    //TAB1
    EditText edtTitleAssignment, edtDescriptionAssignment;
    Button btn_choose_assignment, btn_send_assignment;

    Uri assignmentRAM;

    //TAB2
    ListView lvAssignmentListTeacher, lvAssignmentSeen;
    ArrayList<String> listDisplay;

    ArrayList<JSONObject> listOrginalData;
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_teacher_home);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        //TAB1
        anhXaTeacher();
        createTeacherTab();
        chooseAssignmentFile();
        sendAssignToSupabase();

        //TAB2
        setUpAdapter();
        showAssignmentList();
        navigateSubmissionList();

        //Đăng xuất
        logoutTea();

    }



    private void anhXaTeacher() {
        btnLogoutTea=findViewById(R.id.btnLogoutTea);
        //TAB1
        teacherTabHost = findViewById(R.id.teacherTabHost);
        edtTitleAssignment = findViewById(R.id.edtTitleAsssignment);
        edtDescriptionAssignment=findViewById(R.id.edtDescriptionAsssignment);
        btn_choose_assignment=findViewById(R.id.btn_choose_assignment);
        btn_send_assignment= findViewById(R.id.btn_send_assignment);
        //TAB2
        lvAssignmentListTeacher=findViewById(R.id.lvAssignmentListTeacher);
    }


    private void createTeacherTab() {
        teacherTabHost.setup();

        TabHost.TabSpec teaSpec1, teaSpec2;//khai bao cac tab con

        teaSpec1 = teacherTabHost.newTabSpec("teaT1");//Tao tab con, tag de phan biet cac tab voi nhau
        teaSpec1.setContent(R.id.teachertab1);//bam tab nay thi hien thi layout nao
        teaSpec1.setIndicator("Giao bài tập");
        teacherTabHost.addTab(teaSpec1);

        teaSpec2 = teacherTabHost.newTabSpec("teaT2");
        teaSpec2.setContent(R.id.teachertab2);
        teaSpec2.setIndicator("Bài tập và nộp bài");
        teacherTabHost.addTab(teaSpec2);

    }


//TAB1
    private void chooseAssignmentFile() {
        btn_choose_assignment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent chooseFileIntent= new Intent(Intent.ACTION_GET_CONTENT);
                chooseFileIntent.setType("*/*");
                startActivityForResult(chooseFileIntent,68);//dung startActivityForResult vì phải đợi để tải byte từ file có uri đc chọn
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {//onActivityResult la ham callback, he thong tu goi, k can goi trong onCreate
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode==68 &&resultCode==RESULT_OK &&data!=null){//resultCode==RESULT_OK la tin hieu phan hoi cua ung dung chua file, noi hanh dong yeu cau thanh cong, k xay ra loi
            assignmentRAM=data.getData();//k khai bao la Url selectedFileUrl do Url la duong dan tep(file path), android k cho ung dung A truy cap truc tiep va file path cua ung dung B
            // Uri cho truy cap tam thoi,Uri bao quat hon: tep tren dt, gg drive, tep trong the nho ssd, dong du lieu trong danh ba dt
            Toast.makeText(TeacherHomeActivity.this, "Chọn file thành công", Toast.LENGTH_LONG).show();
        }
    }

    private void sendAssignToSupabase(){
        btn_send_assignment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (assignmentRAM != null) {
                    try {//có try-catch vì hàm getBytes có throws Exception, try-catch không bọc ngoài if(fileUri!=null vì try-catch chỉ bắt Exception là lỗi xảy ra khi chạy hàm
                        //còn fileUri==null k the nao la loi xay ra khi chay ham dc, vi de ham chay dc nguoi dung phai chọn file. Neu fileUri!=null nghĩa là người dung chua chọn file
                        byte[] teacherFileBytes = SupabaseManager.getBytes(TeacherHomeActivity.this, assignmentRAM);//luu toàn bộ byte trong assignment ở storage máy ảo vào byteBuffer o RAM
                        String teacherFileName = UUID.randomUUID().toString() + "." + Utilities.getFileExtension(TeacherHomeActivity.this,assignmentRAM);//thoa man mỗi file khác nhau co tên khác nhau, nếu 2 file khác nhau mà tên giống nhau thì file sau sẽ ghi đè lên file trc
                        //ten file la String, UUID.radomUUID la đối tượng không phải chuỗi, .toString de chuyen ve chuoi
                        String title = edtTitleAssignment.getText().toString().trim();//Chú ý: Bất cứ ô nhập liệu mà người dùng nhập đều phải dùng strim hết
                        String description = edtDescriptionAssignment.getText().toString().trim();
                        if (title.isEmpty()) {
                            Toast.makeText(TeacherHomeActivity.this, "Vui lòng nhập tiêu đề bài tập", Toast.LENGTH_LONG).show();
                            return;
                        }
                        try{
                            JSONObject jsonTeacher = new JSONObject();
                            jsonTeacher.put("assignmentId",UUID.randomUUID().toString());
                            jsonTeacher.put("assignmentTitle",title);
                            jsonTeacher.put("classId", SessionManager.currentClassId);
                            jsonTeacher.put("assignmentDescription",description);
                            jsonTeacher.put("assignmentCreatedTime",System.currentTimeMillis());
                           // jsonTeacher.put("assignmentDeadline",System.currentTimeMillis()+(7*24*3600*1000));
                            jsonTeacher.put("assignmentDeadline",System.currentTimeMillis()+(5*60*1000));

                            SupabaseManager.uploadFileToSupabase(teacherFileBytes, teacherFileName, "assignments", "assignments", jsonTeacher, "assignmentPublicUrl", new SupabaseManager.SupabaseCallback(){
                                public void onSuccess(String successMessage) {
                                    runOnUiThread(()->{
                                                Toast.makeText(TeacherHomeActivity.this, successMessage, Toast.LENGTH_LONG).show();
                                                edtTitleAssignment.setText("");
                                                edtDescriptionAssignment.setText("");
                                            }
                                    );
                                }
                                public void onError(String errorMessage) {
                                    runOnUiThread(()-> Toast.makeText(TeacherHomeActivity.this, errorMessage, Toast.LENGTH_LONG).show());
                                }
                            });


                        }catch (Exception e) {
                            Log.e("Error", "onClick:Lỗi thêm dữ liệu vào JSON ", e);
                            Toast.makeText(TeacherHomeActivity.this,"Lỗi thêm dữ liệu vào JSON",Toast.LENGTH_LONG).show();
                        }
                    }catch (Exception e){
                        Log.e("Error", "onClick: Lỗi đọc/ghi file ",e);
                        Toast.makeText(TeacherHomeActivity.this,"Lỗi đọc/ghi file",Toast.LENGTH_LONG).show();
                    }
                }else {
                    Toast.makeText(TeacherHomeActivity.this, "Vui lòng chọn file trước", Toast.LENGTH_LONG).show();
                }

            }
        });
    }

    //TAB2
    private void setUpAdapter() {
        listDisplay = new ArrayList<>();
        listOrginalData=new ArrayList<>();
        adapter = new ArrayAdapter<>(TeacherHomeActivity.this, android.R.layout.simple_list_item_1,listDisplay);
        lvAssignmentListTeacher.setAdapter(adapter);
    }

    private void showAssignmentList() {
        SupabaseManager.getAssignmentsList(SessionManager.currentClassId, new SupabaseManager.SupabaseCallback() {
            @Override
            public void onSuccess(String responseBody) {//responBody là response.body().string()
                try {
                    JSONArray jsonBody = new JSONArray(responseBody);//chuyen thanh JSONArray de phan tach tuong bai tap khac nhau voi nhau
                    listDisplay.clear();//phải xóa 1 lan trước khi giao vien them bai tap moi
                    listOrginalData.clear();//phải xóa 1 lan trước khi giao vien them bai tap moi

                    for(int i=0;i<jsonBody.length();i++){
                        JSONObject object = jsonBody.getJSONObject(i);
                        listOrginalData.add(object);

                        String title = object.getString("assignmentTitle");
                        String assignmentCreatedTime = Utilities.formatTime(object.getLong("assignmentCreatedTime"));

                        String assignmentDeadline = Utilities.formatTime(object.getLong("assignmentDeadline"));

                        String title_deadline = title +"( "+assignmentCreatedTime+" - "+assignmentDeadline+" )";
                        listDisplay.add(title_deadline);

                    }
                    runOnUiThread(()->adapter.notifyDataSetChanged());
                }catch(Exception e){
                    Log.e("Error", "Lỗi đọc dữ liệu JSON từ server",e);
                }
            }
            @Override
            public void onError(String errorMessage) {
                runOnUiThread(()-> Toast.makeText(TeacherHomeActivity.this,errorMessage,Toast.LENGTH_LONG).show());
            }
        });
    }

    private void navigateSubmissionList() {
        lvAssignmentListTeacher.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                JSONObject selectedAssignment = listOrginalData.get(position);
                Intent intent = new Intent(TeacherHomeActivity.this, SubmissionListActivity.class);
                intent.putExtra("assignmentInformation",selectedAssignment.toString());
                startActivity(intent);
            }
        });
    }
    private void logoutTea() {
        btnLogoutTea.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(TeacherHomeActivity.this,LoginActivity.class));
                finish();
            }
        });
    }

}


