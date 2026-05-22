package com.example.giamsatbaitap;

import android.content.ContentResolver;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.MimeTypeMap;
import android.widget.Button;
import android.widget.EditText;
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
import com.example.giamsatbaitap.session.Constant;

import org.json.JSONObject;

import java.util.UUID;

public class TeacherHomeActivity extends AppCompatActivity {
    TabHost teacherTabHost;
    EditText edtTitleAssignment, edtDescriptionAssignment;
    Button btn_choose_assignment, btn_send_assignment;

    public static Uri assignmentRAM;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_teacher_home);
        String teacherId = SessionManager.currentUserId;
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        anhXaTeacher();
        createTeacherTab();
        chooseAssign();
        sendAssignToSupabase();

    }


    public void anhXaTeacher() {

        teacherTabHost = findViewById(R.id.teacherTabHost);
        edtTitleAssignment = findViewById(R.id.edtTitleAsssignment);
        edtDescriptionAssignment=findViewById(R.id.edtDescriptionAsssignment);
        btn_choose_assignment=findViewById(R.id.btn_choose_assignment);
        btn_send_assignment= findViewById(R.id.btn_send_assignment);
    }


    public void createTeacherTab() {
        teacherTabHost.setup();

        TabHost.TabSpec teaSpec1, teaSpec2, teaSpec3, teaSpec4;//khai bao cac tab con

        teaSpec1 = teacherTabHost.newTabSpec("teaT1");//Tao tab con, tag de phan biet cac tab voi nhau
        teaSpec1.setContent(R.id.teachertab1);//bam tab nay thi hien thi layout nao
        teaSpec1.setIndicator("Giao bài tập");
        teacherTabHost.addTab(teaSpec1);

        teaSpec2 = teacherTabHost.newTabSpec("teaT2");
        teaSpec2.setContent(R.id.teachertab2);
        teaSpec2.setIndicator("Danh sách nộp bài");
        teacherTabHost.addTab(teaSpec2);

        teaSpec3 = teacherTabHost.newTabSpec("teaT3");
        teaSpec3.setContent(R.id.teachertab3);
        teaSpec3.setIndicator("Giải đáp học sinh");
        teacherTabHost.addTab(teaSpec3);

        teaSpec4 = teacherTabHost.newTabSpec("teaT4");
        teaSpec4.setContent(R.id.teachertab4);
        teaSpec4.setIndicator("Trao đổi phụ huynh");
        teacherTabHost.addTab(teaSpec4);
    }
    private void chooseAssign() {
        btn_choose_assignment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent chooseAssignIntent= new Intent(Intent.ACTION_GET_CONTENT);
                chooseAssignIntent.setType("*/*");
                startActivityForResult(chooseAssignIntent,68);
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
                        byte[] fileBytes = SupabaseManager.getBytes(TeacherHomeActivity.this, assignmentRAM);
                        String fileName = UUID.randomUUID().toString() + "." + getFileExtension(assignmentRAM);//thoa man mỗi file khác nhau co tên khác nhau, nếu 2 file khác nhau mà tên giống nhau thì file sau sẽ ghi đè lên file trc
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
                            jsonTeacher.put("assignmentDescription",description);
                            jsonTeacher.put("assignmentCreatedTime",System.currentTimeMillis());
                            jsonTeacher.put("assignmentDeadline",System.currentTimeMillis()+(7*24*3600*1000));

                        SupabaseManager.uploadFileToSupabase(fileBytes, fileName, "assignments", "assignments", jsonTeacher, "assignmentPublicUrl", new SupabaseManager.SupabaseCallback() {
                            @Override
                            public void onSuccess(String successMessage) {
                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        Toast.makeText(TeacherHomeActivity.this, successMessage, Toast.LENGTH_LONG).show();
                                        edtTitleAssignment.setText("");
                                    }
                                });
                            }

                            @Override
                            public void onError(String errorMessage) {
                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        Toast.makeText(TeacherHomeActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                                    }
                                });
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



    //hàm tự động lấy đuôi file: phải có hàm này vì khi app giamsatbaitap lấy file từ supabase hiện lên cho học sinh, k có đuôi, app hỏi hs dùng ứng dụng nào
    // dễ xảy ra trường hợp hs chọn ứng dụng mở sai gây khó chịu khi dùng app, trg hợp k hỏi mà app mở luôn có thể hiện ra 1 đống kí tự byte khó hiểu
    // Thêm hàm này vào trong TeacherHomeActivity
    private String getFileExtension(Uri uri) {
        ContentResolver contentResolver = getContentResolver();
        MimeTypeMap mimeTypeMap = MimeTypeMap.getSingleton();
        return mimeTypeMap.getExtensionFromMimeType(contentResolver.getType(uri));
    }

}

