public class Player {
    public int id;
    public String name;
    public int position; 
    public int money;
    public int turns;

    // このコンストラクタではプレイヤー番号, 名前, 初期位置0, 所持金0, ターン数0を設定
    Player(int id, String name){
        this.id = id;
        this.name = name; 
        position = 0;
        money = 0;
        turns = 0;
    }

    // コピーコンストラクタ
    Player(Player other){
       /*
       other.id = id;
       other.money = money;
       other.name = name;
       other.position = position;
       other.turns = turns;
       */

       // たぶんこっちが正しい.
       this.id = other.id;
       this.name = other.name;
       this.position = other.position;
       this.money = other.money;
       this.turns = other.turns;
    }
}
