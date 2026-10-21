///[Error:-|10]
// El parametro de la lambda toma el tipo de la interfaz instanciada (String) y no se puede restar - ln: 10
interface Fun<T> {
    T apply(T x);
}

class A1 {
    void m1()
    {
        Fun<String> f = s -> s - 1;
    }
}

class Init{
    static void main()
    { }
}
