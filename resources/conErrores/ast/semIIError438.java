///[Error:q|14]
// Instanciacion sin captura: el parametro U del metodo no se confunde con el U del receptor Caja<U> - ln: 14
class Caja<T> {
    <U> T tomar(U u)
    {
        return null;
    }
}

class Alfa {
    <U> void m(Caja<U> c, String s)
    {
        U r = c.tomar(s);
        String q = c.tomar(s);
    }
}

class Init{
    static void main()
    { }
}
