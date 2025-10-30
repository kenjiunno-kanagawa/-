import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.Iterator;
//import java.util.List;
import java.util.Random;

// class App{
//     public static void main(String[] args) {
//         //サブクラスをインスタンス化
//         Board board = new Board();
//     }
// }

public class Ai extends Board {
    int x,y,color;
    int X,Y,Color;
    int number;

    int kai=0;
    int sumkai=0;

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
    //String str = String.valueOf(12345);

    Ai() {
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
                    if(super.detect(i,j,1)&&!blist.contains(point[0])){
                        blist.add(point[0]);
                    }else{
                        //System.out.println("Error:相手の石を挟んでいません\n");    
                    }

                    if(super.detect(i,j,-1)&&!wlist.contains(point[0])){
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
            if(!super.detect(blist.get(count)[0],blist.get(count)[1],1)){
              blist.remove(count);
            }
            count = count +1;
        }
        count = 0;
        while(count<wlist.size()){
            if(!super.detect(wlist.get(count)[0],wlist.get(count)[1],1)){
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

    //            System.out.printf("(%d,%d)",wlist.get(count)[0],wlist.get(count)[1]);
    //            System.out.printf("(%d,%d)",blist.get(count)[0],blist.get(count)[1]);
    // public void ex(int color){
    //     super.move(3,4,color);
    // }
    
    // public void minkax(int c){
    //     if(color==1){
    //         int num = rand.nextInt(blist.size());
    //         super.move(blist.get(num)[0],blist.get(num)[1],c);
    //     }
    //     if(color==-1){
    //         int num = rand.nextInt(wlist.size());
    //         super.move(wlist.get(num)[0],wlist.get(num)[1],c);
    //     }
    // }

    //List<Integer>  = new ArrayList<Integer>();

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

    //探査メソッド
    //minmax法
    // public map minmax(){

    //     score[0]=blackscore;
    //     score[1]=whitescore;

    //     return score;
    // }
    
    }

    // public void (int c){

    // }

    // public void (int c){

    // }

    // public void (int c){

    // }

// //フィールド
// public int[][] putstatus = new int[10][10];
// public int Xs,Ys,Color;
// //初期値
//     for(int i=1 ; i<9 ; i++){
//         for(int j=1; j<9 ; j++ ){
//             putstatus[i][j]=0;
//         }
//     }
// //メソッド
//     public void putdetail(){
//     board.detect(Xs,Ys,Color);
// }
