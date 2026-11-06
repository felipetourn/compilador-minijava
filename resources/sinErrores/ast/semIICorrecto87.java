// Cuerpos de lambdas void: asignacion a su propio parametro, postfijo sobre el parametro, creacion de objeto, llamada estatica sin calificar (metodo estatico de la clase) y llamada que devuelve valor descartado; parametro con el nombre de un atributo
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

class Caja {
    int x;

    Caja(int v)
    {
        x = v;
    }

    static int doble(int v)
    {
        return v * 2;
    }

    void probar()
    {
        Accion a = x -> x = 5;
        Accion b = x -> x++;
        Accion c = x -> new Caja(x);
        Accion d = x -> doble(x);
        Accion e = x -> Caja.doble(x);
        Op f = x -> doble(x);
        a.ejecutar(1);
        b.ejecutar(2);
    }
}

class Init{
    static void main()
    { }
}
