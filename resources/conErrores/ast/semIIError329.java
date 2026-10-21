///[Error:s|15]
// metodo generico llamado con super: se infiere Alfa desde el argumento y no conforma con el destino - ln: 15
class Alfa { }

class Base {
    <U> U id(U x)
    {
        return x;
    }
}

class Hija extends Base {
    void m()
    {
        String s = super.id(new Alfa());
    }
}

class Init{
    static void main()
    { }
}
