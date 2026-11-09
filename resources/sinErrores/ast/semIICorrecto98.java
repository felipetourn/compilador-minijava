// Inferencia por el supertipo minimo comun de los argumentos, como en Java: clase comun, interfaz comun elegida por el destino y var
interface Nombrable { }

interface Mostrable { }

class Alfa { }

class Beta extends Alfa { }

class Gamma extends Alfa { }

class Delta implements Nombrable, Mostrable { }

class Epsilon implements Nombrable, Mostrable { }

class Util {
    static <T> T elegir(T a, T b)
    {
        return a;
    }

    void m()
    {
        Alfa x = elegir(new Beta(), new Gamma());
        var v = elegir(new Beta(), new Gamma());
        Alfa w = v;
        Nombrable n = elegir(new Delta(), new Epsilon());
        Mostrable o = elegir(new Delta(), new Epsilon());
    }
}

class Init{
    static void main()
    { }
}
