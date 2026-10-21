///[SinErrores]
// Redefinicion de toString y sobrecarga de debugPrint

class Alfa {
    String toString() { return null; }
    void debugPrint() { }
    static void debugPrint(int a, int b) { }
}
