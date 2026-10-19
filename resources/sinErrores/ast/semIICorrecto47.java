// instanceof con conversiones posibles: misma clase, hacia arriba y hacia abajo, clase no final contra interfaz e interfaz contra clase no final, interfaces entre si, clase final que implementa la interfaz, jerarquias selladas con un subtipo non-sealed o que implementa la interfaz (permits explicito e implicito), Object en ambos lados y genericos instanciados contra subclases
interface Forma { }

interface Otra { }

class Alfa { }

class Beta extends Alfa { }

final class Hoja implements Forma { }

sealed class Base permits Rama, Hoja2 { }

non-sealed class Rama extends Base { }

final class Hoja2 extends Base { }

sealed interface Figura permits Circulo { }

final class Circulo implements Figura, Forma { }

sealed class Animal { }

non-sealed class Perro extends Animal { }

class Caja<T> { }

class SubCaja extends Caja<String> { }

class Uso {
    boolean m(Object o, Alfa a, Beta b, Forma f, Hoja h, Base base, Figura fig, Animal an, Caja<String> c)
    {
        boolean r = a instanceof Alfa;
        r = a instanceof Beta;
        r = b instanceof Alfa;
        r = a instanceof Forma;
        r = f instanceof Alfa;
        r = f instanceof Otra;
        r = h instanceof Forma;
        r = f instanceof Hoja;
        r = base instanceof Forma;
        r = fig instanceof Forma;
        r = an instanceof Forma;
        r = o instanceof Hoja;
        r = f instanceof Object;
        r = c instanceof SubCaja;
        r = c instanceof Object;
        return r;
    }
}

class Init{
    static void main()
    { }
}
