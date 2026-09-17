///[Error:->|3]
// Limites del parentesis y de la lambda
class Clase1 { void m() { var x = ((a)) -> a; } }
class Clase2 { void m() { var x = (a.b) -> c; } }
class Clase3 { void m() { var x = (a = b) -> c; } }
class Clase4 { void m() { var x = (a ? b : c) -> d; } }
class Clase5 { void m() { var x = (Fabrica.crear()) -> a; } }
class Clase6 { void m() { var x = (this) -> a; } }
class Clase7 { void m() { var x = (a, b); } }
class Clase8 { void m() { var x = (); } }
class Clase9 { void m() { var x = () -> (); } }
class Clase10 { void m() { var x = (a)(b); } }
class Clase11 { void m() { var x = a.b -> c; } }
class Clase12 { void m() { var x = this -> c; } }
class Clase13 { void m() { var x = a.b()(); } }
class Clase14 { void m() { var x = a()(); } }
class Clase15 { void m() { var x = (a, b) -> a, c; } }
