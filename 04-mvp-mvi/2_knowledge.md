# 知識まとめ 04: 画面の設計パターン（MVP と MVI）

この文書には「Androidでこのアプリを作るために必要な、汎用的な知識とコードスニペット」を書いています。完成アプリの作り方そのものは書いていません。完成アプリを動かして観察し、この文書の知識を使って、自分で作ってください。

前提として、RxJava、RxRelay、RecyclerView、view bindingの基本（`02-program-cards` と `03-async-practice` の知識まとめ）は理解しているものとします。

## 0. 使い方

1. `1_completed-app` を Android Studio で開いて実行する（ソースコードは開かない）。
2. 動きを観察して、紙に書き出す（画面の数、読み込み中・成功・失敗の表示、再読み込み、項目を選んだときの反応）。MVP版とMVI版を見比べて、「見た目はほぼ同じだが、中身の作りが違う」ことを意識する。
3. この文書を読み、新しいプロジェクトに自分で組み立てる。
4. 詰まったら `4_rulebook.md` のルールに従ってAIに質問する。
5. 完成したら `3_questions.md` に答える。

## 1. 設計パターンの目的

画面（Activity / Fragment）に、画面の表示、操作の受付、データの取得、状態の管理が混ざると、大きくなって直しにくくなります。役割を分けると、次の利点があります。

- 不具合の原因を、場所で絞り込める
- Androidの部品（Context、View）に依存しない部分は、単体テストができる
- 複数人で、同じ構造のコードを読み書きできる

## 2. MVP（Model-View-Presenter）

| 役割 | 担当 |
|---|---|
| View | 表示と、ユーザー操作の通知だけ。ロジックは持たない（Activity / Fragmentが担当） |
| Presenter | 画面のロジック。Viewに「こう表示せよ」と命令する |
| Model | データの取得・保存（Repositoryなど） |

流れ: ユーザー操作 → View が Presenter に通知 → Presenter が Model からデータを取得 → Presenter が View に表示を命令。

### 2.1 書き方の骨格

Viewは、インターフェース（契約）にします。`android.view.View` と名前がぶつからないよう、画面名をつけます。

```kotlin
interface LoginView {
    fun showChecking()
    fun showResult(message: String)
    fun showError(message: String)
}

class LoginPresenter(
    private val auth: AuthRepository,          // Single<String> を返す、Model側のインターフェース
    private val ioScheduler: Scheduler,
    private val uiScheduler: Scheduler
) {
    private var view: LoginView? = null
    private val disposables = CompositeDisposable()

    fun attach(view: LoginView) { this.view = view }

    fun detach() {
        disposables.clear()      // 実行中の処理を止める
        view = null              // Viewへの参照を手放す
    }

    fun onLoginClicked(name: String) {
        view?.showChecking()
        disposables.add(
            auth.login(name)
                .subscribeOn(ioScheduler)
                .observeOn(uiScheduler)
                .subscribe(
                    { view?.showResult(it) },
                    { view?.showError(it.message ?: "エラー") }
                )
        )
    }
}
```

Activity側:

```kotlin
class LoginActivity : AppCompatActivity(), LoginView {
    private val presenter = LoginPresenter(FakeAuth, Schedulers.io(), AndroidSchedulers.mainThread())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // view binding の設定 ...
        presenter.attach(this)
    }

    override fun onDestroy() {
        presenter.detach()
        super.onDestroy()
    }

    override fun showChecking() { /* 表示を変える */ }
    // ...
}
```

### 2.2 ポイント

- Presenterは `Context` や `View` を直接持たない
- Schedulerを外から渡すと、テストでは `Schedulers.trampoline()`（呼んだスレッドで即実行）に差し替えられる
- `view?.` と書くのは、`detach` 後に呼ばれても落ちないため
- 画面遷移やToastなど、Androidの機能が必要な操作は、Viewのメソッドとして用意し、Presenterは命令するだけにする

### 2.3 テスト（Androidなしで動く）

```kotlin
class FakeLoginView : LoginView {
    var lastResult: String? = null
    override fun showChecking() {}
    override fun showResult(message: String) { lastResult = message }
    override fun showError(message: String) {}
}

@Test
fun login_success_showsResult() {
    val auth = object : AuthRepository { override fun login(name: String) = Single.just("ok:$name") }
    val view = FakeLoginView()
    val presenter = LoginPresenter(auth, Schedulers.trampoline(), Schedulers.trampoline())
    presenter.attach(view)
    presenter.onLoginClicked("taro")
    assertEquals("ok:taro", view.lastResult)
}
```

（テストには、JUnitの依存 `testImplementation("junit:junit:4.13.2")` が必要）

## 3. MVI（Model-View-Intent）

画面の状態を1つのデータ（State）にまとめ、一方向に流す考え方です。ここでの「Intent」は、AndroidのIntentとは別物で、「ユーザーの意図（操作）」を表します。このため、`Action` などの名前を使うことも多いです。

| 要素 | 役割 |
|---|---|
| State | 画面の、いまの状態を表す不変のデータ（`data class`） |
| Action（Intent） | ユーザーの操作や入力（`sealed class`） |
| Effect | 1回きりの出来事（画面遷移、Toastなど） |
| Store（Reducer） | Actionを受けて、Stateを更新する |

流れ: View → Action → Store → 新しい State → View が描画。

### 3.1 書き方の骨格

```kotlin
data class CounterState(
    val count: Int = 0,
    val message: String? = null
)

sealed class CounterAction {
    object Increment : CounterAction()
    data class Add(val amount: Int) : CounterAction()
}

sealed class CounterEffect {
    data class Notify(val text: String) : CounterEffect()
}

class CounterStore {
    private val stateRelay = BehaviorRelay.createDefault(CounterState())   // 最新のStateを保持
    private val effectRelay = PublishRelay.create<CounterEffect>()          // 1回きりの通知

    val state: Observable<CounterState> = stateRelay.hide()
    val effect: Observable<CounterEffect> = effectRelay.hide()

    fun dispatch(action: CounterAction) {
        when (action) {
            is CounterAction.Increment -> update { it.copy(count = it.count + 1) }
            is CounterAction.Add -> {
                update { it.copy(count = it.count + action.amount) }
                effectRelay.accept(CounterEffect.Notify("${action.amount}を足した"))
            }
        }
    }

    private fun update(reducer: (CounterState) -> CounterState) {
        stateRelay.accept(reducer(stateRelay.value!!))
    }
}
```

Activity側（描画は、Stateを渡すと全項目を描く関数にする）:

```kotlin
private fun render(state: CounterState) {
    binding.countText.text = state.count.toString()
    binding.messageText.isVisible = state.message != null
    binding.messageText.text = state.message.orEmpty()
}

disposables.add(store.state.subscribe { render(it) })
disposables.add(store.effect.subscribe { effect ->
    when (effect) {
        is CounterEffect.Notify -> Toast.makeText(this, effect.text, Toast.LENGTH_SHORT).show()
    }
})
binding.addButton.setOnClickListener { store.dispatch(CounterAction.Increment) }
```

### 3.2 ポイント

- `data class` の `copy(...)` で、一部だけ変えた新しいStateを作る（元のStateは変更しない）
- `sealed class` と `when` を使うと、全ての種類を扱っていないときにコンパイルエラーになる
- Stateは「いまの見た目」、Effectは「いま起きた出来事」。Effectを `BehaviorRelay` に入れると、購読し直したときに同じ出来事がもう一度流れてしまう
- `render` は、前の状態を気にせず、Stateから毎回全項目を描く。同じStateなら、同じ画面になる
- Stateを書き換える場所を1か所に集めると、「いつ・どこで・なぜ変わったか」を追いやすい
- `BehaviorRelay.createDefault(...)` で作るので、初期値があり `value` は実質nullにならない（型は `T?` なので `!!` や `?:` が必要）
- 複数のスレッドから `accept` しない。結果を受け取る側で `observeOn(メインスレッド)` してから、更新する

## 4. 共通の部品

### Repository（データの取り出し口）

```kotlin
interface ItemRepository {
    fun load(): Single<List<Item>>
}

object FakeItemRepository : ItemRepository {
    var shouldFail = false                      // わざと失敗させるスイッチ
    override fun load(): Single<List<Item>> =
        Single.fromCallable {
            Thread.sleep(800)                   // 通信の待ちを真似る
            if (shouldFail) throw IllegalStateException("失敗")
            listOf(Item(1, "a"), Item(2, "b"))
        }
}
```

インターフェースにしておくと、本物と偽物を差し替えられます。`object` に `var` を持たせると、複数の画面から切り替えられます。

### 項目1行だけの一覧（view bindingを使うAdapter）

```kotlin
class ItemAdapter(private val onClick: (Item) -> Unit)
    : ListAdapter<Item, ItemAdapter.VH>(DIFF) {

    class VH(val binding: ItemRowBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemRowBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        holder.binding.nameText.text = item.name
        holder.binding.root.setOnClickListener { onClick(item) }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Item>() {
            override fun areItemsTheSame(a: Item, b: Item) = a.id == b.id
            override fun areContentsTheSame(a: Item, b: Item) = a == b
        }
    }
}
```

行のレイアウト（`item_row.xml`）で、`focusable` と `clickable` をtrueにすると、リモコンで選べて、決定キーでクリックできます。

## 5. MVP と MVI の比較

| 観点 | MVP | MVI |
|---|---|---|
| 状態の持ち方 | Viewの中（各ViewのvisibilityやテキストにPresenterの命令が積み重なる） | 1つのStateにまとまる |
| Viewへの伝え方 | Presenterが `view.showXxx()` を呼ぶ | Viewが `state` を購読して `render` する |
| 画面の再作成時の復元 | 自分で再度命令する必要がある | 最新のStateを渡せば、同じ画面に戻る |
| 不具合の追いやすさ | 呼び出しの順番に注意が必要 | Stateの変化を追えばよい |
| コードの量 | 少なめ | State・Action・Effectの分、増える |

どちらが優れているかではなく、画面の複雑さとチームの慣習に合わせて選ばれます。

## 6. よくある落とし穴

- `detach` で、`disposables.clear()` と `view = null` の片方を忘れる
- Presenterが `Context` を持ち、画面を閉じても生き残ってメモリリークする
- MVIで、Stateを直接書き換える（`copy` を使わない、`var` にする）
- MVIで、1回きりの出来事をStateに入れ、画面の再作成のたびに繰り返される
- `observeOn(メインスレッド)` を忘れて、バックグラウンドでViewを触る
- 読み込み中に、エラー表示を消し忘れる（「どの時点で消えるか」を意識する）
- 画面の回転などでActivityが作り直されると、Presenter / Storeの中身も作り直される（状態の保持は別の仕組みが必要）
