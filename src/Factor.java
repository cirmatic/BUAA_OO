public interface Factor {

    Poly toPoly();

    String toString();

    Term derive();
}
