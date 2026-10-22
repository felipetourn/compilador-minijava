///[Error:Caja|15]
// El diamante no puede inferir un parametro de tipo desde un argumento primitivo - ln: 15
class Caja<T> {
    T dato;

    Caja(T x)
    {
        dato = x;
    }
}

class A1 {
    void m1()
    {
        var c = new Caja<>(1.5f);
    }
}

class Init{
    static void main()
    { }
}
