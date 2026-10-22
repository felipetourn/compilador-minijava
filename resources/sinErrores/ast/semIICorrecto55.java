// Receptores de tipo interfaz: disponen de los metodos de instancia de Object (toString) en interfaces propias, genericas instanciadas, heredadas y funcionales
interface Forma {
    int area();
}

interface Figura extends Forma {
}

interface Contenedor<T> {
    T obtener();
}

class A1 {
    void m1(Forma f, Figura g, Contenedor<String> c)
    {
        String s = f.toString();
        s = g.toString();
        s = c.toString();
        s = c.obtener().toString();
        Forma h = () -> 1;
        h.toString();
        var t = f.toString().toString();
    }
}

class Init{
    static void main()
    { }
}
