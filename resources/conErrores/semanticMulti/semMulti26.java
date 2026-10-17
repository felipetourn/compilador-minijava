///[Error:=|6][Error:&&|7]
// Un error en una expresion parentizada no impide chequear la sentencia siguiente
class A1 {
    void m1(int x)
    {
        (x) = 3;
        var y = ((1 + 2)) && true;
    }
}

class Init{
    static void main()
    { }
}
