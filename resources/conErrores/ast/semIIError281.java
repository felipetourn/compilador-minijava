///[Error:return|6]
// Cuerpo de un metodo generico: el parametro de tipo no tiene la cota implicita Object - ln: 6
class Util {
    static <U> Object m(U x)
    {
        return x;
    }
}

class Init{
    static void main()
    { }
}
