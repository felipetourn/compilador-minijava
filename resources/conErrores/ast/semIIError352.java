///[Error:=|9]
// Sentencia despues de un bloque que siempre retorna: inalcanzable - ln: 9
class A1 {
    int m1(int x)
    {
        {
            return 1;
        }
        x = 2;
    }
}

class Init{
    static void main()
    { }
}
