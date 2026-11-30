# 知識まとめ 03: 非同期処理（RxJava・RxRelay・coroutines）

この文書には「Androidでこのアプリを作るために必要な、汎用的な知識とコードスニペット」を書いています。完成アプリの作り方そのものは書いていません。完成アプリを動かして観察し、この文書の知識を使って、自分で作ってください。

前提として、view binding、Fragment、Intentの基本（`01-focus-pad` と `02-program-cards` の知識まとめ）は理解しているものとします。

## 0. 使い方

1. `1_completed-app` を Android Studio で開いて実行する（ソースコードは開かない）。
2. 動きを観察して、紙に書き出す（画面の数、ボタンを押したときの表示の変化、待ち時間、失敗させたときの表示、入力しながらの表示の変化）。
3. この文書を読み、新しいプロジェクトに自分で組み立てる。
4. 詰まったら `4_rulebook.md` のルールに従ってAIに質問する。
5. 完成したら `3_questions.md` に答える。

## 1. なぜ非同期が必要か

- Androidでは、画面を操作する「メインスレッド」で重い処理（通信、ファイル、長い計算）をすると、画面が固まる。長い間固まると、ANR（アプリが応答しない）になる
- 重い処理は別のスレッドで行い、結果を画面に反映するときだけメインスレッドに戻る
- 画面（View）を触れるのは、メインスレッドだけ

## 2. RxJava 3

### 2.1 依存ライブラリ（`app/build.gradle.kts`）

```kotlin
implementation("io.reactivex.rxjava3:rxjava:3.1.8")
implementation("io.reactivex.rxjava3:rxandroid:3.0.2")      // AndroidSchedulers を使うため
implementation("com.jakewharton.rxrelay3:rxrelay:3.0.1")    // RxRelay
```

現場のバージョンが2系のときは、パッケージ名が `io.reactivex.` から始まります（3系は `io.reactivex.rxjava3.`）。

### 2.2 主な型

| 型 | 意味 |
|---|---|
| `Single<T>` | 結果を1つだけ返して終わる（成功か失敗） |
| `Observable<T>` | 値を0個以上、続けて流す |
| `Completable` | 値はなく、完了か失敗だけ |
| `Maybe<T>` | 0個か1個 |

### 2.3 作り方と購読

```kotlin
Single.fromCallable { loadUserBlocking() }   // 中身は、時間のかかる普通の関数
    .subscribeOn(Schedulers.io())            // 処理を走らせるスレッド
    .observeOn(AndroidSchedulers.mainThread()) // 結果を受け取るスレッド
    .subscribe(
        { user -> /* 成功 */ },
        { error -> /* 失敗 */ }
    )
```

- 購読（`subscribe`）して初めて処理が始まる
- `subscribeOn` は、購読元から上流の処理が走るスレッドを決める。`observeOn` は、それより下流を受け取るスレッドを決める
- `Schedulers.io()` は通信やファイル向け、`Schedulers.computation()` は計算向け

### 2.3.1 値の変換

```kotlin
Observable.just(1, 2, 3, 4)
    .filter { it % 2 == 0 }     // 条件に合うものだけ
    .map { it * 10 }            // 値を変換
    .subscribe { println(it) }
```

### 2.4 Disposable（購読の解除）

`subscribe` は `Disposable` を返します。画面が閉じたあとも処理が続くと、クラッシュやメモリリークの原因になるため、解除します。

```kotlin
private val disposables = CompositeDisposable()

disposables.add(single.subscribe(...))

override fun onDestroy() {          // Fragmentなら onDestroyView
    disposables.clear()
    super.onDestroy()
}
```

### 2.5 入力に使われる演算子

| 演算子 | 意味 |
|---|---|
| `debounce(300, TimeUnit.MILLISECONDS)` | 値が流れ込まなくなってから、指定時間後に最後の値を流す |
| `distinctUntilChanged()` | 直前と同じ値は流さない |
| `map` | 値を変換する |
| `flatMap` | 値から別のストリームを作り、全部を並行して流す |
| `concatMap` | 同上だが、順番に1つずつ |
| `switchMap` | 新しい値が来たら、前のストリームを破棄して切り替える |
| `combineLatest` | 複数のストリームの最新値を組み合わせる |

`switchMap` の例（入力ごとに検索し、古い検索は捨てる）:

```kotlin
inputs
    .debounce(300, TimeUnit.MILLISECONDS)
    .distinctUntilChanged()
    .switchMap { word ->
        Single.fromCallable { searchBlocking(word) }
            .subscribeOn(Schedulers.io())
            .toObservable()
    }
    .observeOn(AndroidSchedulers.mainThread())
    .subscribe({ result -> /* 表示 */ }, { error -> /* 失敗 */ })
```

### 2.6 エラー

`onError`（`subscribe` の2つ目のラムダ）が呼ばれたストリームは、終了します。続けたいときは、内側のストリームで `onErrorReturn { ... }` などを使って、エラーを値に変換します。

### 2.7 Cold と Hot

`Single` / `Observable` の多くは、購読するたびに処理が最初から始まります（Cold）。`Relay` や `Subject` は、購読の有無にかかわらず、値が流れ続けます（Hot）。

## 3. RxRelay

`Subject` に似ていますが、`onError` と `onComplete` がなく、「終わらない」ことが保証されたストリームです。値を入れるのは `accept()` です。

| 型 | 振る舞い |
|---|---|
| `PublishRelay<T>` | 購読したあとに `accept` された値だけを流す |
| `BehaviorRelay<T>` | 購読した時点の最新値を1つ流し、以降の値も流す。初期値つきで作れる |
| `ReplayRelay<T>` | 過去の値を、指定した数だけ再生する |

```kotlin
val counter = BehaviorRelay.createDefault(0)
counter.accept(1)
counter.subscribe { println("A:$it") }   // 購読時に最新値 1 が流れる
counter.accept(2)

val events = PublishRelay.create<String>()
events.accept("before")                   // 誰も購読していないので、捨てられる
events.subscribe { println(it) }
```

- `relay.value`（`BehaviorRelay`）で、最新値を直接読める（`null` の可能性があり、型は `T?`）
- 公開するときは `relay.hide()` を使い、外から `accept` できない `Observable` にする
- `object`（シングルトン）に持たせると、画面をまたいで共有できる
- 値を入れる側が複数のスレッドになるときは、`toSerialized()` を使う。Androidでは、値を入れる前にメインスレッドへ寄せることが多い

```kotlin
object ThemeEvents {
    private val relay = BehaviorRelay.createDefault("light")
    val theme: Observable<String> = relay.hide()
    fun change(name: String) = relay.accept(name)
}
```

## 4. coroutines

### 4.1 依存ライブラリ

```kotlin
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")   // lifecycleScope
```

### 4.2 基本

```kotlin
suspend fun loadUser(): User {          // 中断できる関数。suspend関数の中か、コルーチンの中でだけ呼べる
    delay(1000)                         // スレッドを止めずに待つ（Thread.sleepとは違う）
    return User(1, "name", 0f)
}

lifecycleScope.launch {                 // Activityが終われば、自動でキャンセルされる
    val user = loadUser()               // 結果が来るまで、ここで待つ（スレッドは止まらない）
    textView.text = user.name           // メインスレッドで動くので、Viewを触れる
}
```

- Fragmentでは、`viewLifecycleOwner.lifecycleScope` を使う
- スレッドを切り替えるには `withContext(Dispatchers.IO) { ... }`（通信・ファイル向け）。`Dispatchers.Main` はメインスレッド
- 並行して実行して、結果を待つには `async` と `await`（`coroutineScope { }` の中で使う）

```kotlin
val (a, b) = coroutineScope {
    val x = async { loadA() }
    val y = async { loadB() }
    x.await() to y.await()
}
```

### 4.3 例外とキャンセル

```kotlin
lifecycleScope.launch {
    try {
        val list = loadList()
    } catch (e: CancellationException) {
        throw e                        // キャンセルは握りつぶさず、必ず投げ直す
    } catch (e: Exception) {
        // 失敗の表示
    } finally {
        // 成功でも失敗でも、必ず行う後始末
    }
}
```

`CancellationException` は、`Exception` の子孫です。`catch (e: Exception)` だけでは、キャンセルまで捕まえてしまいます。

## 5. RxJavaとcoroutinesの対応（おおまかな目安）

| RxJava / RxRelay | coroutines |
|---|---|
| `Single<T>` | `suspend` 関数 |
| `Observable<T>` | `Flow<T>` |
| `BehaviorRelay` | `StateFlow` に近い |
| `PublishRelay` | `SharedFlow` に近い |
| `Disposable` / `CompositeDisposable` | `Job` / スコープ |
| `subscribeOn` / `observeOn` | `withContext` / `Dispatchers` |

厳密に同じではありません。現場では両方が混在することがあります。

## 6. Android側の部品の知識

- 入力欄の変化: `editText.doAfterTextChanged { text -> ... }`（`androidx.core.widget`）
- チェックボックスの状態: `checkBox.isChecked`
- 表示の切り替え: `view.isVisible = true/false`（`androidx.core.view.isVisible`）。XMLでは `android:visibility="gone"` で、場所ごと消せる
- ProgressBar（くるくる）: 既定のままで、`isVisible` で出し入れできる
- 複数のActivityを持つアプリは、Manifestに全て登録する（Intentは `02-program-cards` の知識まとめ参照）
- Fragmentを、XMLに固定で置く: `FragmentContainerView` の `android:name`
- Fragmentを入れ替える:

```kotlin
supportFragmentManager.beginTransaction()
    .replace(R.id.someContainer, SomeFragment())
    .commit()
```

- 複数のFragmentが、お互いを直接参照せずにやり取りするときは、共有のオブジェクト（Relayなど）を使う方法がある

## 7. デバッグの定石

- いまどのスレッドか確認する: `Log.d("TAG", Thread.currentThread().name)`
- 処理の段階をログに出す: Rxは `doOnNext { Log.d(...) }`、`doOnError`
- メインスレッドで重い処理をして固まっていないか、画面を操作して確かめる
- 失敗の経路を、わざと作って試す（失敗させるスイッチをつける）

## 8. よくある落とし穴

- `Disposable` を解除せず、画面が閉じたあとにコールバックが走る
- `observeOn(mainThread)` を忘れて、バックグラウンドからViewを触りクラッシュする
- `subscribeOn` を書き忘れ、メインスレッドで重い処理が走る
- `subscribe` に `onError` を書かず、エラーでアプリが落ちる
- `Thread.sleep` を、coroutineの中で使ってしまう（スレッドごと止まる）
- `CancellationException` を握りつぶす
- `switchMap` と `flatMap` を取り違える
- 失敗したあと、ProgressBarを消し忘れる（`finally` の使いどころ）
