///[Error:}|7]
// Metodo no void que no retorna y solo tiene un while que puede terminar: la division por cero no es constante - ln: 7
class A1 {
    int m1()
    {
        while (1 / 0 == 0) { }
    }
}

class Init{
    static void main()
    { }
}
