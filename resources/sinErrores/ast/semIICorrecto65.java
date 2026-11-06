// Metodos genericos con visibilidad explicita: public y private
class Aa {
    public <T> T uno(T x)
    {
        return x;
    }

    private <T> T dos(T x)
    {
        return x;
    }
}

class Init{
    static void main()
    { }
}
