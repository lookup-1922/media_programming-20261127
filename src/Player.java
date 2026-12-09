public class Player {
    public int id;
    public String name;
    public int position; 
    public int money;
    public int turns;
    Player(int id, String name){ /* 
          このコンストラクタではプレイヤー番号，
          名前，初期位置０，所持金０，ターン数０
          を設定 */ 
        this.id = id;
        this.name = name; 
        position = 0;
        money = 0;
        turns = 0;
    }
    Player(Player other){
        other.id = id;
        other.money = money;
        other.name = name;
        other.position = position;
        other.turns = turns;
    }
}


