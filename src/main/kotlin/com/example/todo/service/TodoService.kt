package com.example.todo.service

import com.example.todo.model.Todo
import com.example.todo.repository.TodoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

/**
 * Todoサービス - ビジネスロジックを担当するクラス
 *
 * @Service: このクラスがサービス層であることをSpringに伝える
 *           Springが自動的にインスタンスを作成・管理してくれます（DI: 依存性注入）
 *
 * コンストラクタインジェクション:
 * - TodoRepository をコンストラクタで受け取る
 * - Springが自動的にTodoRepositoryのインスタンスを注入してくれる
 */
@Service
class TodoService(
    private val todoRepository: TodoRepository
) {

    /**
     * 全てのTodoを取得（作成日時の新しい順）
     *
     * @return Todoのリスト
     */
    fun findAll(): List<Todo> {
        return todoRepository.findAllByOrderByCreatedAtDesc()
    }

    /**
     * IDでTodoを検索
     *
     * @param id 検索するTodoのID
     * @return 見つかったTodo、見つからない場合はnull
     *
     * findById()はOptional<Todo>を返すので、
     * orElse(null)でTodo?に変換しています
     */
    fun findById(id: Long): Todo? {
        return todoRepository.findById(id).orElse(null)
    }

    /**
     * 完了状態でTodoを検索
     *
     * @param completed true=完了済み、false=未完了
     * @return 条件に一致するTodoのリスト
     */
    fun findByCompleted(completed: Boolean): List<Todo> {
        return todoRepository.findByCompleted(completed)
    }

    /**
     * キーワードでTodoを検索
     *
     * @param keyword 検索キーワード
     * @return タイトルにキーワードを含むTodoのリスト
     */
    fun search(keyword: String): List<Todo> {
        return todoRepository.findByTitleContainingIgnoreCase(keyword)
    }

    /**
     * 新しいTodoを作成
     *
     * @Transactional: このメソッド内のDB操作をトランザクションで管理
     *                 エラー時は自動でロールバックされる
     *
     * @param title Todoのタイトル
     * @param description Todoの詳細説明（任意）
     * @return 作成されたTodo
     */
    @Transactional
    fun create(title: String, description: String?): Todo {
        val todo = Todo(
            title = title,
            description = description
        )
        return todoRepository.save(todo)
    }

    /**
     * Todoを更新
     *
     * data classのcopy()メソッドを使って、変更したいフィールドだけ
     * 新しい値にした新しいインスタンスを作成します
     *
     * @param id 更新するTodoのID
     * @param title 新しいタイトル（nullの場合は変更しない）
     * @param description 新しい説明（nullの場合は変更しない）
     * @param completed 新しい完了状態（nullの場合は変更しない）
     * @return 更新されたTodo、見つからない場合はnull
     */
    @Transactional
    fun update(
        id: Long,
        title: String?,
        description: String?,
        completed: Boolean?
    ): Todo? {
        // 既存のTodoを検索
        val existingTodo = todoRepository.findById(id).orElse(null)
            ?: return null  // 見つからなければnullを返す

        // copy()で変更したいフィールドだけ更新した新しいインスタンスを作成
        // エルビス演算子 ?: で、引数がnullなら既存の値を使用
        val updatedTodo = existingTodo.copy(
            title = title ?: existingTodo.title,
            description = description ?: existingTodo.description,
            completed = completed ?: existingTodo.completed,
            updatedAt = LocalDateTime.now()
        )

        return todoRepository.save(updatedTodo)
    }

    /**
     * Todoの完了状態を切り替え
     *
     * @param id 対象のTodoのID
     * @return 更新されたTodo、見つからない場合はnull
     */
    @Transactional
    fun toggleComplete(id: Long): Todo? {
        val existingTodo = todoRepository.findById(id).orElse(null)
            ?: return null

        val updatedTodo = existingTodo.copy(
            completed = !existingTodo.completed,  // 完了状態を反転
            updatedAt = LocalDateTime.now()
        )

        return todoRepository.save(updatedTodo)
    }

    /**
     * Todoを削除
     *
     * @param id 削除するTodoのID
     * @return 削除に成功したらtrue、Todoが見つからなければfalse
     */
    @Transactional
    fun delete(id: Long): Boolean {
        return if (todoRepository.existsById(id)) {
            todoRepository.deleteById(id)
            true
        } else {
            false
        }
    }
}
