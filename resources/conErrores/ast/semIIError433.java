///[Error:==|6]
// Cuerpo de un metodo generico: == entre un valor del parametro de tipo y un String (T solo conforma consigo mismo) - ln: 6
class Alfa {
    <T> boolean igual(T x, String s)
    {
        return x == s;
    }
}

class Init{
    static void main()
    { }
}
