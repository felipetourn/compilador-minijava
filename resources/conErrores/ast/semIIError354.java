///[Error:++|8]
// Sentencia despues de un if/else donde ambas ramas retornan: inalcanzable - ln: 8
class A1 {
    int m1(boolean b, int x)
    {
        if (b) return 1;
        else return 2;
        x++;
    }
}

class Init{
    static void main()
    { }
}
