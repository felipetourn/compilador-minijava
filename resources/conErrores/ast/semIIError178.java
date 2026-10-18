///[Error:g|10]
// Lambda con tipo destino una interfaz cuyo unico metodo es generico - ln: 10
interface Generica {
    <T> T id(T x);
}

class A1 {
    void m1()
    {
        Generica g = x -> x;
    }
}

class Init{
    static void main()
    { }
}
