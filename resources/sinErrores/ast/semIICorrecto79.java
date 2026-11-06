// Metodo generico declarado en una interfaz y llamado a traves de la interfaz, con inferencia y con argumentos explicitos
interface Id {
    <T> T id(T x);
}

class Impl implements Id {
    <T> T id(T x)
    {
        return x;
    }
}

class Init{
    static void main()
    {
        Id i = new Impl();
        String s = i.id("a");
        String t = i.<String>id("b");
    }
}
