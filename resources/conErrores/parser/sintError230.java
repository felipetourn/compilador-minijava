///[Error:super|6]
// super no puede usarse despues de un punto

class Alfa {
    void m() {
        int x = this.super.hashCode();
    }
}
