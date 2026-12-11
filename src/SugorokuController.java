import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class SugorokuController implements ActionListener, Observer {
    // ModelとView
    private SugorokuModel model;
    private SugorokuView view;

    // コンストラクタ
    public SugorokuController(SugorokuView view) {
        this.view = view;

        // Viewからの操作を受け取る
        this.view.setController(this);
    }

    // ボタン操作時の処理
    // 適当に用意した
    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();
        switch (command) {
            case "START":
                createGame();
                break;
            case "ROLL":
                rollDice();
                break;
            case "RESET":
                restartGame();
                break;
            case "MENU":
                returnToSetup();
                break;
        }
    }

    // Modelの状態変化を受け取る
    @Override
    public void update(Observable o, Object arg) {
        view.display(model.getState());
    }

    // ゲームを開始する
    private void createGame() {
        // modelの初期化
        int playerCount = view.getPlayerCount();
        int maxTurns = view.getTurns();
        String[] playerNames = view.getPlayerNames();
        
        this.model = new SugorokuModel(playerCount, maxTurns, playerNames);

        // Modelの状態変化を監視する
        this.model.addObserver(this);

        model.startGame();
        view.showGame();
        view.display(model.getState());
    }

    // サイコロを振る
    private void rollDice() {
        model.roll();
    }

    // ゲームを再開する
    private void restartGame() {
        model.resetGame();
        view.display(model.getState());
    }

    // 設定画面に戻る
    private void returnToSetup() {
        // セットアップ画面への切り替え処理
        model.resetGame();
        view.showSetup();
    }

    // ソフトを終了する
    public void shutdown() {
        // 通信を実装することを見越した処理
    }
}
