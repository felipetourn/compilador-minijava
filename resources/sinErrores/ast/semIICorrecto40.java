// Diamante: inferencia desde el destino en declaracion, asignacion, return, argumento, atributo, inicializador de arreglo, parentesis y cuerpo de lambda; a traves de interfaces implementadas, con genericos anidados y con el parametro de la clase; sin destino que lo determine se infiere Object (var, sentencia, encadenado y destino Object)
interface Contenedor<T> {
    T obtener();
}

interface Fabrica {
    Caja<String> crear();
}

class Caja<T> implements Contenedor<T> {
    T dato;

    Caja(T x)
    {
        dato = x;
    }

    Caja()
    {
    }

    T obtener()
    {
        return dato;
    }

    Caja<T> copia()
    {
        Caja<T> c = new Caja<>(dato);
        return new Caja<>();
    }
}

class Par<T> implements Contenedor<Caja<T>> {
    Caja<T> obtener()
    {
        return null;
    }
}

class A1 {
    Caja<String> atributo = new Caja<>("hola");

    Caja<String> m2(Caja<String> c)
    {
        return new Caja<>();
    }

    void m1()
    {
        Caja<String> a = new Caja<>();
        a = new Caja<>("texto");
        Contenedor<String> c = new Caja<>();
        Contenedor<Caja<String>> p = new Par<>();
        Caja<Caja<String>> anidada = new Caja<>(new Caja<>("y"));
        String t = anidada.obtener().obtener();
        Caja<String> r = m2(new Caja<>());
        Caja<String>[] cs = new Caja<String>[]{ new Caja<>(), new Caja<>("z") };
        Caja<String> q = (new Caja<>());
        Fabrica f = () -> new Caja<>();
        Object o = new Caja<>();
        var v = new Caja<>();
        v.dato = "objeto";
        new Caja<>();
        Object w = new Caja<>().obtener();
    }
}

class Init{
    static void main()
    { }
}
