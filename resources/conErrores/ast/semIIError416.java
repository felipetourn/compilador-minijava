///[Error:est|13]
// Argumento de tipo explicito estatico que no conforma con el argumento real - ln: 13
class Aa {
    static <T> T est(T x)
    {
        return x;
    }
}

class Init{
    static void main()
    {
        var s = Aa.<Init>est("x");
    }
}
