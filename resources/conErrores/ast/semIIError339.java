///[Error:aplicar|16]
// Llamada a metodo generico con una lambda como unico argumento: la lambda no aporta informacion para inferir - ln: 16
interface Funcion<T> {
    T aplicar(T x);
}

class Util {
    static <U> void aplicar(Funcion<U> f)
    {
    }
}

class A1 {
    void m1()
    {
        Util.aplicar(x -> x);
    }
}

class Init{
    static void main()
    { }
}
