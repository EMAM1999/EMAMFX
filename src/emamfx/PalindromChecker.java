/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package emamfx;

import java.math.BigInteger;

/**

 @author MOHAMMED
 */
public class PalindromChecker {

       public static void main(String[] args) {
              // check how many iterations are needed to reach a palindrome
              for ( BigInteger i = BigInteger.ZERO ; !i.equals(new BigInteger("10000000")) ; i = i.add(BigInteger.ONE) ) {
                     System.out.print(i);
                     System.out.print("  =>  ");
                     System.out.println(check(i));
              }
              System.out.println(check(new BigInteger("196")));
       }


       public static BigInteger check(BigInteger num) {
              return check(num , BigInteger.ZERO);
       }


       public static BigInteger check(BigInteger num , BigInteger currentTimes) {
              if ( isPalindrome(num) ) {
                     return currentTimes;
              }
              System.out.println(num + " => " + currentTimes);

              return check(
                      num.add(reverse(num)) ,
                      currentTimes.add(BigInteger.ONE)
              );
       }


       public static BigInteger reverse(BigInteger num) {
              String reversed = new StringBuilder(num.toString())
                      .reverse()
                      .toString();

              return new BigInteger(reversed);
       }


       public static boolean isPalindrome(BigInteger num) {
              String s = num.toString();
              return s.equals(new StringBuilder(s).reverse().toString());
       }

}
