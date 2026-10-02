///[Error:m|9]
// Un metodo generico no puede redefinir a uno no generico (aunque tengan el mismo borrado)

class Padre {
    void m(Object x) { }
}

class Hijo extends Padre {
    <T> void m(T x) { }
}
