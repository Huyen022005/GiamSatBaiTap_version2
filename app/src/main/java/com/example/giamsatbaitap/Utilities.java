package com.example.giamsatbaitap;


import android.content.ContentResolver;
import android.net.Uri;
import android.webkit.MimeTypeMap;
import android.content.Context;


public class Utilities {
    public static Uri fileRAM;

    //hàm tự động lấy đuôi file: phải có hàm này vì khi app giamsatbaitap lấy file từ supabase hiện lên cho học sinh, k có đuôi, app hỏi hs dùng ứng dụng nào
    // dễ xảy ra trường hợp hs chọn ứng dụng mở sai gây khó chịu khi dùng app, trg hợp k hỏi mà app mở luôn có thể hiện ra 1 đống kí tự byte khó hiểu
    // Thêm hàm này vào trong TeacherHomeActivity

    public static String getFileExtension(Context context, Uri uri) {
        ContentResolver contentResolver = context.getContentResolver();
        MimeTypeMap mimeTypeMap = MimeTypeMap.getSingleton();
        return mimeTypeMap.getExtensionFromMimeType(contentResolver.getType(uri));
    }

    public static String formatTime(long timeStamp) {
        java.text.SimpleDateFormat time=new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault());//tạo ra một đối tượng thòi gian theo định dạng ngày giờ, quốc gia app hướng tới
        return time.format(new java.util.Date(timeStamp));//từ giây theo hàm trong máy chuyển thành ngày, format ngày đấy theo đối tượng thời gian ở dòng trên
    }
}
