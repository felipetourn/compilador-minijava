///[Error:b|4]
// Inicializacion de atributo que pasa como argumento un atributo declarado despues - ln: 4
class A1 {
    int a = m(b);
    int b = 2;

    int m(int n)
    {
        return n;
    }
}

class Init{
    static void main()
    { }
}
