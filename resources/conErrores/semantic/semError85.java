///[Error:valor|5]
// Redefinicion incorrecta en una clase declarada antes que su padre

class Hijo extends Padre {
    boolean valor() { }
}

class Padre {
    int valor() { }
}
