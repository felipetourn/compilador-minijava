///[Error:->|16]
// Diamante con una lambda como argumento: el destino fija el parametro de tipo y el cuerpo no conforma - ln: 16
interface Funcion<T> {
    T aplicar(T x);
}

class Aplicador<T> {
    Aplicador(Funcion<T> f)
    {
    }
}

class A1 {
    void m1()
    {
        Aplicador<String> a = new Aplicador<>(x -> 5);
    }
}

class Init{
    static void main()
    { }
}
