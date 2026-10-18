///[Error:=|10]
// Lambda con cantidad de parametros incorrecta asignada a un elemento de un arreglo - ln: 10
interface Op1 {
    int apply(int x);
}

class A1 {
    void m1(Op1[] fs)
    {
        fs[0] = (a, b) -> a;
    }
}

class Init{
    static void main()
    { }
}
