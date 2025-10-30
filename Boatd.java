import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.Iterator;
//import java.util.List;
import java.util.Random;
import java.util.Scanner;

class App {
    public static void main(String[] args) {

    //フィールド
        int color=1;
        boolean RunGame = true;
        boolean MoveError = false;
        int tesu=0;
        int count;

    //インスタンス化
        Board board = new Board();
        Scanner scan = new Scanner(System.in);
        //Ai ai = new Ai();

    //メソッドの実行
        board.print();
        System.out.println("==========================================================================");
        
        while(RunGame){
            board.check();
            if(color==1){
            do{
                System.out.println("石を打ちたい座標を入力してください");
                System.out.print("X = ");
                int xin = scan.nextInt();
                System.out.print("Y = ");
                int yin = scan.nextInt();
    
                if(xin>8||yin>8){
                    System.out.println("Error:盤面外です\n");
                    board.print();
                }else{
                    MoveError = !board.detect(xin,yin,color);
                    if(board.detect(xin,yin,color)){
                        board.move(xin,yin,color);
                        board.print();
                    }else{
                        System.out.println("Error:相手の石を挟んでいません\n");
                        board.print();      
                    }
                }
            }while(MoveError);
            //System.out.println("while for put is out");
            }

            if(color==-1){ 
                count = board.random(-1);         
                board.move(board.random2(-1,count,0),board.random2(-1,count,1),-1);
                board.print();
            }

            System.out.println("==========================================================================");

            color = -color;
            tesu = tesu + 1;
            if(tesu>59){
                RunGame = false;
            }
        }

    }
    
}

class Board {
    /*ルール
      黒石＝ 1
      白石＝-1
      無し＝ 0
    */

    //フィールド
        public int[][] board = new int[10][10];
        private int X;
        private int Y;
        private int kai=0;
        private int sumkai=0;

        int x,y,color;
        int number;
    
        int i,j;
        int count=0;
        public int[][] trace = new int[10][10];
        ArrayList<Integer[]> blist = new ArrayList<Integer[]>();
        ArrayList<Integer[]> wlist = new ArrayList<Integer[]>();
        boolean MoveError = false;
    
        //検討盤面
        public int[][] next = new int[10][10];
    
        //テーブル関数
        public int[][] table = new int[8][8];
        
        //ランダム
        Random rand = new Random();
        public int xb,yb;
        public int xw,yw;
        public int po;
        int co;

    //コンストラクタ（初期値）
    Board(){
        //０にリセット
        for(int i=1 ; i<9 ; i++){
            for(int j=1; j<9 ; j++ ){
                board[i][j]=0;
            }
        }

        //初期配置
        board[4][4] = -1;
        board[4][5] =  1;
        board[5][4] =  1;
        board[5][5] = -1;

        //壁判定設置
        for(int i=0 ; i<10 ; i++){
            for(int j=0; j<10 ; j++ ){
            if(i==0){
               board[i][j]= 2; 
            }
            if(i==1){
                board[i][0]= 2;
                board[i][9]= 2; 
             }
            if(i==2){
                board[i][0]= 2;
                board[i][9]= 2; 
             }
            if(i==3){
                board[i][0]= 2;
                board[i][9]= 2; 
             }
            if(i==4){
                board[i][0]= 2;
                board[i][9]= 2; 
             }
            if(i==5){
                board[i][0]= 2;
                board[i][9]= 2; 
             }
            if(i==6){
                board[i][0]= 2;
                board[i][9]= 2; 
             }
            if(i==7){
                board[i][0]= 2;
                board[i][9]= 2; 
             }
            if(i==8){
                board[i][0]= 2;
                board[i][9]= 2;
             } 
            if(i==9){
                board[i][j]= 2; 
             }
            }
        }

                // テーブル　参考図
        //　　 Ａ Ｂ Ｃ Ｄ　 Ｅ Ｆ Ｇ Ｈ 　//
        //　１|co|Ｃ|a2|b3　b3|a2|Ｃ|co|　//
        //　２|Ｃ|Ｘ|o1|o2　o2|o1|Ｘ|Ｃ|　//
        //　３|a2|o1|a1|b2　b2|a1|o1|a2|　//
        //　４|b3|o2|b2|b1　b1|b2|o2|b3|　//

        //　５|b3|o2|a1|b1　b1|b2|o2|b3|　//
        //　６|a2|o1|a1|b2　b2|a1|o1|a2|　//
        //　７|Ｃ|Ｘ|o1|o2　o2|o1|Ｘ|Ｃ|　//
        //　８|co|Ｃ|a2|b3　b3|a2|Ｃ|co|　//

        //各マスの重み、設定
        int corner =  100;
        int c     =    30;
        int a1     =   50;
        int a2     =   50;
        int b1     =   50;
        int b2     =   50;
        int b3     =   50;
        int o1     =   45;
        int o2     =   45;
        int px     =  -25;
        
        table[0][0] = corner;
        table[1][0] = c;
        table[0][1] = c;
        table[1][1] = px;
        table[2][2] = a1;
        table[3][0] = a2;
        table[0][3] = a2;
        table[3][3] = b1;
        table[3][2] = b2;
        table[2][3] = b2;
        table[4][0] = b3;
        table[0][4] = b3;
        table[3][1] = o1;
        table[1][3] = o1;
        table[4][1] = o2;

        for(int i=0 ; i<3 ; i++){
            for(int j=0; j<5 ; j++ ){
                for(int k=0; k<5 ; k++ ){
                    if(i==0){
                        table[7-j][k] = table[j][k];
                    }
                    if(i==1){
                        table[7-j][7-k] = table[j][k];
                     }
                    if(i==2){
                        table[j][7-k] = table[j][k];
                     }
                }
            }
        }
        //end

    }
    
    //メソッド
    //盤面表示（数字のみ）
    public void pri(){
    for(int i=0 ; i<10 ; i++){
        System.out.print("\n");
        for(int j=0; j<10 ; j++ ){
            if(board[i][j]!=-1){
                System.out.print(" ");
                }
            System.out.print(board[i][j]);      
            }
        }
        System.out.print("\n");
    }

    //盤面表示（ヴィジュアル表示）
    public void print(){
        //盤面情報　（2D座標）   
        int line = 0;
        System.out.println("　 Ａ Ｂ Ｃ Ｄ Ｅ Ｆ Ｇ Ｈ 　");

        for(int i=1 ; i<9 ; i++){ 
            if(line>0){
                System.out.printf("|");
                System.out.printf("\n");
            }
            line = line + 1;
            if(line==1){
                System.out.printf("１");
            }
            if(line==2){
                System.out.printf("２");
            }
            if(line==3){
                System.out.printf("３");
            }
            if(line==4){
                System.out.printf("４");
            }
            if(line==5){
                System.out.printf("５");
                }
            if(line==6){
                System.out.printf("６");
            }
            if(line==7){
                System.out.printf("７");
            }
            if(line==8){
                System.out.printf("８");
            }
            for(int j=1; j<9 ; j++ ){
                if(board[i][j]==0){
                 System.out.printf("|　");      //空白
                }
                if(board[i][j]==1){
                  System.out.printf("|◯ ");    //黒石
                }
                if(board[i][j]==-1){
                    System.out.printf("|★ ");  //白石
                }
                if(i==8 && j==8){
                    System.out.printf("|");
                }
            }
        }
        System.out.printf("\n\n");

    }

    //ひっくり返り判定
    public void move(int x, int y, int c) {
    if(board[y][x]==0){
        for(int i = 1 ; i < 9 ; i++ ){
            kai = 0;
            X = x;
            Y = y;
            do{
                if(i==1){
                    Y = Y-1;
                    //System.out.printf("(Y,X)=(%d,%d))\n",Y,X);
                    }
                if(i==2){
                    Y = Y-1;
                    X = X+1;
                    }
                if(i==3){
                    X = X+1;
                    }
                if(i==4){
                    Y = Y+1;
                    X = X+1;
                    }
                if(i==5){
                    Y = Y+1;
                    }
                if(i==6){
                    Y = Y+1;
                    X = X-1;
                    }
                if(i==7){
                    X = X-1;
                    }
                if(i==8){
                    Y = Y-1;
                    X = X-1;
                    }
                //System.out.printf("%d方向の移動をしました。（%d回目）\n",i,num);
                //System.out.printf("board[Y][X]=%d\n",board[Y][X]);
                if(board[Y][X]==2||board[Y][X]==0){
                    kai = 0;
                }else{
                    kai = kai + 1;
                }
            }while(board[Y][X]==-c);

            //System.out.printf("Board=%dでwhileを抜けました\n",board[Y][X]);
            //System.out.printf("whileループ：%d回\n",num);
            //System.out.printf("kai=%d\n",kai);
            if(board[Y][X]==c&&kai-1>0){
                //System.out.printf("判定入り\n");
                X = x;
                Y = y;
                sumkai = sumkai + kai-1;

                    for(int l = 0; l < kai-1 ; l++ ){
                        if(i==1){
                        Y = Y-1;
                        //System.out.printf("(Y,X)=(%d,%d))\n",Y,X);
                        }
                        if(i==2){
                        Y = Y-1;
                        X = X+1;
                        }
                        if(i==3){
                        X = X+1;
                        }
                        if(i==4){
                        Y = Y+1;
                        X = X+1;
                        }
                        if(i==5){
                        Y = Y+1;
                        }
                        if(i==6){
                        Y = Y+1;
                        X = X-1;
                        }
                        if(i==7){
                        X = X-1;
                        }
                        if(i==8){
                        Y = Y-1;
                        X = X-1;
                        }
                        this.board[Y][X]= - board[Y][X];//反転
                    }
            }else{
                kai = 0;
                //System.out.printf("判定漏れ\n"); 
            }
            //System.out.printf("END i=%d\n\n",i);
        }

        if(sumkai>0){
            this.board[y][x] = c;
        }else{
            System.out.println("Error:相手の石を挟んでいません");
        }
    }else{
        System.out.printf("Error:(%d,%d)には、既に石が置いてあります\n",x,y);
    }
    }

    // ”着手可能なのか”判定 
        public boolean detect(int x, int y, int c) {
            sumkai = 0;  
        if(x>8||y>8){
            return  false;
        }

        if(x>8||y>8){
            return  false;
        }

        for(int i = 1 ; i < 9 ; i++ ){
            kai = 0;
            X = x;
            Y = y;
            do{
                if(i==1){
                    Y = Y-1;
                    }
                if(i==2){
                    Y = Y-1;
                    X = X+1;
                    }
                if(i==3){
                    X = X+1;
                    }
                if(i==4){
                    Y = Y+1;
                    X = X+1;
                    }
                if(i==5){
                    Y = Y+1;
                    }
                if(i==6){
                    Y = Y+1;
                    X = X-1;
                    }
                if(i==7){
                    X = X-1;
                    }
                if(i==8){
                    Y = Y-1;
                    X = X-1;
                    }
                if(board[Y][X]==2||board[Y][X]==0){
                    kai = 0;
                    break;
                }

                kai = kai + 1;
            }while(board[Y][X]==-c);

            if(board[Y][X]==c){
                X = x;
                Y = y;
                sumkai = sumkai + kai-1;        
            }
            kai = 0;
        }

            if(sumkai>0){
                return true;
                
            }else{
                return  false;
            } 

        }

        public void check(){

            //石のないところを確認
                for(i=1;i<9;i++){
                    for(j=1;j<9;j++){
                        if(board[i][j]==0){
                            trace[i][j] = 2;
                        }else{
                            trace[i][j] = 0;
                        }
                    }
                }
        
                
                    // for(int i=1 ; i<9 ; i++){
                    //     System.out.print("\n");
                    //     for(int j=1; j<9 ; j++ ){
                    //         System.out.print(" ");
                    //         System.out.print(trace[i][j]);      
                    //         }
                    //     }
                    //     System.out.print("\n\n");
                
        
            //白黒それぞれの置けるマスをリスト化
        
            blist.clear();
            wlist.clear();       
                        
                for(i=1;i<9;i++){
                    for(j=1;j<9;j++){
                        if(trace[i][j]==2){
                            Integer[][] point = {{i,j}};
                            if(this.detect(i,j,1)&&!blist.contains(point[0])){
                                blist.add(point[0]);
                            }else{
                                //System.out.println("Error:相手の石を挟んでいません\n");    
                            }
        
                            if(this.detect(i,j,-1)&&!wlist.contains(point[0])){
                                wlist.add(point[0]);                    
                            }else{
                                //System.out.println("Error:相手の石を挟んでいません\n");    
                            }
        
                        }
        
                    }
                }
        
                System.out.print("Black\n");
                while(count<blist.size()){
                    System.out.printf("(%d,%d)",blist.get(count)[0],blist.get(count)[1]);
                    System.out.print("  ");        
                    count = count +1;
                }
                    System.out.print("\n\n");
                    count = 0;
                System.out.print("White\n");
                while(count<wlist.size()){
                    System.out.printf("(%d,%d)",wlist.get(count)[0],wlist.get(count)[1]);
                    System.out.print("  ");        
                    count = count +1;
                }
                    System.out.print("\n\n");
                    count = 0;
        
                while(count<blist.size()){
                    if(!this.detect(blist.get(count)[0],blist.get(count)[1],1)){
                      blist.remove(count);
                    }
                    count = count +1;
                }
                count = 0;
                while(count<wlist.size()){
                    if(!this.detect(wlist.get(count)[0],wlist.get(count)[1],1)){
                      wlist.remove(count);
                    }
                    count = count +1;
                }
                count = 0;
            }
        
            // public void evaruate(Color){
            // }
            
        
        
            public int random(int color){
                if(color==1){
                    int count = rand.nextInt(blist.size());
                    return count;
                }else if(color==-1){
                    int count = rand.nextInt(wlist.size());
                    return count;
                }else{
                    return -1;
                }
            }
        
            public int random2(int color,int co,int num){
                if(color==1){
                    if(num==0){
                        po = blist.get(co)[0];
                    }if(num==1){
                        po = blist.get(co)[1];
                    }
        
                }else if(color==-1){
                    if(num==0){
                        po = wlist.get(co)[0];
                    }else if(num==1){
                        po = wlist.get(co)[1];
                    }
                }
                //System.out.println(po);
                return po;
            }

    //メソッド一覧
    //テーブル関数
    public int[] table(){
        int[] score = new int[2];
        int blackscore=0;
        int whitescore=0;
        
        for(i=1;i<9;i++){
            for(j=1;j<9;j++){
                if(trace[j][i]==0){
                    if(board[j][i]==1){
                        blackscore = table[j][i];
                    }
                    if(board[j][i]==-1){
                        whitescore = table[j][i];
                        }
                }
            }
        }
        score[0]=blackscore;
        score[1]=whitescore;

        return score;
    }

}



// class App{
//     public static void main(String[] args) {
//         //サブクラスをインスタンス化
//         Board board = new Board();
//     }
// }

// public class Ai extends Board {

//     //String str = String.valueOf(12345);

//     Ai() {




//     }



//     //            System.out.printf("(%d,%d)",wlist.get(count)[0],wlist.get(count)[1]);
//     //            System.out.printf("(%d,%d)",blist.get(count)[0],blist.get(count)[1]);
//     // public void ex(int color){
//     //     super.move(3,4,color);
//     // }
    
//     // public void minkax(int c){
//     //     if(color==1){
//     //         int num = rand.nextInt(blist.size());
//     //         super.move(blist.get(num)[0],blist.get(num)[1],c);
//     //     }
//     //     if(color==-1){
//     //         int num = rand.nextInt(wlist.size());
//     //         super.move(wlist.get(num)[0],wlist.get(num)[1],c);
//     //     }
//     // }

//     //List<Integer>  = new ArrayList<Integer>();



//     //探査メソッド
//     //minmax法
//     // public map minmax(){

//     //     score[0]=blackscore;
//     //     score[1]=whitescore;

//     //     return score;
//     // }
    
//     }

//     // public void (int c){

//     // }

//     // public void (int c){

//     // }

//     // public void (int c){

//     // }

// // //フィールド
// // public int[][] putstatus = new int[10][10];
// // public int Xs,Ys,Color;
// // //初期値
// //     for(int i=1 ; i<9 ; i++){
// //         for(int j=1; j<9 ; j++ ){
// //             putstatus[i][j]=0;
// //         }
// //     }
// // //メソッド
// //     public void putdetail(){
// //     board.detect(Xs,Ys,Color);
// // }
