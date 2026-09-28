///[Error:x|9]
// Atributo con el mismo nombre que uno heredado con distinto tipo

class Padre {
    int x;
}

class Hijo extends Padre {
    boolean x;
}
