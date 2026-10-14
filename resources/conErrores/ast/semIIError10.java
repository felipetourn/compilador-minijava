///[Error:Fantasma|6]
// Tipo no declarado en una local dentro del bloque de un if: las ramas se chequean - ln: 6
class A1 {
    void m1()
    {
        if (true) { Fantasma x; }
    }
}

class Init{
    static void main()
    { }
}
