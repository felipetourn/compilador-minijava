///[Error:Uno|4]
// Herencia circular entre tres interfaces

interface Uno extends Dos {
}

interface Dos extends Tres {
}

interface Tres extends Uno {
}
