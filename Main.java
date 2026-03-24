public class Main {

    public int gcd(int a, int b) {
        if (b == 0) return Math.abs(a);
        return gcd(b, a % b);
        // i love y
    }

    public static void main(String[] args) {
        Main g=new Main();

        System.out.println(g.gcd(0, 5));
        System.out.println(g.gcd(2, 5));
        System.out.println(g.gcd(7, 10));
        System.out.println(g.gcd(100, 20));
    }
}

