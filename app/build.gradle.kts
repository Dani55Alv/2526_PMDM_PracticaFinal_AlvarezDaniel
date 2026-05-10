
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)

            //Room persistencia datos

    alias(libs.plugins.ksp)
    alias(libs.plugins.room)


}

android {
    namespace = "com.budgetnest.Lumen"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.budgetnest.Lumen"
        minSdk = 24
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
    sourceSets {
        getByName("main") {
            assets {
                srcDirs("src\\main\\assets", "src\\main\\assets")
            }
        }
    }
}

//Para que no de error
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
    arg("room.incremental", "true")
    arg("room.expandProjection", "true")
}
dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.material.icons.extended)
    //implementation("androidx.compose.material:material-icons-extended:1.7.0")
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.compose.ui.unit)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.runtime)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    // DataStore Preferences
    implementation(libs.androidx.datastore.preferences)

    //Room persistence
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler) // Compilador de Room mediante KSP

    implementation("androidx.sqlite:sqlite-ktx:2.4.0")


    // KOIN para Inyección de Dependencias
    implementation(libs.koin.android)
    implementation(libs.koin.compose)

    //Google Athenticator
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.auth)
    implementation(libs.googleid)

    //Cambio de foto de perfil
    implementation(libs.coil.compose)

    // --- LIBRERÍAS DE VICO ---
    val vicoVersion = "2.0.0-alpha.28"

    // El núcleo de la lógica de gráficos
    implementation("com.patrykandpatrick.vico:core:$vicoVersion")

    // La integración con Jetpack Compose y Material 3
    implementation("com.patrykandpatrick.vico:compose:$vicoVersion")
    implementation("com.patrykandpatrick.vico:compose-m3:$vicoVersion")

    //splash
    implementation("androidx.core:core-splashscreen:1.0.1")

        // La librería principal de Supabase
        implementation("io.github.jan-tennert.supabase:postgrest-kt:2.5.0") // Para la base de datos
        implementation("io.github.jan-tennert.supabase:gotrue-kt:2.5.0")    // Para el Login (Auth)
        implementation("io.github.jan-tennert.supabase:realtime-kt:2.5.0")  // Por si quieres datos en tiempo real

    // El motor de red para Supabase
    implementation("io.ktor:ktor-client-android:2.3.6") // o 3.x si usas versiones nuevas
    implementation("io.ktor:ktor-client-core:2.3.6")

}

        //Room persistenca
room {
    schemaDirectory("$projectDir/schemas") // Directorio para exportar el esquema (opcional)
}