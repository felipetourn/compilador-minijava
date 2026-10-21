///[Error:Aplicador|16]
// Diamante con una lambda como unico argumento y destino var: la lambda no aporta informacion para inferir - ln: 16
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
        var ap = new Aplicador<>(x -> x);
    }
}

class Init{
    static void main()
    { }
}
