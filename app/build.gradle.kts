plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)   // 添加 Kotlin 插件
    alias(libs.plugins.ksp)              // 添加 KSP 插件（Room 需要）
}

android {
    namespace = "com.example.neteasemusic"
    compileSdk = 36                     // 简化写法，和 release(36) 效果一样

    buildFeatures {
        viewBinding = true
        dataBinding = true              // 启用 DataBinding
    }

    defaultConfig {
        applicationId = "com.example.neteasemusic"
        minSdk = 28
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

// 让 KSP 和 Java 编译使用相同的 JDK 版本，避免冲突
kotlin {
    jvmToolchain(11)
}

dependencies {
    // 基础库（默认已有）
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)

    // 协程
    implementation(libs.kotlinx.coroutines.android)

    // Room 数据库（后续收藏、歌单等功能用）
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.room.ktx)

    // ViewPager2（主界面滑动切换）
    implementation("androidx.viewpager2:viewpager2:1.0.0")

    // Fragment（Kotlin 扩展）
    implementation("androidx.fragment:fragment-ktx:1.6.2")

    // RecyclerView（歌单列表）
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    // ViewModel + LiveData（MVVM 架构核心）
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")

    // 测试库（默认已有）
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}