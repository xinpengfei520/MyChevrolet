plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    //id("com.google.devtools.ksp")
}

android {
    namespace = "com.vance.xin.my.chevrolet"
    compileSdk = 33

    defaultConfig {
        applicationId = "com.vance.xin.my.chevrolet"
        minSdk = 28
        targetSdk = 33
        versionCode = 2
        versionName = "1.0.1"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            storeFile = file("./automotive.jks")
            storePassword = "automotive666"
            keyAlias = "automotive"
            keyPassword = "automotive"
            enableV2Signing = true
        }
        getByName("debug") {
            storeFile = file("./automotive.jks")
            storePassword = "automotive666"
            keyAlias = "automotive"
            keyPassword = "automotive"
            enableV2Signing = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
        debug {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }

    // android.car exists since Android 10 (API level 29) Revision 5.
    useLibrary("android.car")

    buildFeatures.viewBinding = true
    buildFeatures.buildConfig = true
    lint.abortOnError = false
    viewBinding.isEnabled = true

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
        dex {
            useLegacyPackaging = true
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.8.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.1")
    implementation("androidx.lifecycle:lifecycle-extensions:2.2.0")
    //ksp("androidx.lifecycle:lifecycle-compiler:2.1.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.4.0")
    implementation("com.gitee.pichs:xwidget:4.0.1")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("com.github.liangjingkanji:BRV:1.5.2")
    implementation("androidx.annotation:annotation:1.6.0")
    //ksp("androidx.annotation:annotation:1.6.0")
    implementation("androidx.activity:activity-ktx:1.6.1")
}