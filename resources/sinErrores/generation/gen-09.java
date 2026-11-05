///izqCajader&5005&exitosamente
// Referencias: null, this devuelto, accesos encadenados a atributos de otro objeto y toString de Object que devuelve el nombre de la clase (logro toString REAL, siempre activo)
class Caja {
    Caja otra;
    int v;

    Caja(int x)
    {
        v = x;
        otra = null;
    }

    Caja yo()
    {
        return this;
    }
}

class Init{
    static void main()
    {
        var c = new Caja(5000);
        c.otra = new Caja(5);
        System.printS("izq");
        System.printS(c.toString());
        System.printSln("der");
        debugPrint(c.yo().v + c.otra.v);
    }
}
