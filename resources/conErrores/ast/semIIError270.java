///[Error:Caja|12]
// Diamante anidado: el destino del interno sale del parametro del externo y falla su argumento - ln: 12
class Caja<T> {
    Caja(T x)
    {
    }
}

class A1 {
    void m1()
    {
        Caja<Caja<String>> c = new Caja<>(new Caja<>(5));
    }
}

class Init{
    static void main()
    { }
}
