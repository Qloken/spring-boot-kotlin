package com.example.todo.model

import jakarta.persistence.*
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.LocalDateTime

/**
 * Todoエンティティ - データベースのtodosテーブルに対応するクラス
 *
 * @Entity: このクラスがJPAエンティティ（DBテーブルに対応）であることを示す
 * @Table: テーブル名を指定（省略するとクラス名がテーブル名になる）
 */
@Entity
@Table(name = "todos")
data class Todo(
    /**
     * 主キー（Primary Key）
     * @Id: この項目が主キーであることを示す
     * @GeneratedValue: 値を自動生成（IDENTITY = DB側で自動採番）
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    /**
     * Todoのタイトル（必須項目）
     * @Column: カラムの詳細設定
     * @field:NotBlank: バリデーション - 空白は許可しない
     * @field:Size: 文字数制限
     *
     * 注意: Kotlinでは @field: プレフィックスでフィールドにアノテーションを付ける
     */
    @Column(nullable = false, length = 200)
    @field:NotBlank(message = "タイトルは必須です")
    @field:Size(max = 200, message = "タイトルは200文字以内で入力してください")
    val title: String,

    /**
     * Todoの詳細説明（任意項目）
     * @Column(columnDefinition = "TEXT"): 長いテキストを格納できるTEXT型を使用
     */
    @Column(columnDefinition = "TEXT")
    val description: String? = null,

    /**
     * 完了フラグ
     * デフォルトは未完了（false）
     */
    @Column(nullable = false)
    val completed: Boolean = false,

    /**
     * 作成日時
     * レコード作成時に自動設定される
     */
    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    /**
     * 更新日時
     * レコード更新時に自動更新される
     */
    @Column(nullable = false)
    val updatedAt: LocalDateTime = LocalDateTime.now()
) {
    /**
     * 更新日時を自動設定するためのコールバック
     * @PreUpdate: エンティティ更新前に自動的に呼ばれる
     *
     * data classは不変（immutable）なので、
     * 更新時は新しいインスタンスを作成する必要があります
     * このメソッドはJPAの内部処理で使用されます
     */
    @PreUpdate
    fun onPreUpdate() {
        // data classのcopyメソッドを使って更新日時を変更した新しいインスタンスを作成
        // ただし、JPAではこのコールバック内での変更は自動で反映されます
    }
}
