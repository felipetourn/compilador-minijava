///[Error:=|9]
// Sentencia despues de un return en un constructor: inalcanzable - ln: 9
class A1 {
    int x;

    A1()
    {
        return;
        x = 1;
    }
}

class Init{
    static void main()
    { }
}
