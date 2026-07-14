plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.giamsatbaitap"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.example.giamsatbaitap"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.firebase.firestore)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    dependencies {
        // Nhập Firebase BoM
        implementation(platform("com.google.firebase:firebase-bom:33.1.2"))

        // Khi dùng BoM, bạn không cần ghi phiên bản ở các thư viện con
        implementation("com.google.firebase:firebase-firestore")
        implementation("com.google.firebase:firebase-storage")

        // Nếu bạn muốn dùng Authentication (để giải quyết vấn đề MFA ở hình image_3b9055.png)
        implementation("com.google.firebase:firebase-auth")
        // Thêm dòng này để sử dụng Supabase Storage
        implementation("io.github.jan-tennert.supabase:storage-kt:2.0.0")
// Thường bạn sẽ cần thêm thư viện core của Supabase để khởi tạo
        implementation("io.github.jan-tennert.supabase:postgrest-kt:2.0.0")
        implementation(platform("io.github.jan-tennert.supabase:bom:2.0.0"))
        implementation("com.squareup.okhttp3:okhttp:4.12.0")

        // Retrofit & Gson để gọi API
        implementation("com.squareup.retrofit2:retrofit:2.9.0")
        implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    }
}