///[Error:implements|3]
// Encabezados de clase e interfaz mal formados
class Clase1 extends Base implements Otra {
    int a;
}

class {
    int b;
}

interface Inter1 implements Otra {
    int m();
}

class Clase2 extends {
    int c;
}

class Clase3 extends Base extends Otra {
    int d;
}

class Clase4
    int e;
}

interface Inter2 extends {
    int m();
}
