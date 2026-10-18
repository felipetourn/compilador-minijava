// Lambdas: interfaz con toString redeclarado sigue siendo funcional, asignacion a elemento de arreglo, argumento de constructor generico, interfaz generica con la variable de tipo de la clase y lambdas en la inicializacion y actualizacion de un for clasico
interface Op1 {
    int apply(int x);
}

interface Fun<T> {
    T apply(T x);
}

interface ConTexto {
    int f(int x);
    String toString();
}

class Caja<T> {
    Fun<T> g;

    Caja(Fun<T> f)
    {
        g = f;
    }

    T usar(T v)
    {
        Fun<T> id = x -> x;
        return id.apply(g.apply(v));
    }
}

class A1 {
    void m1(Op1[] fs)
    {
        ConTexto c = x -> x + 1;
        String t = c.toString();
        fs[0] = x -> x * 2;
        Caja<String> caja = new Caja<String>(s -> s);
        String r = caja.usar("hola");
        for (Op1 f = x -> x; f.apply(0) < 3; f = y -> y + 1) { }
    }
}

class Init{
    static void main()
    { }
}
