///[Error:T|4]
// Parametro de tipo repetido en la declaracion de un metodo generico - ln: 4
class Aa {
    <T, T> T dup(T x)
    {
        return x;
    }
}

class Init{
    static void main()
    { }
}
