///[Error:f|10]
// Ternario anidado con una lambda de cantidad de parametros incorrecta en la rama interna - ln: 10
interface Op1 {
    int apply(int x);
}

class A1 {
    void m1(boolean c)
    {
        Op1 f = c ? null : c ? () -> 1 : null;
    }
}

class Init{
    static void main()
    { }
}
