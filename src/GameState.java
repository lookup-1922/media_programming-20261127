import java.util.ArrayList;

public class GameState {
    public int playerCount;
    public int maxTurns;
    public int currentPlayer;
    public int round;
    public int lastDice;
    public String phase;
    public String message;
    public ArrayList<Player> players;
    public ArrayList<Square> squares;
    public ArrayList<String> history;

    public GameState() {
        this.players = new ArrayList<Player>();
        this.squares = new ArrayList<Square>();
        this.history = new ArrayList<String>();
    }
}