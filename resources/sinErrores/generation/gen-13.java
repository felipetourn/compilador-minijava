///13101&exitosamente
// main heredado por una subclase (no cuenta como repetido) y main con parametros junto al valido (otra aridad, no es error)
class Base{
    static void main()
    {
        debugPrint(13101);
    }

    static void main(int x)
    { }
}

class Hija extends Base{
}
