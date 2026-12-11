import java.util.Random;

public class Square implements SquareEvent {
    protected String name;
    protected String description;
    protected String kind;

    public Square(String name, String description, String kind){
        this.name = name;
        this.description = description;
        this.kind = kind;
    }

    public String getName(){
        return name;
    }

    public String getDescription(){
        return description;
    }

    public String getKind(){
        return kind;
    }

    protected String changeMoney(Player p, int amount) {
        p.money += amount;
        if (amount > 0) {
            return p.name + "は" + name + "に止まり、" + amount + "円を手に入れた！";
        } else if (amount < 0) {
            return p.name + "は" + name + "に止まり、" + (-amount) + "円を失った…";
        } else {
            return p.name + "は" + name + "に止まった。";
        }
    }

    public String apply(Player p, Random r){
        return p.name + "は" + name + "に止まった。（" + description + "）";
    }



}
