///[Error:super|13]
// La llamada a super debe ser la primera sentencia del constructor - ln: 13
class Base {
    Base(int n)
    {
    }
}

class Hija extends Base {
    Hija()
    {
        return;
        super(1);
    }
}

class Init{
    static void main()
    { }
}
