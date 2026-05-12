import java.sql.SQLOutput;
import java.util.Scanner;
public class Fibo {
    public static void main(String[]args){

//        Scanner in = new Scanner(System.in);
//        int n = in.nextInt();
//        int a = 0;
//        int b = 1;
//        int count = 2;
//
//        while (count<=n){
//            int temp = b;
//            b = b + a;
//            a=temp;
//            count++;
//        }
//        System.out.println(b);
//        int n = 341555352;
//        int count = 0;
//        while ( n > 0){
//            int rem = n % 10;
//            if (rem == 5){
//                count++;
//            }
//            n=n/10;
//        }
//        System.out.println(""+count);
        int num = 123456;
        int ans = 0;
        while (num > 0){
            int rem = num%10;
            num/=10;
            ans = ans*10+rem;
        }

        System.out.println(ans);

    }

}
