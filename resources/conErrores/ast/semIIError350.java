///[Error:=|7]
// Sentencia despues de un for sin condicion: inalcanzable - ln: 7
class A1 {
    void m1(int x)
    {
        for (;;) { }
        x = 1;
    }
}

class Init{
    static void main()
    { }
}
