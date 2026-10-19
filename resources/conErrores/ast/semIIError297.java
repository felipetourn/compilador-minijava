///[Error:x|8]
// Dentro de la clase que lo declara, el atributo privado no se accede a traves de una subclase (no se hereda) - ln: 8
class Alfa {
    private int x;

    int m(Beta b)
    {
        return b.x;
    }
}

class Beta extends Alfa { }

class Init{
    static void main()
    { }
}
