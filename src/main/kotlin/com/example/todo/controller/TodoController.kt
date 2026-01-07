package com.example.todo.controller

import com.example.todo.model.Todo
import com.example.todo.service.TodoService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

/**
 * TodoのREST APIコントローラー
 *
 * @RestController: このクラスがREST APIのコントローラーであることを示す
 *                  各メソッドの戻り値は自動的にJSONに変換される
 *
 * @RequestMapping: このコントローラー内の全エンドポイントの共通パスを設定
 *                  例: /api/todos がベースパスになる
 */
@RestController
@RequestMapping("/api/todos")
class TodoController(
    private val todoService: TodoService
) {

    /**
     * 全てのTodoを取得
     *
     * @GetMapping: HTTP GETリクエストを処理
     *
     * エンドポイント: GET /api/todos
     * レスポンス: Todoの配列（JSON）
     *
     * @param completed クエリパラメータで完了状態をフィルタ（任意）
     *                  例: GET /api/todos?completed=true
     * @param keyword   クエリパラメータで検索（任意）
     *                  例: GET /api/todos?keyword=買い物
     */
    @GetMapping
    fun getAll(
        @RequestParam(required = false) completed: Boolean?,
        @RequestParam(required = false) keyword: String?
    ): List<Todo> {
        return when {
            // キーワード検索が指定されている場合
            keyword != null -> todoService.search(keyword)
            // 完了状態でフィルタが指定されている場合
            completed != null -> todoService.findByCompleted(completed)
            // 何も指定されていない場合は全件取得
            else -> todoService.findAll()
        }
    }

    /**
     * IDでTodoを取得
     *
     * @PathVariable: URLパスの一部を引数として受け取る
     *
     * エンドポイント: GET /api/todos/{id}
     * 例: GET /api/todos/1
     *
     * @param id 取得するTodoのID
     * @return 見つかった場合は200 OK + Todo、見つからない場合は404 Not Found
     */
    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): ResponseEntity<Todo> {
        val todo = todoService.findById(id)
        return if (todo != null) {
            ResponseEntity.ok(todo)  // 200 OK
        } else {
            ResponseEntity.notFound().build()  // 404 Not Found
        }
    }

    /**
     * 新しいTodoを作成
     *
     * @PostMapping: HTTP POSTリクエストを処理
     * @RequestBody: リクエストボディのJSONを自動的にオブジェクトに変換
     * @Valid: リクエストボディのバリデーションを実行
     *
     * エンドポイント: POST /api/todos
     * リクエストボディ例:
     * {
     *   "title": "買い物に行く",
     *   "description": "牛乳と卵を買う"
     * }
     *
     * @param request 作成リクエストの内容
     * @return 201 Created + 作成されたTodo
     */
    @PostMapping
    fun create(@Valid @RequestBody request: CreateTodoRequest): ResponseEntity<Todo> {
        val todo = todoService.create(
            title = request.title,
            description = request.description
        )
        // 201 Created を返す
        return ResponseEntity.status(HttpStatus.CREATED).body(todo)
    }

    /**
     * Todoを更新
     *
     * @PutMapping: HTTP PUTリクエストを処理
     *
     * エンドポイント: PUT /api/todos/{id}
     * リクエストボディ例:
     * {
     *   "title": "買い物に行く（更新）",
     *   "completed": true
     * }
     *
     * @param id 更新するTodoのID
     * @param request 更新内容
     * @return 200 OK + 更新されたTodo、見つからない場合は404
     */
    @PutMapping("/{id}")
    fun update(
        @PathVariable id: Long,
        @RequestBody request: UpdateTodoRequest
    ): ResponseEntity<Todo> {
        val todo = todoService.update(
            id = id,
            title = request.title,
            description = request.description,
            completed = request.completed
        )
        return if (todo != null) {
            ResponseEntity.ok(todo)
        } else {
            ResponseEntity.notFound().build()
        }
    }

    /**
     * Todoの完了状態を切り替え
     *
     * @PatchMapping: HTTP PATCHリクエストを処理（部分更新に使用）
     *
     * エンドポイント: PATCH /api/todos/{id}/toggle
     *
     * @param id 対象のTodoのID
     * @return 200 OK + 更新されたTodo
     */
    @PatchMapping("/{id}/toggle")
    fun toggleComplete(@PathVariable id: Long): ResponseEntity<Todo> {
        val todo = todoService.toggleComplete(id)
        return if (todo != null) {
            ResponseEntity.ok(todo)
        } else {
            ResponseEntity.notFound().build()
        }
    }

    /**
     * Todoを削除
     *
     * @DeleteMapping: HTTP DELETEリクエストを処理
     *
     * エンドポイント: DELETE /api/todos/{id}
     *
     * @param id 削除するTodoのID
     * @return 204 No Content（削除成功）、404 Not Found（見つからない）
     */
    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long): ResponseEntity<Unit> {
        return if (todoService.delete(id)) {
            ResponseEntity.noContent().build()  // 204 No Content
        } else {
            ResponseEntity.notFound().build()   // 404 Not Found
        }
    }
}

/**
 * Todo作成リクエストのデータクラス
 *
 * @field:NotBlank などのバリデーションは
 * Todoエンティティと同じルールを適用
 */
data class CreateTodoRequest(
    @field:jakarta.validation.constraints.NotBlank(message = "タイトルは必須です")
    @field:jakarta.validation.constraints.Size(max = 200, message = "タイトルは200文字以内で入力してください")
    val title: String,

    val description: String? = null
)

/**
 * Todo更新リクエストのデータクラス
 *
 * 全フィールドがnull許容（部分更新を可能にするため）
 */
data class UpdateTodoRequest(
    @field:jakarta.validation.constraints.Size(max = 200, message = "タイトルは200文字以内で入力してください")
    val title: String? = null,

    val description: String? = null,

    val completed: Boolean? = null
)
