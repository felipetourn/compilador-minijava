// instanceof con clases e interfaces no genericas a la derecha, propias y predefinidas, en condiciones, asignaciones, retornos, argumentos, inicializaciones de atributos y lambdas
interface Forma { }

interface Pred {
    boolean probar(Object x);
}

class Alfa {
    boolean b = this instanceof Alfa;

    boolean recibir(boolean x)
    {
        return x;
    }

    boolean m(Object o)
    {
        boolean r = o instanceof Alfa;
        r = o instanceof Forma;
        r = o instanceof Object;
        r = o instanceof String;
        r = o instanceof System;
        if (o instanceof Alfa) r = !r;
        while (o instanceof Forma) o = null;
        r = recibir(o instanceof Alfa);
        Pred p = x -> x instanceof Alfa;
        return o instanceof Alfa;
    }
}

class Init{
    static void main()
    { }
}
