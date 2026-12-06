import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Observable;
import java.util.Observer;

public class SugorokuController implements ActionListener, Observer {
    // ModelとView
    private SugorokuModel model;
    private SugorokuView view;

    // コンストラクタ
    public SugorokuController(SugorokuView view) {
        this.view = view;
        this.model = new SugorokuModel();
        // Viewからの操作を受け取る
        this.view.setController(this);
        // Modelの状態変化を監視する
        this.model.addObserver(this);
    }

    // ボタン操作時の処理
    // 適当に用意した
    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();
        switch (command) {
            case "create":
                createGame();
                break;
            case "roll":
                rollDice();
                break;
            case "restart":
                restartGame();
                break;
            case "setup":
                returnToSetup();
                break;
        }
    }

    // Modelの状態変化を受け取る
    @Override
    public void update(Observable o, Object arg) {
        view.updateView(model.getGameState());
    }

    // ゲームを開始する
    private void createGame() {
        // ゲーム開始処理
    }

    // サイコロを振る
    private void rollDice() {
        // サイコロを振る処理
    }

    // ゲームを再開する
    private void restartGame() {
        // ゲームの初期化・再開始処理
    }

    // 設定画面に戻る
    private void returnToSetup() {
        // セットアップ画面への切り替え処理
    }
}
