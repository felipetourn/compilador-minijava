///[Error:m|6]
// La clave de un metodo es (nombre, aridad): la genericidad no salva una declaracion repetida

class Alfa {
    <T> T m(T t) { }
    void m(int n) { }
}
