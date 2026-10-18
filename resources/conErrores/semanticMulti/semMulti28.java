///[Error:a|6][Error:=|7][Error:z|8][Error:=|9][Error:printI|10]
// Errores dentro de cuerpos anidados (then, else, while, for) y en la sentencia siguiente
class A1 {
    void m1(boolean c)
    {
        if (c) { int a = true; }
        else { c = 1; }
        while (c) z = 1;
        for (int i = 0; i < 3; i++) { i = false; }
        System.printI(true);
    }
}

class Init{
    static void main()
    { }
}
