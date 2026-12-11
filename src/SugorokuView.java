import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

// View (V)：ゲームの情報を画面へ表示する。ゲームの計算はModelが行う。
public class SugorokuView extends JPanel {
  private CardLayout pages = new CardLayout();
  private JPanel setupPage = new JPanel(new BorderLayout(12,16));
  private JPanel gamePage = new JPanel(new BorderLayout(12,12));
  private JComboBox<Integer> playerCount = new JComboBox<Integer>(new Integer[]{3,4});
  private JComboBox<Integer> turns = new JComboBox<Integer>(new Integer[]{5,10,15});
  private JTextField[] playerNames = new JTextField[4];
  private JButton rollButton;
  private JButton startButton;
  private JButton resetButton;
  private PlayerCard[] playerCards = new PlayerCard[4];
  private BoardPanel boardPanel = new BoardPanel();
  private GameState state;
  private ActionListener controller;

  private JButton menuButton;
  private JLabel setupStatus = new JLabel("プレイヤーを設定してください。");
  private JLabel turnLabel = new JLabel("ゲーム開始前",JLabel.RIGHT);
  private JTextArea messageArea = new JTextArea(2,20);
  private JTextArea historyArea = new JTextArea(4,20);
  private JPanel playerList = new JPanel(new GridLayout(4,1,0,8));

  private static final Color BACK = new Color(241,245,248);
  private static final Color TEXT = new Color(36,53,72);
  private static final Color LINE = new Color(204,217,229);
  private static final Color[] PLAYER_COLORS = {
    new Color(214,78,84), new Color(60,113,206),
    new Color(211,142,26), new Color(122,83,181)
  };

  public SugorokuView() {
    this.setLayout(pages);
    this.setBackground(BACK);
    this.setPreferredSize(new Dimension(1060,760));

    buildSetup();
    buildGame();
    this.add(setupPage,"SETUP");
    this.add(gamePage,"GAME");
    showSetup();
  }

  // Controller担当からActionListenerを受け取り、各ボタンに登録する。
  public void setController(ActionListener listener) {
    if(controller!=null) {
      startButton.removeActionListener(controller);
      rollButton.removeActionListener(controller);
      resetButton.removeActionListener(controller);
      menuButton.removeActionListener(controller);
    }
    controller=listener;
    if(controller!=null) {
      startButton.addActionListener(controller);
      rollButton.addActionListener(controller);
      resetButton.addActionListener(controller);
      menuButton.addActionListener(controller);
    }
  }

  public int getPlayerCount() {
    return ((Integer)playerCount.getSelectedItem()).intValue();
  }

  public int getTurns() {
    return ((Integer)turns.getSelectedItem()).intValue();
  }

  public String[] getPlayerNames() {
    String[] names=new String[getPlayerCount()];
    for(int i=0;i<names.length;i++) {
      names[i]=playerNames[i].getText().trim();
      if(names[i].length()==0) names[i]="プレイヤー"+(i+1);
    }
    return names;
  }

  public void showSetup() {
    pages.show(this,"SETUP");
  }

  public void showGame() {
    pages.show(this,"GAME");
  }

  // Model側で計算されたGameStateを受け取り、表示だけを更新する。
  public void display(GameState next) {
    state=next;
    if(state==null) return;

    boolean playing="PLAYING".equals(state.phase);
    boolean finished="FINISHED".equals(state.phase);
    turnLabel.setText(finished ? "ゲーム終了" :
      playing ? "第"+state.round+"手番　／　P"+(state.currentPlayer+1)+"の番" : "開始待ち");
    messageArea.setText(state.message==null ? "" : state.message);

    ArrayList<Player> players=state.players;
    for(int i=0;i<playerCards.length;i++) {
      if(players!=null && i<players.size()) {
        Player p=players.get(i);
        int rank=0;
        if(finished) {
          rank=1;
          for(Player other:players) if(other.money>p.money) rank++;
        }
        playerCards[i].display(p,playing && state.currentPlayer==p.id,rank);
        playerCards[i].setVisible(true);
      } else {
        playerCards[i].setVisible(false);
      }
    }

    StringBuilder log=new StringBuilder();
    if(state.history!=null) {
      for(String line:state.history) {
        if(log.length()>0) log.append('\n');
        log.append(line);
      }
    }
    historyArea.setText(log.toString());
    historyArea.setCaretPosition(historyArea.getDocument().getLength());

    rollButton.setEnabled(playing);
    resetButton.setEnabled(finished);
    playerList.revalidate();
    boardPanel.repaint();
    gamePage.repaint();
  }

  public void showStatus(String text) {
    setupStatus.setText(text==null ? "" : text);
  }

  private void buildSetup() {
    setupPage.setBackground(BACK);
    setupPage.setBorder(new EmptyBorder(22,32,22,32));

    JLabel heading=new JLabel("おかねすごろく",JLabel.CENTER);
    heading.setFont(new Font("SansSerif",Font.BOLD,30));
    heading.setForeground(TEXT);
    setupPage.add(heading,BorderLayout.NORTH);

    JPanel form=new JPanel(new GridLayout(0,2,12,12));
    form.setBackground(Color.WHITE);
    form.setBorder(new CompoundBorder(new LineBorder(LINE),new EmptyBorder(22,26,22,26)));
    form.add(new JLabel("プレイ人数（3〜4人）"));
    form.add(playerCount);
    form.add(new JLabel("1人あたりの手番数"));
    form.add(turns);
    turns.setSelectedItem(Integer.valueOf(10));
    for(int i=0;i<4;i++) {
      form.add(new JLabel("プレイヤー"+(i+1)+"の名前"));
      playerNames[i]=new JTextField("プレイヤー"+(i+1),16);
      form.add(playerNames[i]);
    }
    playerCount.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        playerNames[3].setEnabled(getPlayerCount()==4);
      }
    });
    playerNames[3].setEnabled(false);
    setupPage.add(form,BorderLayout.CENTER);

    JPanel footer=new JPanel(new BorderLayout(8,10));
    footer.setOpaque(false);
    JLabel rule=new JLabel("1台のPCを交代で操作。最後の所持金が多い人の勝ちです。",JLabel.CENTER);
    footer.add(rule,BorderLayout.NORTH);
    setupStatus.setHorizontalAlignment(JLabel.CENTER);
    footer.add(setupStatus,BorderLayout.CENTER);
    startButton=new JButton("ゲーム開始");
    startButton.setActionCommand("START");
    startButton.setFont(new Font("SansSerif",Font.BOLD,16));
    footer.add(startButton,BorderLayout.SOUTH);
    setupPage.add(footer,BorderLayout.SOUTH);
  }

  private void buildGame() {
    gamePage.setBackground(BACK);
    gamePage.setBorder(new EmptyBorder(18,20,16,20));

    JPanel header=new JPanel(new BorderLayout());
    header.setOpaque(false);
    JLabel title=new JLabel("おかねすごろく");
    title.setFont(new Font("SansSerif",Font.BOLD,24));
    title.setForeground(TEXT);
    turnLabel.setFont(new Font("SansSerif",Font.BOLD,16));
    header.add(title,BorderLayout.WEST);
    header.add(turnLabel,BorderLayout.EAST);
    gamePage.add(header,BorderLayout.NORTH);

    JPanel content=new JPanel(new BorderLayout(14,0));
    content.setOpaque(false);
    boardPanel.setBackground(BACK);
    boardPanel.setPreferredSize(new Dimension(650,530));
    content.add(boardPanel,BorderLayout.CENTER);

    JPanel side=new JPanel(new BorderLayout(0,8));
    side.setOpaque(false);
    side.setPreferredSize(new Dimension(245,500));
    JLabel playerHeading=new JLabel("プレイヤー・所持金");
    playerHeading.setFont(new Font("SansSerif",Font.BOLD,16));
    side.add(playerHeading,BorderLayout.NORTH);
    playerList.setOpaque(false);
    for(int i=0;i<4;i++) {
      playerCards[i]=new PlayerCard();
      playerList.add(playerCards[i]);
    }
    side.add(playerList,BorderLayout.CENTER);
    content.add(side,BorderLayout.EAST);
    gamePage.add(content,BorderLayout.CENTER);

    JPanel footer=new JPanel(new BorderLayout(8,7));
    footer.setOpaque(false);
    messageArea.setEditable(false);
    messageArea.setLineWrap(true);
    messageArea.setWrapStyleWord(true);
    messageArea.setFont(new Font("SansSerif",Font.PLAIN,13));
    messageArea.setBackground(Color.WHITE);
    messageArea.setBorder(new EmptyBorder(6,9,6,9));
    footer.add(messageArea,BorderLayout.NORTH);

    JPanel buttons=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,2));
    buttons.setOpaque(false);
    rollButton=new JButton("サイコロを振る");
    rollButton.setActionCommand("ROLL");
    resetButton=new JButton("もう一度遊ぶ");
    resetButton.setActionCommand("RESET");
    menuButton=new JButton("設定へ戻る");
    menuButton.setActionCommand("MENU");
    buttons.add(rollButton);
    buttons.add(resetButton);
    buttons.add(menuButton);
    footer.add(buttons,BorderLayout.CENTER);

    historyArea.setEditable(false);
    historyArea.setFont(new Font("SansSerif",Font.PLAIN,12));
    historyArea.setBackground(Color.WHITE);
    JScrollPane scroll=new JScrollPane(historyArea);
    scroll.setPreferredSize(new Dimension(400,72));
    footer.add(scroll,BorderLayout.SOUTH);
    gamePage.add(footer,BorderLayout.SOUTH);

    rollButton.setEnabled(false);
    resetButton.setEnabled(false);
  }

  // 画面右側の、プレイヤー1人分の表示。
  private class PlayerCard extends JPanel {
    private JLabel nameLabel=new JLabel("",JLabel.LEFT);
    private JLabel moneyLabel=new JLabel("",JLabel.LEFT);
    private JLabel detailLabel=new JLabel("",JLabel.LEFT);

    PlayerCard() {
      setLayout(new BorderLayout(0,2));
      setBackground(Color.WHITE);
      setBorder(new LineBorder(LINE));
      nameLabel.setFont(new Font("SansSerif",Font.BOLD,14));
      moneyLabel.setFont(new Font("SansSerif",Font.BOLD,19));
      detailLabel.setFont(new Font("SansSerif",Font.PLAIN,11));
      JPanel inner=new JPanel(new BorderLayout(0,3));
      inner.setOpaque(false);
      inner.setBorder(new EmptyBorder(7,11,7,11));
      inner.add(nameLabel,BorderLayout.NORTH);
      inner.add(moneyLabel,BorderLayout.CENTER);
      inner.add(detailLabel,BorderLayout.SOUTH);
      add(inner,BorderLayout.CENTER);
    }

    void display(Player p,boolean active,int rank) {
      Color color=PLAYER_COLORS[p.id%PLAYER_COLORS.length];
      nameLabel.setForeground(color);
      nameLabel.setText((rank>0 ? rank+"位　" : "P"+(p.id+1)+"　")+p.name);
      moneyLabel.setText(String.format("%,d 円",p.money));
      detailLabel.setText("現在 " + p.position + "マス目　／　" + p.turns + "回行動");
      setBorder(new LineBorder(active ? color : LINE,active ? 3 : 1));
    }
  }

  // マスと駒を描く専用パネル。マスの計算・所持金の計算はしない。
  private class BoardPanel extends JPanel {
    BoardPanel() {
      setOpaque(false);
    }

    private Rectangle tile(int index,int cell,int x,int y) {
      int row,col;
      if(index<6) { row=0; col=index; }
      else if(index<10) { row=index-5; col=5; }
      else if(index<16) { row=5; col=15-index; }
      else { row=20-index; col=0; }
      return new Rectangle(x+col*cell+3,y+row*cell+3,cell-6,cell-6);
    }

    public void paintComponent(Graphics g) {
      super.paintComponent(g);
      Graphics2D q=(Graphics2D)g.create();
      q.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
      int cell=Math.max(1,Math.min((getWidth()-12)/6,(getHeight()-12)/6));
      int x=(getWidth()-cell*6)/2;
      int y=(getHeight()-cell*6)/2;

      // 20マスを周回する盤面を表示。
      for(int i=0;i<20;i++) {
        Rectangle r=tile(i,cell,x,y);
        Square square=null;
        if(state!=null && state.squares!=null && i<state.squares.size())
          square=state.squares.get(i);
        String kind=square==null ? (i==0 ? "START" : "NORMAL") : square.getKind();
        if("START".equals(kind)) q.setColor(new Color(195,231,226));
        else if("INCOME".equals(kind)) q.setColor(new Color(215,239,222));
        else if("EXPENSE".equals(kind)) q.setColor(new Color(251,225,227));
        else if("CHANCE".equals(kind)) q.setColor(new Color(253,237,187));
        else q.setColor(new Color(230,237,242));
        q.fillRoundRect(r.x,r.y,r.width,r.height,12,12);
        q.setColor(LINE);
        q.drawRoundRect(r.x,r.y,r.width,r.height,12,12);
        q.setFont(new Font("SansSerif",Font.PLAIN,10));
        q.setColor(TEXT);
        q.drawString(i==0 ? "START" : String.valueOf(i),r.x+6,r.y+14);
        String label=square==null ? "" : square.getName();
        if(label!=null) {
          q.setFont(new Font("SansSerif",Font.BOLD,12));
          while(label.length()>0 && q.getFontMetrics().stringWidth(label)>r.width-12)
            label=label.substring(0,label.length()-1);
          q.drawString(label,r.x+6,r.y+32);
        }

        // 同じマスに駒が重なっても、4人分を並べて表示する。
        if(state!=null && state.players!=null) {
          int d=Math.max(7,Math.min(15,(r.width-18)/4));
          for(Player p:state.players) {
            if(p.position!=i) continue;
            int px=r.x+6+p.id*(d+2);
            int py=r.y+r.height-d-6;
            q.setColor(PLAYER_COLORS[p.id%PLAYER_COLORS.length]);
            q.fillOval(px,py,d,d);
            q.setColor(Color.WHITE);
            q.drawOval(px,py,d,d);
          }
        }
      }
      paintCenter(q,x+cell+7,y+cell+7,cell*4-14,cell*4-14);
      q.dispose();
    }

    private void paintCenter(Graphics2D g,int x,int y,int w,int h) {
      g.setColor(Color.WHITE);
      g.fillRoundRect(x,y,w,h,18,18);
      g.setColor(LINE);
      g.drawRoundRect(x,y,w,h,18,18);
      g.setColor(TEXT);
      g.setFont(new Font("SansSerif",Font.BOLD,20));
      String title="おかねすごろく";
      g.drawString(title,x+(w-g.getFontMetrics().stringWidth(title))/2,y+37);
      if(state==null) {
        g.setFont(new Font("SansSerif",Font.PLAIN,14));
        g.drawString("ゲーム開始待ち",x+20,y+h/2);
        return;
      }

      if("FINISHED".equals(state.phase)) {
        g.setFont(new Font("SansSerif",Font.BOLD,22));
        String text="ゲーム終了！";
        g.drawString(text,x+(w-g.getFontMetrics().stringWidth(text))/2,y+h/2);
        return;
      }
      g.setFont(new Font("SansSerif",Font.PLAIN,14));
      String text="第"+state.round+"手番";
      if("PLAYING".equals(state.phase) && state.players!=null &&
         state.currentPlayer>=0 && state.currentPlayer<state.players.size())
        text=state.players.get(state.currentPlayer).name+"の番";
      g.drawString(text,x+(w-g.getFontMetrics().stringWidth(text))/2,y+77);

      if(state.lastDice>=1 && state.lastDice<=6) {
        Graphics2D dice=(Graphics2D)g.create();
        dice.translate(x+w/2-34,y+h/2-17);
        drawDice(dice,state.lastDice);
        dice.dispose();
      } else {
        g.setFont(new Font("SansSerif",Font.BOLD,22));
        g.drawString("サイコロを振ろう",x+Math.max(8,(w-g.getFontMetrics().stringWidth("サイコロを振ろう"))/2),y+h/2+20);
      }
      g.setFont(new Font("SansSerif",Font.PLAIN,12));
      String hint="周回しながらお金を増やそう";
      g.drawString(hint,x+Math.max(5,(w-g.getFontMetrics().stringWidth(hint))/2),y+h-22);
    }

    private void drawDice(Graphics2D g,int value) {
      g.setColor(new Color(238,243,248));
      g.fillRoundRect(0,0,68,68,12,12);
      g.setColor(LINE);
      g.drawRoundRect(0,0,68,68,12,12);
      boolean[][] dots=new boolean[3][3];
      if(value%2==1) dots[1][1]=true;
      if(value>=2) { dots[0][0]=true; dots[2][2]=true; }
      if(value>=4) { dots[0][2]=true; dots[2][0]=true; }
      if(value==6) { dots[1][0]=true; dots[1][2]=true; }
      g.setColor(new Color(23,118,108));
      for(int row=0;row<3;row++) {
        for(int col=0;col<3;col++) {
          if(dots[row][col]) g.fillOval(11+col*20,11+row*20,7,7);
        }
      }
    }
  }
}
