// Argumentos de tipo explicitos que dan el tipo destino a una lambda: con inferencia el argumento lambda no aporta, con explicitos queda determinado
interface Funcion<T> {
    T aplicar(T x);
}

class Aa {
    <U> U usar(Funcion<U> f, U x)
    {
        return f.aplicar(x);
    }
}

class Init{
    static void main()
    {
        var a = new Aa();
        String r = a.<String>usar(x -> x, "a");
        a.<String>usar(x -> x, "b");
        String s = a.usar(x -> x, "c");
    }
}
