plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.android.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.sqldelight)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        namespace = "com.feedlothero.feedlot.shared"
        compileSdk = 36
        minSdk = 24
    }
    
    js(IR) {
        browser {
            commonWebpackConfig {
                outputFileName = "shared.js"
            }
        }
        binaries.executable()
    }

    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "shared"
            isStatic = true
        }
    }
    
    sourceSets {
        commonMain.dependencies {
            implementation(kotlin("stdlib"))
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            // implementation(compose.components.resources)
            implementation(libs.kotlinx.datetime)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.sqldelight.runtime)
            implementation(libs.sqldelight.coroutine)
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.voyager.navigator)
            implementation(libs.voyager.tab.navigator)
            implementation(libs.voyager.transitions)
            implementation(libs.voyager.koin)
            implementation(compose.materialIconsExtended)
            implementation(libs.supabase.postgrest)
            implementation(libs.supabase.realtime)
            implementation(libs.supabase.auth)
        }
        
        // Note: For the new android-kotlin-multiplatform plugin, 
        // you use androidMain for android-specific common code.
        val androidMain by getting {
            dependencies {
                implementation(libs.sqldelight.android)
            }
        }
        val jsMain by getting {
            dependencies {
                implementation(libs.sqldelight.web)
                implementation(npm("sql.js", "1.12.0"))
            }
        }
    }
}

sqldelight {
    databases {
        create("FeedlotHeroDatabase") {
            packageName.set("com.feedlothero.feedlot.db")
        }
    }
}
