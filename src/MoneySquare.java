import java.util.Random;

public class MoneySquare extends Square {
    private int amount;

    public MoneySquare(String name, int amount){
        super(name, (amount >= 0 ? "+" : "") + amount + "円", "MONEY");
        this.amount = amount;
    }

    @Override
    public String apply(Player p, Random r){
        return changeMoney(p, amount);
    }
}
