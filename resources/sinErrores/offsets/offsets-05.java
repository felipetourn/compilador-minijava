///Object.toString/0=0&Object#=1&Aa.toString/0=0&Aa.m1/0=1&Aa.m2/1=2&Aa#=3&Bb.toString/0=0&Bb.m1/0=1&Bb.m2/1=2&Bb.m3/0=3&Bb#=4
// Metodos en la VT: toString en 0, metodos nuevos en orden de declaracion y redefinicion con el offset del padre
class Aa {
    void m1()
    { }

    void m2(int x)
    { }
}

class Bb extends Aa {
    void m3()
    { }

    void m1()
    { }
}

class Init{
    static void main()
    { }
}
