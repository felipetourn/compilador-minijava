///9971&9972&9973&9974&9975&9976&9977&9978&<lambda ok>&<Lambda>&9979&exitosamente
// Logro Minilambdas E5: lambda como objeto de una clase sintetica (unica instancia en .DATA) cuya VT tiene el cuerpo en el offset del metodo funcional; lambda en variable, como argumento y como retorno, en las ramas de un ternario, void con efecto, de dos parametros (orden de los parametros), sin parametros en un offset distinto de 1 (Proveedor convive con Funcion en Ambas), lambda que devuelve otra lambda, interfaz funcional generica y toString de una lambda
interface Funcion {
    int aplicar(int x);
}

interface Accion {
    void ejecutar(int x);
}

interface Doble {
    int combinar(int a, int b);
}

interface Proveedor {
    int dar();
}

interface Fabrica {
    Funcion crear(int k);
}

interface Transformador<T> {
    T transformar(T x);
}

class Ambas implements Funcion, Proveedor {
    int aplicar(int x)
    {
        return x + 1;
    }

    int dar()
    {
        return 9979;
    }
}

class Init{
    static int usar(Funcion f, int x)
    {
        return f.aplicar(x);
    }

    static Funcion elegir(boolean b)
    {
        return b ? (x -> x + 1) : (x -> x - 1);
    }

    static void mostrar(String s)
    {
        System.printS("<");
        System.printS(s);
        System.printSln(">");
    }

    static void main()
    {
        Funcion f = x -> x * 2;
        debugPrint(f.aplicar(4985) + 1);
        debugPrint(Init.usar(x -> x + 9970, 2));
        debugPrint(Init.elegir(true).aplicar(9972));
        debugPrint(Init.elegir(false).aplicar(9975));
        Accion a = x -> System.printIln(x);
        a.ejecutar(9975);
        Doble d = (p, q) -> (p * 100) + q;
        debugPrint(d.combinar(99, 76));
        Proveedor pr = () -> 9977;
        debugPrint(pr.dar());
        Fabrica fa = k -> x -> x + 9970;
        Funcion g = fa.crear(1);
        debugPrint(g.aplicar(8));
        Transformador<String> t = s -> s;
        Init.mostrar(t.transformar("lambda ok"));
        Init.mostrar(f.toString());
        Proveedor pa = new Ambas();
        debugPrint(pa.dar());
    }
}
