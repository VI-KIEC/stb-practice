# 知識まとめ 01: フォーカスとキーイベント、画面の土台

この文書には「Androidでこのアプリを作るために必要な、汎用的な知識とコードスニペット」を書いています。完成アプリの作り方そのものは書いていません。完成アプリを動かして観察し、この文書の知識を使って、自分で作ってください。

## 0. 使い方

1. `1_completed-app` を Android Studio で開いて実行する（ソースコードは開かない）。
2. 動きを観察して、紙に「何ができているか」を箇条書きにする（画面の構成、キーを押したときの反応、表示される文字）。
3. この文書を読み、新しいプロジェクトに自分で組み立てる。
4. 詰まったら `4_rulebook.md` のルールに従ってAIに質問する。
5. 完成したら `3_questions.md` に答える。

## 1. プロジェクトの基本構造

| 場所 | 役割 |
|---|---|
| `AndroidManifest.xml` | アプリの宣言。Activityの登録、起動の入口（LAUNCHER）を書く |
| `app/src/main/java/...` | Kotlinのコード |
| `app/src/main/res/layout/` | 画面のXML |
| `app/src/main/res/drawable/` | 図形・背景のXML、画像 |
| `app/build.gradle.kts` | 依存ライブラリ、viewBindingなどの設定 |

Activityは画面の入れ物で、Manifestに登録されたものだけが起動できます。

```xml
<activity android:name=".MainActivity" android:exported="true">
    <intent-filter>
        <action android:name="android.intent.action.MAIN" />
        <category android:name="android.intent.category.LAUNCHER" />
    </intent-filter>
</activity>
```

テレビ（STB）向けには、起動の入口にもう1行 `android.intent.category.LEANBACK_LAUNCHER` を足します。タッチ画面が必須でないことを示す `<uses-feature android:name="android.hardware.touchscreen" android:required="false" />` もあります。

### Fragment と FragmentContainerView

FragmentはActivityの中に置く、画面の部品です。レイアウトのIDをコンストラクタに渡す書き方が簡単です。

```kotlin
class SampleFragment : Fragment(R.layout.fragment_sample)
```

ActivityのXMLに固定で置くときは `FragmentContainerView` を使います。`android:name` にクラスの完全修飾名を書きます。

```xml
<androidx.fragment.app.FragmentContainerView
    xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/container"
    android:name="com.example.sample.SampleFragment"
    android:layout_width="match_parent"
    android:layout_height="match_parent" />
```

ActivityからFragmentを取り出すには `supportFragmentManager.findFragmentById(R.id.container)` を使います。

Fragmentには、Activityより細かいライフサイクルがあります。主なものは次のとおりです。

- `onCreateView`: Viewを作る（レイアウトIDを渡す書き方では自動）
- `onViewCreated`: Viewが作られた直後。Viewの設定はここで行う
- `onDestroyView`: Viewが破棄される。Viewを指す変数は、ここまでに手放す

## 2. view binding

`findViewById` の代わりに、XMLのViewを型つきで参照できる仕組みです。

有効化（`app/build.gradle.kts`）:

```kotlin
android {
    buildFeatures {
        viewBinding = true
    }
}
```

命名規則: レイアウト `activity_main.xml` から `ActivityMainBinding` が生成されます。`fragment_sample.xml` なら `FragmentSampleBinding` です。XMLの `android:id="@+id/title_text"` は `binding.titleText` になります（snake_caseはcamelCaseへ）。

Activityでの使い方:

```kotlin
class SampleActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivitySampleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.titleText.text = "こんにちは"
    }
}
```

Fragmentでの使い方（Viewより長生きするため、手放す処理が必要）:

```kotlin
class SampleFragment : Fragment(R.layout.fragment_sample) {
    private var _binding: FragmentSampleBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentSampleBinding.bind(view)
        binding.titleText.text = "こんにちは"
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
```

`_binding` を `null` にしないと、破棄されたViewを指し続けて、メモリリークの原因になります。

## 3. ConstraintLayout

Viewどうしの位置関係を「制約」で決めるレイアウトです。各Viewに、横方向と縦方向の制約を最低1つずつ付けます。

主な属性（`app:` の名前空間）:

| 属性 | 意味 |
|---|---|
| `layout_constraintStart_toStartOf="parent"` | このViewの左端を、親の左端に合わせる |
| `layout_constraintEnd_toEndOf="@id/x"` | このViewの右端を、xの右端に合わせる |
| `layout_constraintTop_toBottomOf="@id/x"` | このViewの上端を、xの下端につなげる（xの下に置く） |
| `layout_constraintStart_toEndOf="@id/x"` | このViewの左端を、xの右端につなげる（xの右に置く） |
| `layout_constraintBottom_toBottomOf="parent"` | 下端を親の下端に合わせる |

幅・高さの指定:

- `wrap_content`: 中身の大きさ
- `match_parent`: 親いっぱい（ConstraintLayoutでは非推奨）
- `0dp`: 「制約の範囲いっぱいに広がる」（match constraint）。左右（または上下）の両側に制約があるときに使う

余白は `android:layout_margin` などで指定します。制約された側にだけ効きます。

チェーン: 複数のViewが、お互いに向かい合う制約（AのEnd → BのStart、BのStart → AのEnd）でつながると「チェーン」になります。チェーンの中で幅を `0dp` にすると、余った幅を等分します。

```xml
<TextView
    android:id="@+id/labelA"
    android:layout_width="0dp"
    android:layout_height="wrap_content"
    android:text="左"
    app:layout_constraintStart_toStartOf="parent"
    app:layout_constraintEnd_toStartOf="@id/labelB"
    app:layout_constraintTop_toTopOf="parent" />

<TextView
    android:id="@+id/labelB"
    android:layout_width="0dp"
    android:layout_height="wrap_content"
    android:text="右"
    app:layout_constraintStart_toEndOf="@id/labelA"
    app:layout_constraintEnd_toEndOf="parent"
    app:layout_constraintTop_toTopOf="parent" />
```

IDの参照は、定義より前に書いても構いません。Android Studioの Design タブ、または Layout Inspector で、制約を目で確認できます。

## 4. フォーカス

リモコン操作では「今どのViewが選ばれているか」が重要です。これがフォーカスです。

### 4.1 基本の用語

- `isFocusable` / `android:focusable="true"`: キー操作でフォーカスを受け取れるか。`Button` は初期値でtrue、`TextView` はfalse
- `focusableInTouchMode`: タッチ操作中でもフォーカスを受け取れるか（EditTextなどが該当）
- タッチモード: 画面にタッチした後の状態。キーを押すとキーボードモードに切り替わる。タッチモードでは、通常のViewのフォーカス枠は出ない。エミュレータでキーボードの矢印を押してから確認する
- `view.requestFocus()`: そのViewにフォーカスを要求する。対象が `focusable` で、表示されている必要がある
- `view.hasFocus()` / `view.isFocused`: フォーカスの有無
- `activity.currentFocus`: Activityの中で、いまフォーカスを持っているView

### 4.2 フォーカス移動の決まり方

方向キーを押すと、Androidは、現在のViewから見てその方向にある `focusable` なViewのうち、最も近いものを探して移動します。次の属性で、移動先を固定することもできます。

```xml
<Button
    android:id="@+id/b1"
    android:nextFocusRight="@id/b2"
    android:nextFocusDown="@id/b3" ... />
```

`nextFocusUp` / `nextFocusDown` / `nextFocusLeft` / `nextFocusRight` / `nextFocusForward` があります。指定した場合は、探索より優先されます。

### 4.3 フォーカスの変化を知る

```kotlin
button.setOnFocusChangeListener { view, hasFocus ->
    if (hasFocus) { /* フォーカスを得た */ } else { /* 失った */ }
}
```

### 4.4 見た目をフォーカスで変える

背景に `selector` を使います（セクション6）。`state_focused="true"` の項目がフォーカス時の見た目になります。

## 5. キーイベント

### 5.1 イベントの流れ

リモコンのボタンを押すと、`KeyEvent` が次の順に渡されます。

1. Activity の `dispatchKeyEvent`
2. Viewの階層（フォーカスのあるViewから）。各Viewの `onKeyDown` / `onKeyUp` が呼ばれる
3. どのViewも処理しなかった場合、Activity の `onKeyDown` / `onKeyUp`
4. 誰も処理しなかった場合、Androidが方向キーに応じたフォーカス移動を行う

各段階の戻り値 `true` は「このイベントは処理した」の意味で、以降の処理は行われません。`false`（または `super` の戻り値）は「処理していない」の意味です。

### 5.2 よく使うキーコード

| 定数 | リモコンの操作 |
|---|---|
| `KeyEvent.KEYCODE_DPAD_UP` / `DOWN` / `LEFT` / `RIGHT` | 上下左右 |
| `KeyEvent.KEYCODE_DPAD_CENTER` | 決定 |
| `KeyEvent.KEYCODE_ENTER` | Enter（キーボード） |
| `KeyEvent.KEYCODE_BACK` | 戻る |

`KeyEvent.keyCodeToString(keyCode)` で、名前の文字列（例: `KEYCODE_DPAD_RIGHT`）に変換できます。

### 5.3 書き方

```kotlin
override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
    return when (keyCode) {
        KeyEvent.KEYCODE_DPAD_CENTER -> {
            // 処理する
            true
        }
        else -> super.onKeyDown(keyCode, event)
    }
}
```

`Button` のような標準のViewは、決定キー（`DPAD_CENTER`）やEnterを押して離したときに、自分でクリック（`performClick`）を呼びます。`setOnClickListener` はその結果を受け取ります。

特定のViewだけでキーを処理したいときは、`setOnKeyListener { view, keyCode, event -> ... }` も使えます。1つのキー操作で `ACTION_DOWN` と `ACTION_UP` の両方が来る点に注意してください（`event.action` で区別する）。

## 6. 背景の selector

状態ごとに見た目を切り替えるXMLです。上から順に評価され、最初に条件が合った項目が採用されます。

```xml
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_pressed="true">
        <shape android:shape="rectangle">
            <solid android:color="#C0392B" />
            <corners android:radius="8dp" />
        </shape>
    </item>
    <item android:state_focused="true">
        <shape android:shape="rectangle">
            <solid android:color="#F39C12" />
            <stroke android:width="4dp" android:color="#FFFFFF" />
        </shape>
    </item>
    <item>
        <shape android:shape="rectangle">
            <solid android:color="#34495E" />
        </shape>
    </item>
</selector>
```

Viewに設定するには `android:background="@drawable/ファイル名"` と書きます。最後の、条件のない項目が「通常時」です。

## 7. Toast とラムダ

```kotlin
Toast.makeText(requireContext(), "メッセージ", Toast.LENGTH_SHORT).show()
```

`requireContext()` はFragmentから、Activityでは `this` を使います。リスナーは、Kotlinではラムダで書けます。

```kotlin
button.setOnClickListener { /* 押されたときの処理 */ }
```

文字列に値を埋め込むには `"押した: ${button.text}"` と書きます。複数のViewに同じ処理をつけたいときは、Viewを `List` に入れて `forEach` で回せます。

## 8. 動かし方と確認の仕方

- エミュレータ: Android Studio の Device Manager で作る。スマホ型でも、Android TV型でもよい
- キー操作: パソコンの矢印キーと、Enterキーで操作できる（エミュレータの画面をクリックしてから）。うまく効かないときは、エミュレータの設定で「ハードウェアキーボードを有効にする」を確認する
- コマンドからキーを送る: `adb shell input keyevent KEYCODE_DPAD_RIGHT`
- ログ: `Log.d("TAG", "keyCode=$keyCode")` を書き、Logcat で見る

## 9. よくある落とし穴

- `focusable` がfalseのViewには、フォーカスが当たらない
- `onKeyDown` で、処理していないのに `true` を返すと、以降のフォーカス移動が起きない
- Fragmentの `_binding` を `null` にし忘れる
- `requestFocus()` は、Viewがまだ画面に表示されていないと失敗することがある
- タッチモードのまま確認して、「フォーカス枠が出ない」と勘違いする
- XMLのID名とKotlinの参照名（camelCase）の食い違い
- ConstraintLayoutで、縦または横の制約が足りず、Viewが左上に寄る
