package com.example.todo

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

/**
 * Spring Bootアプリケーションのエントリーポイント（起動クラス）
 *
 * @SpringBootApplication アノテーションは以下の3つを組み合わせたもの:
 * - @Configuration: このクラスがBean定義のソースであることを示す
 * - @EnableAutoConfiguration: Spring Bootの自動設定を有効化
 * - @ComponentScan: このパッケージ以下のコンポーネントを自動スキャン
 */
@SpringBootApplication
class TodoApplication

/**
 * アプリケーションのメイン関数
 * `./gradlew bootRun` を実行するとこの関数が呼ばれます
 *
 * runApplication<TodoApplication>(*args) は
 * SpringApplication.run(TodoApplication::class.java, *args) のKotlin版です
 */
fun main(args: Array<String>) {
    runApplication<TodoApplication>(*args)
}
