///[Error:instanceof|4]
// Construcciones de Java que MiniJava no tiene: ninguna debe aceptarse.
// Se excluyen &, |, ^ y ~ porque los rechaza el analizador lexico, no el sintactico.
class Clase1 { void m() { var x = a instanceof Persona; } }
class Clase2 { void m() { var x = (Persona) a; } }
class Clase3 { void m() { var x = Persona.class; } }
class Clase4 { void m() { var x = a.new Persona(); } }
class Clase5 { void m() { a += 1; } }
class Clase6 { void m() { a -= 1; } }
class Clase7 { void m() { var x = a >>> b; } }
class Clase8 { void m() { var x = Persona::crear; } }
class Clase9 { void m() { do { } while (flag); } }
class Clase10 { void m() { switch (a) { } } }
class Clase11 { void m() { try { } catch (Persona e) { } } }
class Clase12 { void m() { throw new Persona(); } }
class Clase13 { void m() { etiqueta: while (flag) ; } }
class Clase14 { void m(int... a) { } }
class Clase15 { final int a; }
class Clase16 { void m() throws Persona { } }
class Clase17 { { } }
class Clase18 { static { } }
class Clase19 implements Ia, Ib { }
class Clase20 extends Ia, Ib { }
