///Cc.y=2&Cc.x=1&Cc=2&Bb.x=1&Bb=1&Aa.x=1&Aa=1&Dd.z=1&Dd=1&Object=0
// Orden de declaracion: hijos declarados antes que sus padres, clase intermedia sin atributos y clase que implementa una interfaz
class Cc extends Bb {
    int y;
}

class Bb extends Aa {
}

class Aa {
    int x;
}

interface Ii {
    void m();
}

class Dd implements Ii {
    int z;

    void m()
    { }
}

class Init{
    static void main()
    { }
}
