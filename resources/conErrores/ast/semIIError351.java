///[Error:m1|7]
// Condicion constante con operadores y parentesis (1 < 2 && !false): la sentencia siguiente es inalcanzable - ln: 7
class A1 {
    void m1()
    {
        while ((1 < 2) && !false) { }
        m1();
    }
}

class Init{
    static void main()
    { }
}
