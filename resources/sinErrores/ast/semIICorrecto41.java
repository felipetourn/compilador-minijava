// Genericos anidados en expresiones y sentencias: encadenado con sustitucion, atributos de un generico instanciado con otro generico, parametros, retorno, foreach sobre MiniIterable con argumento generico, lambda e igualdad
interface Funcion<T> {
    T aplicar(T x);
}

class Caja<T> {
    T dato;

    T obtener()
    {
        return dato;
    }
}

class Envoltorio<T> {
    Caja<T> interna;
}

class Lista<T> implements MiniIterable<Caja<T>> {
    void start() { }

    Caja<T> next()
    {
        return null;
    }

    boolean hasNext()
    {
        return false;
    }
}

class A1 {
    Caja<Caja<String>> m2(Caja<Caja<String>> c)
    {
        return c;
    }

    void m1(Envoltorio<Caja<String>> e, Lista<String> l)
    {
        Caja<Caja<String>> cc = new Caja<Caja<String>>();
        String s = cc.obtener().obtener();
        cc.dato = new Caja<String>();
        cc.obtener().dato = "texto";
        Caja<String> c = e.interna.obtener();
        s = e.interna.dato.dato;
        cc = m2(cc);
        for (Caja<String> x : l) s = x.obtener();
        for (var x : l) s = x.dato;
        Funcion<Caja<String>> f = y -> y;
        c = f.aplicar(c);
        boolean b = cc == m2(cc);
    }
}

class Init{
    static void main()
    { }
}
