import java.util.Scanner;

public class loops {
    public static void main(String[] args) {
//        //boolean
//        int sal = 5000;
//        if (sal>10000){
//            sal = sal + 200;
//
//        }else {
//            sal = sal + 100;
//        }
//        System.out.println(sal);
//
//    }
//        Scanner input = new Scanner(System.in);
//        int n = input.nextInt();
//        for (int i = 0; i <= n; i++) {
//
//
//
//            System.out.println(i+"");
//        }
//          int num = 10;
//         while (num <= 20) {
//              System.out.println(num);
//             num += 3;
//         }
        Scanner in = new Scanner(System.in);
        int a = in.nextInt();
        int b = in.nextInt();
        int c = in.nextInt();

        int max = a;
        if (b>max) {
            max = b;
        }
        if (c>max){
            max=c;
        }
        System.out.println(max);


    }
}
