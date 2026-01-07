package com.example.todo.repository

import com.example.todo.model.Todo
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

/**
 * Todoリポジトリ - データベース操作を担当するインターフェース
 *
 * Spring Data JPAの強力な機能：
 * JpaRepositoryを継承するだけで、基本的なCRUD操作が自動的に使えるようになります！
 *
 * @Repository: このインターフェースがリポジトリ層であることを示す（実際は省略可能）
 *
 * JpaRepository<Todo, Long>:
 * - 第1引数: 操作対象のエンティティクラス（Todo）
 * - 第2引数: エンティティの主キーの型（Long）
 */
@Repository
interface TodoRepository : JpaRepository<Todo, Long> {

    /**
     * 完了状態でTodoを検索
     *
     * Spring Data JPAのメソッド命名規則：
     * "findBy" + "プロパティ名" でSQLを自動生成してくれます
     *
     * findByCompleted(true) は以下のSQLに変換されます:
     * SELECT * FROM todos WHERE completed = true
     *
     * @param completed 検索する完了状態
     * @return 条件に一致するTodoのリスト
     */
    fun findByCompleted(completed: Boolean): List<Todo>

    /**
     * タイトルに特定の文字列を含むTodoを検索（大文字小文字を区別しない）
     *
     * "Containing" = LIKE '%keyword%' に相当
     * "IgnoreCase" = 大文字小文字を区別しない
     *
     * findByTitleContainingIgnoreCase("買い物") は以下のSQLに変換されます:
     * SELECT * FROM todos WHERE LOWER(title) LIKE LOWER('%買い物%')
     *
     * @param keyword 検索キーワード
     * @return 条件に一致するTodoのリスト
     */
    fun findByTitleContainingIgnoreCase(keyword: String): List<Todo>

    /**
     * 作成日時の降順（新しい順）で全件取得
     *
     * "OrderBy" + "プロパティ名" + "Desc/Asc"
     *
     * @return 作成日時の新しい順に並べたTodoリスト
     */
    fun findAllByOrderByCreatedAtDesc(): List<Todo>
}

/*
 * ★ JpaRepositoryが自動で提供するメソッド（実装不要！）：
 *
 * - findAll(): List<Todo>                    全件取得
 * - findById(id: Long): Optional<Todo>       IDで1件取得
 * - save(entity: Todo): Todo                 保存（新規作成・更新両方）
 * - deleteById(id: Long): Unit               IDで削除
 * - delete(entity: Todo): Unit               エンティティで削除
 * - count(): Long                            件数取得
 * - existsById(id: Long): Boolean            存在確認
 *
 * これらは全て自動実装されるため、コードを書く必要がありません！
 */
