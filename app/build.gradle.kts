plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    // Плагин компилятора Compose обязателен для Kotlin 2.0 и новее.
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

android {
    namespace = "ru.example.planetcatalog"
    compileSdk = 35

    defaultConfig {
        applicationId = "ru.example.planetcatalog"
        minSdk = 24
        targetSdk = 35
        versionCode = 12
        versionName = "10.0"
    }

    buildTypes {
        release {
            // Для учебного макета минификация не нужна.
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    // Единственное направление зависимости: app использует profile, но не наоборот.
    implementation(project(":profile"))

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")

    // ViewModel и наблюдение за StateFlow из Compose.
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

    // Retrofit выполняет HTTP-запросы, Gson преобразует JSON в DTO.
    implementation("com.squareup.retrofit2:retrofit:2.12.0")
    implementation("com.squareup.retrofit2:converter-gson:2.12.0")
    // Логгер позволяет увидеть URL, заголовки и ответ в Logcat/App Inspector.
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // Preferences DataStore хранит три настройки фильтра между запусками.
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // Room хранит полные карточки избранных планет для работы без интернета.
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // Навигация между списком, деталями и нижними вкладками.
    implementation("androidx.navigation:navigation-compose:2.8.5")

    // BOM согласует версии библиотек Compose между собой.
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

    testImplementation("junit:junit:4.13.2")
}
