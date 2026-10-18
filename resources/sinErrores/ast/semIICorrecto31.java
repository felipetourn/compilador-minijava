// Lambdas con interfaces genericas instanciadas y sin argumento, metodo heredado, interfaz que extiende una generica instanciada, parametro con el nombre de un atributo y lambda que devuelve otra lambda
interface Op1 {
    int apply(int x);
}

interface Fun<T> {
    T apply(T x);
}

interface Base {
    int m(int x);
}

interface Hija extends Base {
}

interface Texto extends Fun<String> {
}

interface Curry {
    Op1 apply(int x);
}

class A1 {
    int x;

    void m1()
    {
        Fun<String> f = s -> s;
        Fun<A1> g = a -> a;
        Fun raw = o -> o;
        Hija h = n -> n;
        Texto t = s -> s.toString();
        Op1 sombra = x -> x;
        Curry c = a -> b -> b;
        String r = f.apply("hola");
        int v = c.apply(1).apply(2);
    }
}

class Init{
    static void main()
    { }
}
