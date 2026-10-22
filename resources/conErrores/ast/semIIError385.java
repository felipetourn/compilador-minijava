///[Error:debugPrint|10]
// Un receptor de tipo interfaz no dispone de los metodos estaticos de Object - ln: 10
interface Forma {
    int area();
}

class A1 {
    void m1(Forma f)
    {
        f.debugPrint(1);
    }
}

class Init{
    static void main()
    { }
}
