import javax.swing.SwingUtilities;

public class Sugoroku {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Viewを生成 (仮置き)
            SugorokuView view = new SugorokuView();

            // Controllerを生成
            // Controller内部でModelも生成される
            SugorokuController controller = new SugorokuController(view);

            // ウィンドウ終了時の処理
            view.setDefaultCloseOperation(
                JFrame.DO_NOTHING_ON_CLOSE
            );

            view.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    controller.shutdown();
                    view.dispose();
                }
            });

            // 画面を初期状態にする
            view.showSetup();

            // Viewを表示
            view.setVisible(true);
        });
    }
}
