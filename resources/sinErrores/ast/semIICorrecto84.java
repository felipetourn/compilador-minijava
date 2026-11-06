// Minilambdas con metodos genericos: lambda como argumento cuando otro argumento da el tipo, lambda como unico argumento con el tipo dado por el destino, metodo generico que devuelve una lambda, llamada generica (inferida y explicita) dentro del cuerpo, y lambda dentro del cuerpo de un metodo generico con su parametro de tipo
interface Funcion<T> {
    T aplicar(T x);
}

interface Proveedor<T> {
    T dar();
}

interface Op {
    int aplicar(int x);
}

interface Accion {
    void ejecutar(int x);
}

class Aa {
    static <T> T usar(Funcion<T> f, T x)
    {
        return f.aplicar(x);
    }

    static <T> T obtener(Proveedor<T> p)
    {
        return p.dar();
    }

    static <T> Funcion<T> identidad()
    {
        return x -> x;
    }

    static <T> T est(T x)
    {
        return x;
    }

    <T> T aplicarDos(Funcion<T> f, T x)
    {
        Funcion<T> g = y -> y;
        return f.aplicar(g.aplicar(x));
    }
}

class Init{
    static void main()
    {
        String a = Aa.usar(x -> x, "a");
        String b = Aa.obtener(() -> "b");
        Funcion<String> c = Aa.identidad();
        Funcion<String> d = x -> Aa.est(x);
        Funcion<String> e = x -> Aa.<String>est(x);
        String f = Aa.<String>usar(x -> x, "f");
        String g = new Aa().aplicarDos(x -> x, "g");
    }
}
