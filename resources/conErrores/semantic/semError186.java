///[Error:m|9]
// void y un tipo de retorno concreto no son la misma firma

class Padre {
    void m() { }
}

class Alfa extends Padre {
    int m() { }
}
