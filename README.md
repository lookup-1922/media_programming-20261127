# media_programming-20261127
メディアプログラミングおよび演習

おかねすごろく — 設計と3人での分担案
======================================

1. MVCの分担
-----------

M（Model）：ゲームの内容を管理する
  SugorokuModel.java
    人数、手番、サイコロ、移動、所持金、ゲーム終了、状態の通知。
  Player.java
    1人分の名前、位置、所持金、行動回数、CPUかどうか。
  GameState.java
    画面や通信相手に渡す、その時点のゲーム状態。
  Square.java
    マスの種類と、止まったときに起きる処理。
  Observable.java / Observer.java
    状態の変化を通知する授業のサンプル。

V（View）：画面を表示する
  SugorokuView.java
    人数の設定、盤面と駒、所持金、履歴、結果、ボタンの表示。
    JPanelにGraphicsで盤面やサイコロを描画する。
    所持金やサイコロの計算はしない。

C（Controller）：入力を受け取り、ゲーム処理につなぐ
  SugorokuController.java
    ボタンの種類を判断し、ローカル対戦・部屋作成・参加・振る・戻るを実行。
    Model側から届いた状態をViewに表示する。
  LocalConnection.java
    1台で遊ぶときにModelを呼び出す。CPUの自動手番にSwing Timerを使う。
  GameConnection.java
    ローカルとオンラインの操作を同じ形で呼ぶためのインタフェース。
  ConnectionListener.java
    参加位置、最新状態、エラー、切断をControllerへ知らせる。

通信：
  SugorokuServer.java
    ホスト側のModelを管理し、参加者の操作をチェックして全員に状態を送る。
  SugorokuClient.java
    ホストへ操作を送り、届いた状態をControllerへ知らせる。
  NetProtocol.java
    状態を通信できる文字列に変換し、受信した文字列を読み取る。

起動：
  Sugoroku.java
    main。ViewとControllerを作り、JFrameに画面を配置する。


2. 1回の操作の流れ
-----------------

ローカル：
  「サイコロを振る」ボタン
  → Controller
  → LocalConnection
  → Modelが移動・マスの効果・次の手番を計算
  → Observerによる通知
  → Controllerを通してViewが新しい状態を表示

オンライン：
  「サイコロを振る」ボタン
  → Controller
  → Clientがホストへ操作を送信
  → Serverが手番と状態番号を確認
  → ホストのModelが計算
  → Serverが全員に同じ状態を送信
  → 各ClientとControllerを通して各Viewが表示

それぞれのPCが別々にサイコロを振ったり、所持金を計算したりする構造ではない。
全員が同じ結果を見るために、ホストのModelを1つの基準とする。
CPUの手番も、同じModelのrollを使う。


3. 授業の技術を使っている箇所
---------------------------

継承：
  MoneySquare extends Square
  ChanceSquare extends Square
  SugorokuModel extends Observable
  SugorokuView extends JPanel

インタフェース：
  Square implements SquareEvent
  SugorokuController implements ActionListener
  LocalConnection implements GameConnection, Observer
  SugorokuClient implements GameConnection

ポリモーフィズム：
  Modelはマスの効果をSquareEventのapplyとして呼び出す。
  実体がMoneySquareなら決まった金額の増減、
  ChanceSquareならランダムな増減が実行される。
  ControllerもGameConnectionを通して呼び出すため、
  ローカルとオンラインでボタン処理を共通にできる。

Observer：
  Modelが変化すると、setChangedとnotifyObserversで知らせる。
  ローカルではLocalConnection、オンラインではServerが通知を受ける。
  画面は通知されたGameStateを表示する。

ArrayList：
  プレイヤー、盤面のマス、イベント履歴を管理する。

Timer：
  ローカル対戦でCPUの番を自動的に進める。

通信には、これまでのGUIやMVCに加えてSocket、ServerSocket、Threadを使う。
通信待ちで画面が止まらないようにする部分は、通常のボタン課題より複雑になる。


4. 3人で実際に分担するなら
-------------------------

担当A：Modelとルール
  主にSugorokuModel.java、Player.java、GameState.java、Square.java。
  マスの追加、金額の調整、勝敗の条件を担当する。
  レポートはルールとデータ構造、継承・ポリモーフィズムの説明。

担当B：Viewと画面操作の見せ方
  主にSugorokuView.java。
  盤面、色、駒、操作画面、結果の表示を担当する。
  レポートは画面構成、操作手順、ユーザーズマニュアル。

担当C：Controllerと対戦のつなぎ込み
  主にSugorokuController.java、LocalConnection.java、通信3ファイル、
  GameConnection.java、ConnectionListener.java、Sugoroku.java。
  ローカルとオンラインの切り替え、参加・退出、CPU手番を担当する。
  レポートは全体の処理の流れと通信の説明。

通信担当は負担が大きい。
Aが通信時のゲーム状態の確認、Bが接続画面と別PCでの確認を手伝い、
Cのレポート量を軽くするなどして実際の負担を調整する。
誰かをレポートだけの担当にせず、全員がコードを担当する。


5. ファイルはどう共有するか
-------------------------

・全員が同じ一式を持ち、それぞれ担当ファイルを編集する。
・同時に1つのJavaファイルへ書き込む必要はない。
・変更した担当ファイルを共有し、同じsrcフォルダへ集める。
・全ファイルをまとめてコンパイルして、1つのアプリとして起動する。
・結合とはコードを全部1ファイルへ貼り付けることではない。
・他の人が使うクラス名やメソッド名、引数、返す値を変えるときは先に相談する。
・共有前に、元のファイルを日付付きの別フォルダやZIPで残すと戻しやすい。
・最初から大きく作り替えず、1つ変更して動かすことを繰り返す。

既存の第1〜7回のJavaファイルと混ぜず、
このsugorokuフォルダだけを独立して開いて作業する。


6. 変更しやすい場所
-----------------

盤面のイベント：
  SugorokuModel.createBoard()
  Square.java内のMoneySquare、ChanceSquare。

初期金額：
  Playerの初期値と、SugorokuModel.clearGame()の両方をそろえる。
  Viewのルール表示も合わせて変更する。

行動回数：
  SugorokuViewのrounds。
  現在は5、10、15回の選択。

画面の色・大きさ：
  SugorokuViewの色定数、Sugoroku.javaのフレームサイズ。

改良案：
  自分で進路を選ぶ、アイテムを買う、イベントの選択肢を付けるなど。
  選択肢を入れてから、その選択をCPUにも行わせると戦略性を追加できる。
  新機能を同時に増やさず、まず現在の1台対戦を全員のPCで起動して確認する。
