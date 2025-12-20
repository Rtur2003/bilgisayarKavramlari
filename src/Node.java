/**
 * Package-private node for Queue implementation.
 * Encapsulation: not exposed outside package.
 */
class Node {
    int data;
    Node next;

    public Node(int data) {
        this.data = data;
        this.next = null;

    }
}
