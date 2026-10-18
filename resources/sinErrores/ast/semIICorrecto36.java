// Tipos genericos sin argumento permitidos solo en clausulas de herencia e implementacion (Semantica 5.2), junto con usos instanciados
class Caja<T> {
}

interface Gen<T> {
}

class Crudo extends Caja {
}

class Impl implements Gen {
}

interface Sub extends Gen {
}

class A1 {
    Caja<String> c;
    Caja<Caja<String>>[] cs;

    Gen<A1> m1(Crudo cr, Impl im, Sub s)
    {
        var otra = new Caja<Gen<String>>();
        Caja<String>[] varias = new Caja<String>[2];
        return null;
    }
}

class Init{
    static void main()
    { }
}
