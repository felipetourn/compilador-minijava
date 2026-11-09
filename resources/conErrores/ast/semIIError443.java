///[Error:a|17]
// Metodo generico heredado de un padre generico instanciado: el retorno se ve como String y no conforma con Alfa - ln: 17
class Base<E> {
    <T> E tomar(T x)
    {
        return null;
    }
}

class Derivada extends Base<String> { }

class Alfa {
    void m()
    {
        Derivada d = new Derivada();
        String s = d.tomar(new Alfa());
        Alfa a = d.tomar(new Alfa());
    }
}

class Init{
    static void main()
    { }
}
