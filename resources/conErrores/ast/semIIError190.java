///[Error:usar|12]
// Lambda con cantidad de parametros incorrecta como argumento de un metodo encadenado - ln: 12
interface Op1 {
    int apply(int x);
}

class A1 {
    void usar(Op1 f) { }

    void m1(A1 otro)
    {
        otro.usar(() -> 1);
    }
}

class Init{
    static void main()
    { }
}
