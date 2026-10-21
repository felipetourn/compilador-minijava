// Super combinado: diamante como argumento de la llamada al constructor de un padre generico anidado, encadenado sobre el resultado de super, parentesis con instanceof, privados usados por el padre a traves de metodos publicos y constructor sin llamada al padre aunque este no tenga constructor sin parametros
class Caja<T> {
    T dato;
    private int usos;

    Caja(T d)
    {
        dato = d;
    }

    Caja()
    {
    }

    T obtener()
    {
        usos++;
        return dato;
    }

    int cantidad()
    {
        return usos;
    }
}

class Par<T> extends Caja<Caja<T>> {
    Par(T x)
    {
        super(new Caja<>(x));
    }

    T primero()
    {
        return super.obtener().obtener();
    }

    Caja<T> interna()
    {
        return super.dato;
    }
}

class Texto extends Caja<String> {
    Texto()
    {
        super("a");
    }

    Texto(Caja<String> c)
    {
        super(c.obtener());
    }

    boolean esTexto(Object o)
    {
        return (super.obtener() instanceof Object) && (o instanceof Texto);
    }

    int veces()
    {
        return super.cantidad();
    }
}

class SinLlamada extends Par<String> {
    SinLlamada(int n)
    {
    }

    String m()
    {
        return super.primero();
    }
}

class Init{
    static void main()
    { }
}
