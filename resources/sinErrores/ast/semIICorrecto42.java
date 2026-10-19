// Diamante: inferencia desde los argumentos del constructor (cota inferior, igualdad dentro de un generico, desde un subtipo y desde un arreglo, la mas general de varias cotas, null y lambdas no aportan, sin informacion queda Object, el destino tiene prioridad, anidados y con el parametro de la clase) y diamantes en ramas de ternarios
interface Funcion<T> {
    T aplicar(T x);
}

class Caja<T> {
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

    T copiaDato()
    {
        var otra = new Caja<>(dato);
        return otra.obtener();
    }
}

class Sub extends Caja<String> { }

class Par<T> {
    Par(T a, T b)
    {
    }

    T primero()
    {
        return null;
    }
}

class Recibe<T> {
    Recibe(Caja<T> c)
    {
    }

    T dar()
    {
        return null;
    }
}

class Arreglo<T> {
    Arreglo(T[] xs)
    {
    }

    T primero()
    {
        return null;
    }
}

class Aplicador<T> {
    Aplicador(Funcion<T> f)
    {
    }
}

class A1 { }

class B1 extends A1 { }

class Uso {
    void m1(boolean b)
    {
        String s = new Caja<>("x").obtener();
        var c = new Caja<>("y");
        s = c.dato;
        String t = new Recibe<>(new Caja<String>()).dar();
        String u = new Recibe<>(new Sub()).dar();
        String v = new Arreglo<>(new String[2]).primero();
        A1 a = new Par<>(new B1(), new A1()).primero();
        String w = new Par<>(null, "z").primero();
        var ap = new Aplicador<>(x -> x);
        Object o = new Caja<>().obtener();
        Caja<Object> co = new Caja<>("texto");
        String n = new Caja<>(new Caja<>("q")).obtener().obtener();
        Caja<String> tc = b ? new Caja<>() : new Caja<String>("r");
        Caja<String> tp = b ? (new Caja<>()) : new Caja<>("s");
        var tv = b ? new Caja<>("a") : new Caja<>("b");
        s = tv.dato;
        new Caja<>("sentencia");
    }
}

class Init{
    static void main()
    { }
}
