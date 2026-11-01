///3101&3202&3303&hola mundo&3404&exitosamente
// Herencia: atributos heredados, redefinicion con despacho dinamico desde una variable del tipo padre, llamada con super y Strings
class Animal {
    int patas;

    void setPatas(int p)
    {
        patas = p;
    }

    int codigo()
    {
        return 3101;
    }

    String nombre()
    {
        return "hola";
    }
}

class Perro extends Animal {
    int extra;

    int codigo()
    {
        return 3202;
    }

    int codigoPadre()
    {
        return super.codigo() + 202;
    }
}

class Init{
    static void main()
    {
        Animal a = new Animal();
        debugPrint(a.codigo());
        a = new Perro();
        debugPrint(a.codigo());
        var p = new Perro();
        debugPrint(p.codigoPadre());
        System.printS(p.nombre());
        System.printSln(" mundo");
        p.setPatas(3400);
        p.extra = 4;
        debugPrint(p.patas + p.extra);
    }
}
