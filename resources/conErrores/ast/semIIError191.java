///[Error:f|10]
// Lambda con cantidad de parametros incorrecta para una interfaz generica instanciada - ln: 10
interface Fun<T> {
    T apply(T x);
}

class A1 {
    void m1()
    {
        Fun<String> f = (a, b) -> a;
    }
}

class Init{
    static void main()
    { }
}
