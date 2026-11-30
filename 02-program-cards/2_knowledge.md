# 知識まとめ 02: カスタムビュー、一覧表示、Intent

この文書には「Androidでこのアプリを作るために必要な、汎用的な知識とコードスニペット」を書いています。完成アプリの作り方そのものは書いていません。完成アプリを動かして観察し、この文書の知識を使って、自分で作ってください。

前提として、Fragment、view binding、ConstraintLayout、フォーカスの基本（`01-focus-pad/2_knowledge.md`）は理解しているものとします。

## 0. 使い方

1. `1_completed-app` を Android Studio で開いて実行する（ソースコードは開かない）。
2. 動きを観察して、紙に書き出す（画面の数、一覧の見た目、リモコンで操作したときの動き、画面遷移で渡されているもの）。
3. この文書を読み、新しいプロジェクトに自分で組み立てる。
4. 詰まったら `4_rulebook.md` のルールに従ってAIに質問する。
5. 完成したら `3_questions.md` に答える。

## 1. Kotlinのデータの持ち方

```kotlin
data class User(val id: Int, val name: String, val score: Float)   // 値を持つクラス。==で中身を比べられる

object SampleData {                                                 // 1つだけ存在するオブジェクト
    val users: List<User> = List(20) { index ->                     // 20個のリストを作る
        User(id = index + 1, name = "user$index", score = (index % 5) / 4f)
    }
    fun findById(id: Int): User? = users.firstOrNull { it.id == id } // 見つからなければnull
}
```

- `"%02d:00".format(7)` は `"07:00"` になる
- `x % 5` は割った余り
- `?.` はnullなら何もしない、`?:` はnullのときの代わりの値

## 2. Intent による画面遷移

別のActivityを開くときは、Intentを使います。

```kotlin
// 開く側（Activityの中）
val intent = Intent(this, DetailActivity::class.java)
    .putExtra(DetailActivity.EXTRA_ID, 3)
startActivity(intent)

// 開く側（Fragmentの中）は this の代わりに requireContext()

// 開かれる側
class DetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val id = intent.getIntExtra(EXTRA_ID, -1)   // 第2引数は、値がないときの既定値
        // ...
    }
    companion object {
        const val EXTRA_ID = "extra_id"              // キーは定数にして、送る側と受ける側で共有する
    }
}
```

- 開かれるActivityは、`AndroidManifest.xml` に `<activity android:name=".DetailActivity" />` と登録が必要
- `finish()` で、いまのActivityを閉じて前の画面に戻る
- `putExtra` には、数値、文字列、真偽値などを渡せる。オブジェクトを丸ごと渡すより、IDを渡して、受け取った側で調べる方が単純
- 戻るキー（`BACK`）でも、前の画面に戻る

## 3. カスタムビュー

標準のViewを組み合わせたり、自分で描いたりして作る、独自のViewです。

### 3.1 コンストラクタ

XMLに書かれたViewは `(Context, AttributeSet)` のコンストラクタで作られ、コードで作るときは `(Context)` が使われます。Kotlinでは、`@JvmOverloads` と初期値で、まとめて書けます。

```kotlin
class BadgeView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr)
```

XMLでは、パッケージ名つきのクラス名をタグにします。

```xml
<com.example.sample.BadgeView
    android:layout_width="40dp"
    android:layout_height="40dp" />
```

### 3.2 方式A: 既存のViewを組み合わせる（複合ビュー）

レイアウトXMLを用意し、ルートを `<merge>` にします。そして、ConstraintLayoutなどを継承したクラスで、そのレイアウトを自分自身に展開します。

```xml
<!-- view_label_value.xml -->
<merge xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    tools:parentTag="androidx.constraintlayout.widget.ConstraintLayout">

    <TextView
        android:id="@+id/labelText"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />
</merge>
```

```kotlin
class LabelValueView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr) {

    private val binding = ViewLabelValueBinding.inflate(LayoutInflater.from(context), this)

    fun setLabel(text: String) { binding.labelText.text = text }
}
```

`<merge>` のレイアウトでは、`inflate(inflater, parent)` が生成されます。`merge` を使うと、余分な階層ができません。

### 3.3 方式B: 自分で描く（onDraw）

```kotlin
class BadgeView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    var ratio: Float = 0f
        set(value) {
            field = value.coerceIn(0f, 1f)
            invalidate()                     // 再描画を依頼する
        }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        paint.color = Color.BLUE
        canvas.drawCircle(width / 2f, height / 2f, width / 2f * ratio, paint)
    }
}
```

- `Canvas` は描く紙、`Paint` は色や太さの設定
- 座標は左上が(0, 0)。右へ x、下へ y が増える
- `onDraw` の中では、重い処理や、オブジェクトの生成を避ける（頻繁に呼ばれるため）
- 見た目だけが変わるなら `invalidate()`、大きさが変わるなら `requestLayout()`

### 3.4 フォーカスと背景

カスタムビューも、普通のViewと同じです。

```kotlin
init {
    isFocusable = true
    isClickable = true
    setBackgroundResource(R.drawable.sample_bg)   // selectorにすると、フォーカス時の見た目を変えられる
}
```

### 3.5 dp とピクセル

コードで大きさを指定するときは、ピクセルです。dpをピクセルへ変換します。

```kotlin
val density = resources.displayMetrics.density
val px = (220 * density).toInt()
```

## 4. RecyclerView（一覧表示）

大量の項目を、画面に見える分だけViewを作って、使い回す仕組みです。

### 4.1 部品

- `RecyclerView`: 一覧の入れ物（XMLに置く）
- `LayoutManager`: 並べ方。`LinearLayoutManager(context, HORIZONTAL, false)` で横並び、既定は縦並び
- `Adapter`: データを、各項目のViewにつなぐ
- `ViewHolder`: 項目のViewを保持する

### 4.2 ListAdapter と DiffUtil

```kotlin
class UserAdapter(
    private val onClick: (User) -> Unit
) : ListAdapter<User, UserAdapter.VH>(DIFF) {

    class VH(val view: LabelValueView) : RecyclerView.ViewHolder(view)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LabelValueView(parent.context)
        view.layoutParams = RecyclerView.LayoutParams(300, 200)   // 大きさ(px)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        holder.view.setLabel(item.name)
        holder.view.setOnClickListener { onClick(item) }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<User>() {
            override fun areItemsTheSame(oldItem: User, newItem: User) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: User, newItem: User) = oldItem == newItem
        }
    }
}
```

- `onCreateViewHolder`: Viewを新しく作る（回数は少ない）
- `onBindViewHolder`: Viewにデータをつなぐ（何度も呼ばれる。使い回されるため、前のデータが残っていないか注意）
- データを入れるには `adapter.submitList(list)`。完了後に処理したいときは、第2引数にコールバックを渡す: `adapter.submitList(list) { /* 反映後 */ }`
- 項目に余白を付けるには、`RecyclerView.LayoutParams` の `setMargins(l, t, r, b)` が使える

使うところ:

```kotlin
recycler.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
recycler.adapter = adapter
adapter.submitList(SampleData.users)
```

### 4.3 RecyclerView とフォーカス

- 項目のViewが `focusable` なら、方向キーで項目間を移動でき、画面外の項目は自動でスクロールされる
- `recycler.findViewHolderForAdapterPosition(position)` で、その位置のViewHolderを取れる。ただし、まだ画面に配置されていない項目は `null` になる
- データを入れた直後は、レイアウトが終わっていないことがある。`recycler.post { ... }` で、レイアウト後に実行できる
- `clipToPadding="false"` にすると、パディング部分にも項目が描かれる

```kotlin
recycler.post {
    recycler.findViewHolderForAdapterPosition(0)?.itemView?.requestFocus()
}
```

## 5. 画面を作る流れの確認

Fragmentでview bindingを使い、`onDestroyView` で `_binding = null` にする書き方は、`01-focus-pad/2_knowledge.md` の「2. view binding」を参照してください。Fragmentの中で、Fragmentのライフサイクルより遅れてコールバックが呼ばれるときは、`_binding?.` のようにnull安全にします。

## 6. よくある落とし穴

- 複合ビューの `inflate` に、親（`this`）を渡し忘れる
- `onBindViewHolder` で状態を書き換え、使い回されたViewに前の表示が残る
- `submitList` の直後に、ViewHolderを取ろうとして `null` になる
- `RecyclerView` の項目の `layoutParams` を設定せず、大きさが意図と違う
- Manifestに `<activity>` を登録し忘れて、起動時にクラッシュする
- Intentのキーを、送る側と受ける側で別の文字列にしてしまう
- `setBackgroundResource` に、selectorではなく単色を指定し、フォーカスの見た目が出ない
- `invalidate()` を呼ばず、値を変えても見た目が変わらない
