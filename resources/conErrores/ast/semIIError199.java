///[Error:m2|10]
// El parametro de la lambda para una interfaz generica sin argumento es Object - ln: 10
interface Fun<T> {
    T apply(T x);
}

class A1 {
    void m1()
    {
        Fun raw = o -> o.m2();
    }

    void m2() { }
}

class Init{
    static void main()
    { }
}
