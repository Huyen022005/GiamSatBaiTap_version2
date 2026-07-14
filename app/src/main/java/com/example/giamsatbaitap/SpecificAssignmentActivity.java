package com.example.giamsatbaitap;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.giamsatbaitap.network.SupabaseManager;
import com.example.giamsatbaitap.session.SessionManager;

import org.json.JSONObject;

import java.util.UUID;

public class SpecificAssignmentActivity extends AppCompatActivity {
    TextView tv_assignmentTitleStudent, tv_assignmentDeadlineStudent,tv_assignmentDescriptionStudent;
    Button btn_watch_assignment, btn_choose_submission, btn_send_submission, btnBackStu;
    EditText edtQuestion;
    String urlSpecificAssignment;//JSONObject k có hàm nào lấy đc uri de cho vao ham xem bai tap tu uri, nên phải lấy string rồi chuyển về uri
    String idSpecificAssignment;
    Uri submissionRAM;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_specific_assignment_of_student);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        anhXaSpecificAssignment();
        getAssignmentInformation();
        watchSpecificAssignment();
        chooseSubmission();
        sendSubmissionToSupabase();
        backStuHome();
    }



    private void anhXaSpecificAssignment() {
        tv_assignmentTitleStudent=findViewById(R.id.tv_assignmentTitleStudent);
        tv_assignmentDeadlineStudent=findViewById(R.id.tv_assignmentDeadlineStudent);
        tv_assignmentDescriptionStudent=findViewById(R.id.tv_assignmentDescriptionStudent);
        btn_watch_assignment=findViewById(R.id.btn_watch_assignment);
        btn_choose_submission=findViewById(R.id.btn_choose_submission);
        btn_send_submission=findViewById(R.id.btn_send_submission);
        btnBackStu=findViewById(R.id.btnBackStu);
        edtQuestion=findViewById(R.id.edtQuestion);
    }

    private void getAssignmentInformation() {
        Intent intenSpecificAssignment = getIntent();
        String assignmentInformation = intenSpecificAssignment.getStringExtra("assignmentInformation");
        try {
            JSONObject objectSpecific = new JSONObject(assignmentInformation);
            String titleSpecific= objectSpecific.getString("assignmentTitle");
            String deadlineSpecific =Utilities.formatTime (objectSpecific.getLong("assignmentDeadline"));
            String description = objectSpecific.getString("assignmentDescription");
            idSpecificAssignment= objectSpecific.getString("assignmentId");
            urlSpecificAssignment=objectSpecific.getString("assignmentPublicUrl");

            tv_assignmentTitleStudent.setText(titleSpecific);
            tv_assignmentDeadlineStudent.setText("Hạn nộp: "+deadlineSpecific);
            tv_assignmentDescriptionStudent.setText("Yêu cầu từ giáo viên: "+ description);
        }catch (Exception e) {
            Log.e("Error", "Lỗi đọc dữ liệu từ JSON",e);
        }
    }
    private void watchSpecificAssignment() {
        btn_watch_assignment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(urlSpecificAssignment));//Uri.parse(String): chuyển từ String sang Uri
                startActivity(browserIntent);//dung startActivity vi chỉ cần gọi app khác mở thôi, k cần chờ dữ liệu phản hồi gì url cần mở hết
            }
        });
    }



    private void chooseSubmission() {
        btn_choose_submission.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent chooseSubmissionIntent= new Intent(Intent.ACTION_GET_CONTENT);
                chooseSubmissionIntent.setType("*/*");
                startActivityForResult(chooseSubmissionIntent,88);
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {//onActivityResult la ham callback, he thong tu goi, k can goi trong onCreate
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode==88 &&resultCode==RESULT_OK &&data!=null){//resultCode==RESULT_OK la tin hieu phan hoi cua ung dung chua file, noi hanh dong yeu cau thanh cong, k xay ra loi
            submissionRAM=data.getData();//k khai bao la Url selectedFileUrl do Url la duong dan tep(file path), android k cho ung dung A truy cap truc tiep va file path cua ung dung B
            // Uri cho truy cap tam thoi,Uri bao quat hon: tep tren dt, gg drive, tep trong the nho ssd, dong du lieu trong danh ba dt
            Toast.makeText(SpecificAssignmentActivity.this, "Chọn file thành công", Toast.LENGTH_LONG).show();
        }
    }



    private void sendSubmissionToSupabase(){
        btn_send_submission.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (submissionRAM != null) {
                    try {//có try-catch vì hàm getBytes có throws Exception, try-catch không bọc ngoài if(fileUri!=null vì try-catch chỉ bắt Exception là lỗi xảy ra khi chạy hàm
                        //còn fileUri==null k the nao la loi xay ra khi chay ham dc, vi de ham chay dc nguoi dung phai chọn file. Neu fileUri!=null nghĩa là người dung chua chọn file
                        byte[] specificfFileBytes = SupabaseManager.getBytes(SpecificAssignmentActivity.this, submissionRAM);
                        String specificFileName = UUID.randomUUID().toString() + "." + Utilities.getFileExtension(SpecificAssignmentActivity.this,submissionRAM);//thoa man mỗi file khác nhau co tên khác nhau, nếu 2 file khác nhau mà tên giống nhau thì file sau sẽ ghi đè lên file trc
                        //ten file la String, UUID.radomUUID la đối tượng không phải chuỗi, .toString de chuyen ve chuoi
                        String question= edtQuestion.getText().toString().trim();//Chú ý: Bất cứ ô nhập liệu mà người dùng nhập đều phải dùng strim hết
                                                                                 //EditView.getText() chưa phải kiểu String, nên phải .toString() để chuyển về String
                        try{
                            JSONObject jsonSubmission = new JSONObject();
                            jsonSubmission.put("submissionId",UUID.randomUUID().toString());
                            jsonSubmission.put("studentId",SessionManager.currentUserId);
                            jsonSubmission.put("assignmentId",idSpecificAssignment);
                            jsonSubmission.put("question",question);
                            jsonSubmission.put("submissionTime",System.currentTimeMillis());

                            SupabaseManager.uploadFileToSupabase(specificfFileBytes, specificFileName, "submissions", "submissions",jsonSubmission, "submissionPublicUrl", new SupabaseManager.SupabaseCallback(){
                                public void onSuccess(String successMessage) {
                                    runOnUiThread(()->{
                                                Toast.makeText(SpecificAssignmentActivity.this, successMessage, Toast.LENGTH_LONG).show();
                                                edtQuestion.setText("");
                                            }
                                    );
                                }
                                public void onError(String errorMessage) {
                                    runOnUiThread(()-> Toast.makeText(SpecificAssignmentActivity.this, errorMessage, Toast.LENGTH_LONG).show());
                                }
                            });

                        }catch (Exception e) {
                            Log.e("Error", "onClick:Lỗi thêm dữ liệu vào JSON ", e);
                            Toast.makeText(SpecificAssignmentActivity.this,"Lỗi thêm dữ liệu vào JSON",Toast.LENGTH_LONG).show();
                        }
                    }catch (Exception e){
                        Log.e("Error", "onClick: Lỗi đọc/ghi file ",e);
                        Toast.makeText(SpecificAssignmentActivity.this,"Lỗi đọc/ghi file",Toast.LENGTH_LONG).show();
                    }
                }else {
                    Toast.makeText(SpecificAssignmentActivity.this, "Vui lòng chọn file trước", Toast.LENGTH_LONG).show();
                }

            }
        });
    }

    private void backStuHome() {
        btnBackStu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}

