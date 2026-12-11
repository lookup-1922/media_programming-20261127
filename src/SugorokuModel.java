import java.util.ArrayList;
import java.util.Random;

public class SugorokuModel extends Observable {
    private int playerCount;
    private int maxTurns;
    private int currentPlayer;
    private int round;
    private int lastDice;
    private String phase;
    private String message;
    private Random random;
    private ArrayList<Player> players;
    private ArrayList<Square> board;
    private ArrayList<String> history;

    public SugorokuModel(int playerCount, int maxTurns, String[] names) {
        this.playerCount = playerCount;
        this.maxTurns = maxTurns;
        this.random = new Random();
        this.players = new ArrayList<Player>();
        for (int i = 0; i < playerCount; i++) {
            String name = (names != null && i < names.length && names[i] != null && !names[i].isEmpty())
                    ? names[i]
                    : "プレイヤー" + (i + 1);
            this.players.add(new Player(i, name));
        }
        this.board = createBoard();
        this.history = new ArrayList<String>();
        this.currentPlayer = 0;
        this.round = 1;
        this.lastDice = 0;
        this.phase = "READY";
        this.message = "ゲーム準備完了！";
    }

    public GameState getState() {
        GameState state = new GameState();
        state.playerCount = this.playerCount;
        state.maxTurns = this.maxTurns;
        state.currentPlayer = this.currentPlayer;
        state.round = this.round;
        state.lastDice = this.lastDice;
        state.phase = this.phase;
        state.message = this.message;
        for (Player p : this.players) {
            state.players.add(new Player(p));
        }
        state.squares = new ArrayList<Square>(this.board);
        state.history = new ArrayList<String>(this.history);
        return state;
    }

    public void startGame() {
        this.currentPlayer = 0;
        this.round = 1;
        this.lastDice = 0;
        this.phase = "PLAYING";
        this.message = players.get(currentPlayer).name + "のターンです。サイコロを振ってください。";
        addHistory("ゲーム開始！（全" + maxTurns + "ターン）");
        changed();
    }

    public void roll() {
        if (isFinished()) {
            return;
        }

        Player p = players.get(currentPlayer);
        int dice = random.nextInt(6) + 1;
        this.lastDice = dice;

        int boardSize = board.size();
        int nextPos = p.position + dice;
        String lapBonusMsg = "";
        if (nextPos >= boardSize) {
            p.money += 3000;
            lapBonusMsg = "（スタート通過ボーナス +3000円！）";
        }
        p.position = nextPos % boardSize;
        p.turns++;

        Square landed = board.get(p.position);
        String eventMsg = landed.apply(p, random);
        String log = "[" + round + "周目] " + p.name + "は" + dice + "を出した！ " + eventMsg + lapBonusMsg;
        this.message = log;
        addHistory(log);

        nextTurn();
        changed();
    }

    public void resetGame() {
        for (Player p : players) {
            p.position = 0;
            p.money = 10000;
            p.turns = 0;
        }
        this.history.clear();
        this.currentPlayer = 0;
        this.round = 1;
        this.lastDice = 0;
        this.phase = "PLAYING";
        this.message = "ゲームをリセットしました。" + players.get(0).name + "のターンです。";
        addHistory("ゲームをリセットしました。");
        changed();
    }

    public boolean isFinished() {
        return "FINISHED".equals(this.phase) || this.round > this.maxTurns;
    }

    public static ArrayList<Square> createBoard() {
        ArrayList<Square> list = new ArrayList<Square>();
        list.add(new Square("スタート", "通過するたびに+3000円", "START"));
        list.add(new MoneySquare("アルバイト代", 2000));
        list.add(new ChanceSquare("チャンスマス"));
        list.add(new MoneySquare("外食で出費", -1500));
        list.add(new Square("休憩所", "ひとやすみ（増減なし）", "NORMAL"));
        list.add(new MoneySquare("臨時ボーナス", 4000));
        list.add(new ChanceSquare("ハプニングマス"));
        list.add(new MoneySquare("スマホ修理費", -3000));
        list.add(new MoneySquare("お小遣い", 1500));
        list.add(new ChanceSquare("運命の分かれ道"));
        list.add(new MoneySquare("税金支払い", -2500));
        list.add(new Square("公園", "のんびり散歩（増減なし）", "NORMAL"));
        list.add(new MoneySquare("宝くじ当選", 5000));
        list.add(new ChanceSquare("チャンスマス"));
        list.add(new MoneySquare("落とし物", -2000));
        list.add(new MoneySquare("副業収入", 3000));
        return list;
    }

    public void nextTurn() {
        currentPlayer++;
        if (currentPlayer >= playerCount) {
            currentPlayer = 0;
            round++;
        }

        if (round > maxTurns) {
            this.phase = "FINISHED";
            Player winner = players.get(0);
            for (Player p : players) {
                if (p.money > winner.money) {
                    winner = p;
                }
            }
            this.message = "ゲーム終了！ 優勝は " + winner.name + "（所持金: " + winner.money + "円）です！";
            addHistory(this.message);
        } else {
            this.message += " / 次は" + players.get(currentPlayer).name + "のターン";
        }
    }

    public void addHistory(String text) {
        this.history.add(text);
    }

    private void changed() {
        setChanged();
        notifyObservers();
    }
}