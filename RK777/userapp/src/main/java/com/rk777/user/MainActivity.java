plugins {
    id 'com.android.application'
}

def getSupabaseKey() {
    def userAppPath = rootProject.file("userapp/src/main/java/com/rk777/user/MainActivity.java")
    def key = "sb_publishable_FU9hEBt_IVW2paRmjvqL9w_47025_64" // Default fallback key
    if (userAppPath.exists()) {
        def matcher = userAppPath.text =~ /SUPABASE_KEY\s*=\s*"([^"]+)"/
        if (matcher.find()) {
            key = matcher.group(1)
        }
    }
    return key
}

android {
    namespace 'com.rk777.admin'
    compileSdk 34

    defaultConfig {
        applicationId "com.rk777.admin"
        minSdk 24
        targetSdk 34
        versionCode 1
        versionName "1.0"

        buildConfigField "String", "SUPABASE_KEY", "\"${getSupabaseKey()}\""
    }

    buildTypes {
        release {
            minifyEnabled false
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
        }
    }
    compileOptions {
        sourceCompatibility JavaVersion.VERSION_17
        targetCompatibility JavaVersion.VERSION_17
    }
    buildFeatures {
        buildConfig true
    }
}

dependencies {
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'com.google.android.material:material:1.11.0'
}
