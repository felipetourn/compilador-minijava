///[Error:->|17]
// Llamada encadenada a metodo generico con una lambda: el parametro de tipo se infiere String y el cuerpo no conforma - ln: 17
interface Funcion<T> {
    T aplicar(T x);
}

class Caja<T> {
    <U> Caja<U> mapear(Funcion<U> f, U inicial)
    {
        return new Caja<>();
    }
}

class B1 {
    void m1(Caja<String> c)
    {
        Caja<String> d = c.mapear(y -> 5, "e");
    }
}

class Init{
    static void main()
    { }
}
