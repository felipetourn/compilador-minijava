// Sobrecarga por aridad de metodos genericos, con inferencia y con argumentos explicitos
class Aa {
    <T> T elegir(T x)
    {
        return x;
    }

    <T> T elegir(T x, T y)
    {
        return y;
    }
}

class Init{
    static void main()
    {
        var a = new Aa();
        String s = a.elegir("x");
        String t = a.elegir("x", "y");
        String u = a.<String>elegir("x", "y");
    }
}
