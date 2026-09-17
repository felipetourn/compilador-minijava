///[Error:,|3]
// Limites de creacion e inicializacion de arreglos
class Clase1 { void m() { var x = new int[]{,}; } }
class Clase2 { void m() { var x = new int[]{1,,}; } }
class Clase3 { void m() { var x = new int[]{,1}; } }
class Clase4 { void m() { var x = new int[1]{1}; } }
class Clase5 { void m() { var x = new int[]; } }
class Clase6 { void m() { var x = new [3]; } }
class Clase7 { void m() { var x = new int[3][]; } }
class Clase8 { void m() { var x = new Lista<>[3]; } }
class Clase9 { void m() { int[] a = {1, 2}; } }
class Clase10 { void m() { var x = new int[]{1, 2; } }
class Clase11 { void m() { var x = new int[][]{ {1, 2 }; } }
class Clase12 { void m() { var x = new int[](); } }
