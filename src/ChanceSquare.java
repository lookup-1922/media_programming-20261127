import java.util.Random;

public class ChanceSquare extends Square{
    private static final int[] AMOUNTS = {20000, 5000, 2000, -1000, -3000, -6000};

    public ChanceSquare(String name) {
        super(name, "ランダムマスだ！", "CHANCE");
    }

    @Override
    public String apply(Player p, Random r) {
        int amount = AMOUNTS[r.nextInt(AMOUNTS.length)];
        return changeMoney(p, amount);
    }
}
