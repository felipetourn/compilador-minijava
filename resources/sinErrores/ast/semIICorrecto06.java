// Locales dentro de bloques en if, else y while, y ramas sin bloque que no declaran
class A1 {
    void m1(int p)
    {
        if (true) { int x; } else { int x; }
        while (p > 0) { var y = 1; }
        if (true) return;
        else if (false) ;
        else { A1 a; }
    }
}

class Init{
    static void main()
    { }
}
