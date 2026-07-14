package com.example.giamsatbaitap.network;

import android.content.Context;
import android.net.Uri;
import android.util.Log;
import androidx.annotation.NonNull;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.IOException;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class SupabaseManager {
        private static final String SUPABASE_DATABASE_URL="https://eyxpaucztuaxemvpttnu.supabase.co/rest/v1/";//duong dan den database
        private static final String SUPABASE_STORAGE_URL="https://eyxpaucztuaxemvpttnu.supabase.co/storage/v1/object/";//dường dẫn đến storage
        private static final String SUPABASE_KEY="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImV5eHBhdWN6dHVheGVtdnB0dG51Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3Nzg3NjQyNjAsImV4cCI6MjA5NDM0MDI2MH0.o79SpQNVVcCqmEisYaPaHvMgGMWe18Npq722y8AiFp0";
        private static final String SUPABASE_AUTH_URL="https://eyxpaucztuaxemvpttnu.supabase.co/auth/v1/";
        private static OkHttpClient client = new OkHttpClient();//OkHttpClient đóng vai trò là trinh duyet web, để tải được file lên supabase; OkHttpClient rất nặng nên 1 mobile app chỉ tạo duy nhất 1 OkHttpClient,
                                                               // mỗi khi 1 giáo viên nào đó tải file lên thì là đang dùng chính OkHttpClient duy nhất đó. Hàm tải file gốc từ google server hoặc từ storage trong điện thoại về RAM
                                                              //Tránh các file khác nhau nhưng có tên trùng nhau, file sau đè lên file trước, tên file dùng UUID.random(): tạo cho mỗi file 1 ten ngau nhien, xác suất trùng tên file bằng 0




        //Interface Callback: lý do tạo vì upFileToSupabase và saveFileToSupabase đều chạy ở luồng phụ, chỉ có Main Thread(TeacherHomeActivity, StudentHomeActivity,Register, Login) mới hiện đc thông báo ra màn hình nên tạo Interface Callback để truyền thông báo ra MainThread
        public interface SupabaseCallback{//Tùy thời điểm, có thể là MainThread gọi callback, hoặc Supabase gọi callback nhưng thấy quá trình chọn file, gửi file lên storage, database đều là supabase gọi callback nên đặt tên interface là SupabaseCallback
            void onSuccess(String successMessage);
            void onError(String errorMessage);
        }



        //Hàm đổi lấy byte file gốc, rồi chuyển byte file gốc lên RAM
        public static byte[] getBytes( Context context,Uri uri) throws Exception{//throws Exception nghia la ham nay co the gap loi nhu file k ton tai, loi doc/ghi, quyen truy cap
                                                                                 //neu gap loi, k xu ly loi o day ma nem loi nay ra ngoai, cho noi nao do goi ham nay xu ly

            InputStream inputStream = context.getContentResolver().openInputStream(uri);//neu file luu trong gg drive, onedrive,thuc chat cac file nay nam o server gg, duong ong inputStream (trong RAM) tải tung bit 0,1 ve RAM
                                                                                       //neu file co san o storage dien thoai, duong ong inputStream cung tai tung bit 0,1 ve RAM
            ByteArrayOutputStream byteBuffer= new ByteArrayOutputStream();//xo de hứng byte tu inputStream, vi inputStream va byteBuffer mac du cung trong RAM nhung k co ket noi vat ly nen can buffer de chuyen byte
            int bufferSize=1024;
            byte[] buffer = new byte[bufferSize];//inputStream->buffer->byteBuffer
            int len;//so byte thuc te ma buffer đọc đc tu inputStream
            while((len=inputStream.read(buffer))!=-1){//so byte thuc te buffer doc dc tu inputStream vẫn khác 0(len=-1 nghĩa là inputStream rỗng)
                byteBuffer.write(buffer,0,len);//buffer: nguồn, 0: chỉ số bắt đầu lấy từ buffer, len: từ chỉ số 0 lấy đúng len byte
            }
            //inputStream rỗng
            return byteBuffer.toByteArray();//byteBuffer là đối tương chứa nhiều thứ, không chỉ chứa mỗi byte lấy tu buffer, lenh de byteBuffer loc lay cac byte nhan tu buffer
                                            //Gỉa sử trường hợp k cần Storage của Supabase, link lưu ở Database của supabase là link dẫn đến file trong storage điện thoại giáo viên
                                           // hoặc file trong tài khoản gg drive,onedrive của giáo viên, k thể vì tính bảo mật nên cần storage trong supabase để lưu file vật lý pdf, docs,... rất nặng
        }


        /**
        *Hàm chuyển file gốc từ RAM lên Storage của supabase
         * bucketName:"assignment"(Giao vien) hoac "submissions"(Hoc sinh), bản chất giống với tableName nhưng "assignments,submissions" lưu vào Storage thì dùng bucketName, lưu vào Database thì dùng tableName
         * jsonBody:là biến tong quát de khi gọi sẽ thay jsonTeacher, jsonStudent vào
         * urlColumnName:Tên cột chứa link file ("assignmentPublicFileUrl" hoặc "submitFileUrl")
        */
        public static void uploadFileToSupabase(byte[] fileBytes,String fileName, String bucketName, String tabbleName,JSONObject jsonBoday,
                                                String urlColumnName,SupabaseCallback callback){
        String uploadUrl= SUPABASE_STORAGE_URL+ bucketName +"/"+ fileName;
        String assignmentPublicUrl= SUPABASE_STORAGE_URL+"public/"+ bucketName +"/"+ fileName;
        RequestBody body = RequestBody.create(fileBytes);
        Request request = new Request.Builder().url(uploadUrl).addHeader("apikey",SUPABASE_KEY).addHeader("Authorization","Bearer "+SUPABASE_KEY).post(body).build();//request.newBuilder() là xay 1 request tu 1 request cu; new Request.Builder() la xay 1 cai hoan toan moi
                                                                                                                                                                                       //get la lay du lieu tu server, post la dua du lieu len server

            client.newCall(request).enqueue(new Callback() {//OkHttpClient gọi luồng phụ của nó thực hiện yêu cầu truy cập tải file lên supabase
                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {//Lỗi trong quá trình truyền , thường là lỗi kết nối mạng khiến byte của các file chưa đến được supabase
                    Log.e("Supabase","Upload thất bài",e);//tag"Supabase" dể phân biệt với các tag "Login", "Register" trong logcat, de dang go tim log ve supabase de debug
                    if(callback!=null){//callback có 2 trường hợp: hoặc là trỏ vào object cụ thể, hoặc là trỏ vào null, callback trỏ vào null mà gọi đến hàm onError là app lỗi luôn
                        callback.onError("Lỗi kết nối mạng, tải file thất bại");//báo lỗi vì đây là hàm onFailure,k liên quan gì đến callback trỏ vào object cụ thể cả,còn callback phải trỏ vào object cụ thể mới truy cập dduoc hàm onError
                    }
                }

                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                    if(response.isSuccessful()){
                        Log.d("Supabase", "onResponse: Upload thành công ");//k thông báo thành công lưu vào Storage supabase vì thành công lưu vào Database supabase hiển nhiên thành công ở Storage supabase,nên chỉ thông báo thành công ở Database thôi
                        //Upload lên Storage thành công, lưu url vào Database
                        try{
                            jsonBoday.put(urlColumnName,assignmentPublicUrl);//ban đầu jsonTeacher{id:..title:..teacherId:..createdTime..deadline,chạy dòng này jsonTeacher sẽ có thêm 1 cột là urlColumnName chưa url public dan den file bt luu o storage supabase
                            saveToSupabaseDatabase(tabbleName,jsonBoday,callback);//sau khi jsonTeacher đc thêm trường publicUrl ở dòng trên, thì nó đủ tất cả thông tin để lưu vào Database
                        }catch(Exception e){
                            Log.e("Error", "onResponse: Lỗi thêm dữ liệu URL vào JSON ",e);
                            if(callback!=null) callback.onError("Lỗi thêm dữ liệu URL vào JSON");
                        }

                    }
                    //đã đến đc supabase, nhưng lỗi key, hoặc lỗi logic nào đấy nên supabase k cho vào
                    else {
                        Log.e("Supabase", "onResponse: Lỗi Storage ở server " + response.code());//"lỗi ở server" nghĩa là lỗi ở vị trí server, k nam trên đường truyền, chứ k phải là server nó mắc lỗi
                                                                                               //lỗi này có thể do chính người dùng sai key, hoặc do bộ nhớ ở server đầy
                                                                                               //response.code là các số: 403, 404 và response là đối tượng mà supabase gửi lại cho app giamsatbaitap
                        if(callback!=null) callback.onError("Lỗi ở Storage server(Code: "+response.code()+")");//Phải thông báo ở bất cứ lỗi nào vì chắc chắn có lỗi thì k thể luu thành công ở Database nên hiện ra màn hình luôn
                    }

                response.close();//đóng response để k rò ri bộ nhớ
                }
            });
    }


    //Ham luu các thông tin của assignment, submission vào Database Supabase
    public static void saveToSupabaseDatabase(String tableName,JSONObject jsonBody, SupabaseCallback callback){
       String objectDatabaseUrl = SUPABASE_DATABASE_URL+ tableName;

            //Tạo body của request de gui len database
            MediaType JSON = MediaType.parse("application/json;charset=utf-8");//MediaType để biết dữ liệu gửi lên thuộc kieu dữ liệu gì: application/json thì là JSON, application/pdf thì là PDF
                                                                                         //utf-8 giúp gửi đc tiếng việt,..., .parse() biến chuỗi "application/json,charset=utf-8" thành đối tượng MediaType là JSON
            RequestBody body = RequestBody.create(jsonBody.toString(),JSON);
            Request request = new Request.Builder().url(objectDatabaseUrl).addHeader("apikey",SUPABASE_KEY).addHeader("Authorization", "Bearer "+SUPABASE_KEY).addHeader("Content-Type","application/json")
                             .addHeader("Prefer","return=minimal")//yeu cau server luu xong k tra object ve(do client nhieu khi can ngay object moi tao) nhung cho nay k can de tiet kiem mang vì object trả về dạng:"id:..., title:..., publicFileUrl:...,", chi can tra ve OK 200, 404,hoặc 403
                             .post(body).build();
            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    Log.e("Supabase", "onFailure:Lỗi khi kết nối Database",e);
                    if(callback != null) callback.onError("Lỗi kết nối mạng, không kết nối được Database server");
                }

                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                    if(response.isSuccessful()){
                        Log.d("Supabase", "onResponse:Lưu bài tập vào Database thành công");
                        if(callback!=null) callback.onSuccess("Gửi bài tập lên hệ thống thành công");
                    }
                  else{
                        Log.e("Supabase", "onResponse: Lỗi ở Database server: "+response.code());
                        if(callback!=null) callback.onError("Lỗi lưu thông tin bài tập ở Database server (Code: "+response.code()+")");
                    }
                    response.close();
            }
        });
        }

        public static void getAssignmentsList(String classId, SupabaseCallback callback){//lấy danh sách bài tập theo mã lớp
            String assignmentsDatabaseUrl=SUPABASE_DATABASE_URL+ "assignments?classId=eq."+Uri.encode(classId)+"&order=assignmentDeadline.asc";//oder: yeu cau, .asc: sắp xếp theo thời gian tăng dần
            Request request = new Request.Builder().url(assignmentsDatabaseUrl).addHeader("apikey",SUPABASE_KEY).addHeader("Authorization","Bearer "+SUPABASE_KEY).get().build();
            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    Log.e("Supabase", "onFailure: Lỗi kết nối Database",e);
                    if(callback!=null) callback.onError("Lỗi kết nối mạng, không thể kết nối với Database server");
                }

                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                    if(response.isSuccessful()){
                        Log.d("Supabase", "onResponse: Lấy danh sách bài tập từ Database thành công");
                        if(callback!=null&&response.body()!=null) callback.onSuccess(response.body().string());//với okhttp muốn lay du lieu tu JSON phai dung response.body().string(), dùng .toString() là sai luôn
                    }
                    else{
                        Log.e("Supabase", "onResponse: Lỗi ở Database server"+response.code());
                        if(callback!=null) callback.onError("Lỗi lấy danhh sách bài tập tại Database server ("+response.code()+")");
                    }
                    response.close();
                }
            });
        }

        public static void getSubmissionsOfAAssignemt(String assignmentId,SupabaseCallback callback){//lấy danh sách nộp bài theo mã bài tập
           String submissionsDatabaseUrl=SUPABASE_DATABASE_URL+"submissions?assignmentId=eq."+Uri.encode(assignmentId)+"&select=*,assignments(assignmentDeadline),profiles(full_name)";
            Request request=new Request.Builder().url(submissionsDatabaseUrl).addHeader("apikey",SUPABASE_KEY).addHeader("Authorization","Bearer "+SUPABASE_KEY).get().build();
            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    Log.e("Supabase", "onFailure: Lỗi kết nối Database ",e );
                    if(callback!=null) callback.onError("Lỗi kết nối mạng, không thể kết nối với Database server");
                }
                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                    if(response.isSuccessful()){
                        Log.d("Supabase", "onResponse: Lấy danh sách bài nộp từ Database thành công");
                        if(callback!=null&&response.body()!=null) callback.onSuccess(response.body().string());//dĩ nhiên callback phải có dk khác null,có thể vì 1 lý do nào đó response.body rỗng, phải đảm bảo response.body k rỗng
                    }
                    else{
                        Log.e("Supabase", "onResponse:Lỗi ở Database server"+response.code());
                        if(callback!=null) callback.onError("Lỗi lấy danh sách bài làm tại Database server("+response.code()+")");
                    }
                    response.close();
                }
            });
        }
    public static void getSubmissionsOfAStudent(String studentId,SupabaseCallback callback){

        String submissionsDatabaseUrl=SUPABASE_DATABASE_URL+"submissions?studentId=eq."+Uri.encode(studentId)+"&select=*,assignments(assignmentTitle,assignmentDeadline,assignmentDescription,assignmentId,assignmentPublicUrl)";
        Request request=new Request.Builder().url(submissionsDatabaseUrl).addHeader("apikey",SUPABASE_KEY).addHeader("Authorization","Bearer "+SUPABASE_KEY).get().build();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                Log.e("Supabase", "onFailure: Lỗi kết nối Database ",e );
                if(callback!=null) callback.onError("Lỗi kết nối mạng, không thể kết nối với Database server");
            }
            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                if(response.isSuccessful()){
                    Log.d("Supabase", "onResponse: Lấy danh sách bài nộp từ Database thành công");
                    if(callback!=null&&response.body()!=null) callback.onSuccess(response.body().string());//dĩ nhiên callback phải có dk khác null,có thể vì 1 lý do nào đó response.body rỗng, phải đảm bảo response.body k rỗng
                }
                else{
                    Log.e("Supabase", "onResponse:Lỗi ở Database server"+response.code());
                    if(callback!=null) callback.onError("Lỗi lấy danh sách bài làm tại Database server("+response.code()+")");
                }
                response.close();
            }
        });
    }
        public static void getStudentByClass(String classId, SupabaseCallback callback){
            String studentDatabaseUrl = SUPABASE_DATABASE_URL+"students?classId=eq."+Uri.encode(classId)+"&select=studentId,studentCode,profiles(full_name)";
            Request request=new Request.Builder().url(studentDatabaseUrl).addHeader("apikey",SUPABASE_KEY).addHeader("Authorization","Bearer "+SUPABASE_KEY).get().build();
            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    Log.e("Supabase", "onFailure:Lỗi kết nối Database ",e);
                    if(callback!=null) callback.onError("Lỗi kết nối mạng, không thể kết nối với Database server");

                }
                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                    if(response.isSuccessful()){
                        Log.d("Supabase", "onResponse:Lấy danh sách học sinh trong lớp từ Database thành công");
                        if(callback!=null&&response.body()!=null) callback.onSuccess(response.body().string());
                    }
                    else{
                        Log.e("Supabase", "onResponse:Lỗi ở Database server "+response.code());
                        if(callback!=null) callback.onError("Lỗi lấy danh sách học sinh trong lớp tại Database server ( "+response.code()+" )");
                    }
                    response.close();
                }
            });
        }


    public static void insertDataWithToken(String tableName, JSONObject json,
                                           String accessToken, SupabaseCallback callback) {
        String url = SUPABASE_DATABASE_URL + tableName;
        MediaType JSON= MediaType.parse("application/json;charset=utf-8");
        RequestBody body = RequestBody.create(json.toString(), JSON);
        Request request = new Request.Builder()
                .url(url)
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer " + accessToken) // ← token của user, không phải anon key
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=minimal")
                .post(body)
                .build();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                if (callback != null) callback.onError("Lỗi kết nối mạng");
            }
            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                try {
                    if (response.isSuccessful()) {
                        if (callback != null) callback.onSuccess("Lưu thành công");
                    } else {
                        String err = response.body() != null ? response.body().string() : "";
                        if (callback != null) callback.onError("Lỗi (Code: " + response.code() + "): " + err);
                    }
                } finally {
                    response.close();
                }
            }
        });
    }


    // Hàm dùng chung để GET dữ liệu theo điều kiện columnName=value
    public static void getData(String tableName, String columnName, String value, SupabaseCallback callback) {
        String url = SUPABASE_DATABASE_URL + tableName + "?" + columnName + "=eq." + Uri.encode(value);
        Request request = new Request.Builder()
                .url(url)
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer " + SUPABASE_KEY)
                .get()
                .build();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                Log.e("Supabase", "getData onFailure", e);
                if (callback != null) callback.onError("Lỗi kết nối mạng");
            }
            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                try {
                    if (response.isSuccessful()) {
                        String body = response.body() != null ? response.body().string() : "[]";
                        if (callback != null) callback.onSuccess(body);
                    } else {
                        String errorBody = response.body() != null ? response.body().string() : "";
                        Log.e("Supabase", "getData lỗi " + response.code() + " | " + errorBody);
                        if (callback != null) callback.onError("Lỗi lấy dữ liệu (Code: " + response.code() + ")");
                    }
                } finally {
                    response.close();
                }
            }
        });
    }

    // Hàm đăng ký Auth
    public static void register(String email, String password, SupabaseCallback callback) {
        try {
            JSONObject json = new JSONObject();
            json.put("email", email);
            json.put("password", password);
            String url = SUPABASE_AUTH_URL+"signup";
            MediaType JSON_TYPE = MediaType.parse("application/json;charset=utf-8");
            RequestBody body = RequestBody.create(json.toString(), JSON_TYPE);
            Request request = new Request.Builder()
                    .url(url)
                    .addHeader("apikey", SUPABASE_KEY)
                    .addHeader("Authorization", "Bearer " + SUPABASE_KEY)
                    .addHeader("Content-Type", "application/json")
                    .post(body)
                    .build();
            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    Log.e("Supabase", "register onFailure", e);
                    if (callback != null) callback.onError("Lỗi kết nối mạng");
                }
                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                    try {
                        String responseBody = response.body() != null ? response.body().string() : "";
                        if (response.isSuccessful()) {
                            if (callback != null) callback.onSuccess(responseBody);
                        } else {
                            Log.e("Supabase", "register lỗi " + response.code() + " | " + responseBody);
                            String msg;
                            if (responseBody.contains("user_already_exists")) {
                                msg = "Email này đã được đăng ký, vui lòng dùng email khác";
                            } else {
                                msg = "Lỗi đăng ký (Code: " + response.code() + ")";
                            }
                            if (callback != null) callback.onError(msg);
                        }
                    } finally {
                        response.close();
                    }
                }
            });
        } catch (Exception e) {
            Log.e("Supabase", "register exception", e);
        }
    }

    // Hàm đăng nhập Auth
    public static void login(String email, String password, SupabaseCallback callback) {
        try {
            JSONObject json = new JSONObject();
            json.put("email", email);
            json.put("password", password);
            String url = SUPABASE_AUTH_URL+"token?grant_type=password";
            MediaType JSON_TYPE = MediaType.parse("application/json;charset=utf-8");
            RequestBody body = RequestBody.create(json.toString(), JSON_TYPE);
            Request request = new Request.Builder()
                    .url(url)
                    .addHeader("apikey", SUPABASE_KEY)
                    .addHeader("Authorization", "Bearer " + SUPABASE_KEY)
                    .addHeader("Content-Type", "application/json")
                    .post(body)
                    .build();
            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    Log.e("Supabase", "login onFailure", e);
                    if (callback != null) callback.onError("Lỗi kết nối mạng");
                }
                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                    try {
                        String responseBody = response.body() != null ? response.body().string() : "";
                        if (response.isSuccessful()) {
                            if (callback != null) callback.onSuccess(responseBody);
                        } else {
                            Log.e("Supabase", "login lỗi " + response.code() + " | " + responseBody);
                            if (callback != null) callback.onError("Email hoặc mật khẩu không đúng");
                        }
                    } finally {
                        response.close();
                    }
                }
            });
        } catch (Exception e) {
            Log.e("Supabase", "login exception", e);
        }
    }
    }

