///[Error:b|4]
// Inicializacion de atributo que usa un atributo declarado despues - ln: 4
class A1 {
    int a = b;
    int b = 1;
}

class Init{
    static void main()
    { }
}
