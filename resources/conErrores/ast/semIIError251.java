///[Error:a|4]
// Inicializacion de atributo con una llamada void - ln: 4
class A1 {
    int a = m();

    void m() { }
}

class Init{
    static void main()
    { }
}
