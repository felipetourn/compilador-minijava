///[Error:?|6]
// Las ramas del ternario no conforman en ninguna direccion: int y boolean - ln: 6
class A1 {
    void m1(boolean b)
    {
        var y = b ? 1 : true;
    }
}

class Init{
    static void main()
    { }
}
