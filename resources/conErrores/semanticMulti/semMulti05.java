///[Error:Omega|4][Error:Gama|5][Error:Delta|6][Error:Zeta|7][Error:Eta|8]
// Se reporta el primer error de cada miembro y se sigue con el siguiente, aunque falle el encabezado

class Alfa extends Omega {
    void m(Gama g) { }
    void n(int a, Delta d, Epsilon e) { }
    Zeta z;
    Alfa(Eta h) { }
}
