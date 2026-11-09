///[Error:x|6]
// Foreach sobre un MiniIterable<T> en un metodo generico con variable String - ln: 6
class Alfa {
    <T> void recorrer(MiniIterable<T> it)
    {
        for (String x : it) { }
    }
}

class Init{
    static void main()
    { }
}
