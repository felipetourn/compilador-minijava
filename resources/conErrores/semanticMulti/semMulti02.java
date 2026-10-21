///[Error:Object|4][Error:System|7][Error:Delta|14]
// Redeclarar una clase predefinida es un error, pero la predefinida se conserva

class Object {
}

class System {
}

class Beta {
    String toString() { return null; }
}

class Gama extends Delta {
}
