///[Error:{|4]
// Arreglos: inicializador sin new, dimensiones sin tamanio, elementos faltantes
class Clase1 {
    void m() { int[] a = {1, 2}; }
}

class Clase2 {
    void m() { var a = new int[3][]; }
}

class Clase3 {
    void m() { var a = new int[]; }
}

class Clase4 {
    void m() { var a = new int[]{1, , 2}; }
}

class Clase5 {
    void m() { var a = new int[3]{1, 2}; }
}

class Clase6 {
    void m() { var a = new [3]; }
}

class Clase7 {
    void m() { var a = new int[]{1 2}; }
}

class Clase8 {
    void m() { var a = new int[]{{1, 2}; }
}
