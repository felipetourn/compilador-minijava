///8801&8802&8803&8804&8805&8806&8807&exitosamente
// Ejecucion de minilambdas con metodos genericos: lambda como argumento con el tipo dado por otro argumento y por el destino, metodo generico que devuelve una lambda, llamada generica inferida y explicita dentro del cuerpo, lambda en la inicializacion de un atributo y lambda void
interface Funcion<T> {
    T aplicar(T x);
}

interface Proveedor<T> {
    T dar();
}

interface Accion {
    void ejecutar(int x);
}

class Num {
    int v;

    Num(int x)
    {
        v = x;
    }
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
}

class Bb {
    Funcion<Num> doble = x -> new Num(x.v * 2);
}

class Init{
    static void main()
    {
        debugPrint(Aa.usar(x -> new Num(x.v + 1), new Num(8800)).v);
        Num n = Aa.obtener(() -> new Num(8802));
        debugPrint(n.v);
        Funcion<Num> f = Aa.identidad();
        debugPrint(f.aplicar(new Num(8803)).v);
        Funcion<Num> g = x -> Aa.est(x);
        debugPrint(g.aplicar(new Num(8804)).v);
        Funcion<Num> h = x -> Aa.<Num>est(x);
        debugPrint(h.aplicar(new Num(8805)).v);
        debugPrint(new Bb().doble.aplicar(new Num(4403)).v);
        Accion a = x -> System.printIln(x + 8000);
        a.ejecutar(807);
    }
}
