///[SinErrores]
// instanceof (logro Instanceof): despues de un identificador, de una llamada, de un acceso encadenado, de this,
// de null, de una creacion y de expresiones parentizadas; seguido de otros binarios, en condiciones, ternarios,
// argumentos, retornos, inicializaciones de atributos y locales, y en el cuerpo de una lambda

interface Pred {
    boolean probar(Object x);
}

class Alfa {
    Alfa x;
    boolean b = this instanceof Alfa;

    boolean m(Object o, Alfa a) {
        boolean r = o instanceof Alfa;
        r = a.m(o, a) instanceof Object;
        r = a.x instanceof Alfa && r;
        r = this instanceof Object;
        r = null instanceof Alfa;
        r = new Alfa() instanceof Object;
        r = (o) instanceof Alfa;
        r = (o instanceof Alfa);
        r = o instanceof Alfa == r;
        if (o instanceof Alfa) { }
        while (o instanceof Alfa || r) { }
        for (var i = 0; o instanceof Alfa; i = i + 1) { }
        var t = o instanceof Alfa ? 1 : 2;
        m(o instanceof Alfa ? o : null, a);
        Pred p = y -> y instanceof Alfa || y instanceof Object;
        return o instanceof Alfa;
    }
}
