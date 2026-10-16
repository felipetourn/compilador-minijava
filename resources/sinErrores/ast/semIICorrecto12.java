// Operadores unarios, binarios y postfijos bien tipados; los binarios asocian a izquierda y sin precedencia
class A1 {
    int n;

    void m1(int a, boolean b, char c, A1 o, B2 s)
    {
        var x = a + n * 2 - a / 3 % 4;
        var y = -a + +1;
        var z = a < n;
        var z2 = !b && b || b;
        var z3 = a < n == true;
        var z4 = a >= 3;
        var z5 = n <= a;
        var z6 = a > 0;
        var w = a == n;
        var v = c == 'q';
        var u = b != false;
        var r = o == s;
        var t = o != null;
        var q = null == o;
        var p = a++ + 10;
        var k = n--;
        n = a * 2;
        if (a < n) ;
        while (b || false) ;
    }
}

class B2 extends A1 {
}

class Init{
    static void main()
    { }
}
