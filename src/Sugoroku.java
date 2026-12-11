import javax.swing.*;
import java.awt.event.*;

public class Sugoroku {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Viewを生成
            SugorokuView view = new SugorokuView();

            // Controllerを生成
            // Controller内部でModelも生成される
            SugorokuController controller = new SugorokuController(view);

            // JFrameを生成
            JFrame frame = new JFrame("おかねすごろく");
            frame.setContentPane(view);

            // ウィンドウ終了時の処理
            frame.setDefaultCloseOperation(
                JFrame.DO_NOTHING_ON_CLOSE
            );

            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    controller.shutdown();
                    frame.dispose();
                }
            });

            // 画面を初期状態にする
            view.showSetup();

            // Viewを表示
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
