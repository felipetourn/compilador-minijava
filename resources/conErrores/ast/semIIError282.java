///[Error:toString|6]
// Cuerpo de un metodo generico: no se pueden llamar metodos sobre un valor del parametro de tipo - ln: 6
class Util {
    static <U> void m(U x)
    {
        String s = x.toString();
    }
}

class Init{
    static void main()
    { }
}
