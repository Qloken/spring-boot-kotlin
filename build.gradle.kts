plugins {
    // Kotlinプラグイン - KotlinコードをJVMバイトコードにコンパイル
    kotlin("jvm") version "1.9.25"

    // Spring Boot用Kotlinプラグイン - open修飾子を自動付与（Springはプロキシを作成するため必要）
    kotlin("plugin.spring") version "1.9.25"

    // JPA用Kotlinプラグイン - エンティティクラスにno-argコンストラクタを自動生成
    kotlin("plugin.jpa") version "1.9.25"

    // Spring Bootプラグイン - bootRunやbootJarタスクを提供
    id("org.springframework.boot") version "3.4.1"

    // 依存関係管理プラグイン - Spring Bootが推奨するバージョンを自動適用
    id("io.spring.dependency-management") version "1.1.7"
}

group = "com.example"
version = "0.0.1-SNAPSHOT"

// Java 17を使用（Spring Boot 3.xの最小要件）
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}

repositories {
    // Maven Central - ライブラリをダウンロードする場所
    mavenCentral()
}

dependencies {
    // === Spring Boot スターター ===

    // Spring Web - REST APIを作るためのライブラリ
    implementation("org.springframework.boot:spring-boot-starter-web")

    // Spring Data JPA - データベース操作を簡単にするライブラリ
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")

    // Validation - 入力値検証（@NotBlankなど）
    implementation("org.springframework.boot:spring-boot-starter-validation")

    // === Kotlin関連 ===

    // Kotlinリフレクション - Springが内部で使用
    implementation("org.jetbrains.kotlin:kotlin-reflect")

    // Jackson Kotlin Module - KotlinオブジェクトをJSONに変換
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")

    // === データベース ===

    // PostgreSQL JDBCドライバー
    runtimeOnly("org.postgresql:postgresql")

    // === テスト ===
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// Kotlinコンパイラの設定
kotlin {
    compilerOptions {
        // nullチェックを厳格に
        freeCompilerArgs.addAll("-Xjsr305=strict")
    }
}

// テストにJUnit 5を使用
tasks.withType<Test> {
    useJUnitPlatform()
}
