///[Error:var|7]
// Declaracion despues de un return: sentencia inalcanzable - ln: 7
class A1 {
    int m1()
    {
        return 1;
        var numero = 2;
    }
}

class Init{
    static void main()
    { }
}
