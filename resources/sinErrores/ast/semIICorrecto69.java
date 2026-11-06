// Metodo generico declarado en una interfaz e implementado en una clase
interface Identidad {
    <T> T identidad(T x);
}

class Aa implements Identidad {
    <T> T identidad(T x)
    {
        return x;
    }
}

class Init{
    static void main()
    { }
}
