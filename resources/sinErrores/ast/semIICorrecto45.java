// instanceof con tipos predefinidos y propias en distintas posiciones
interface Figura { }

interface Pred {
    boolean probar(Object x);
}

class Alfa {
    boolean b = this instanceof Alfa;

    boolean recibir(boolean x) {
        return x;
    }

    boolean m(Object o) {
        boolean r = o instanceof Alfa;
        r = o instanceof Figura;
        r = o instanceof Object;
        r = o instanceof String;
        if (o instanceof Alfa) r = !r;
        Pred p = x -> x instanceof Alfa;
        return o instanceof Alfa;
    }
}
