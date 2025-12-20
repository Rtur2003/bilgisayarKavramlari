/**
 * Queue implementation with defensive bounds checking and
 * proper encapsulation.
 */
public class Queue {
    private Node front;
    private Node rear;
    private int size;

    public Queue () {
        front = rear = null;
        size = 0;

    }
    
    public void enqueue(int data) {
        Node newNode = new Node(data);
        if (rear == null) {
            front = rear = newNode;

        }
        else {
            rear.next = newNode;
            rear = newNode;

        }
        size++;


    }
    
    public int dequeue() {
        if (front == null) {
            throw new IllegalStateException("Cannot dequeue from empty queue");
        }
        int value = front.data;
        front = front.next;
        if (front == null)
            rear = null;
        size--;
        return value;

    }
    
    public int peek() {
        if (front == null) {
            throw new IllegalStateException("Cannot peek empty queue");
        }
        return front.data;
    }
    
    public boolean isEmpty() {
        return front == null;

    }
    
    public int size() {
        return size;
    }
    
    public void printQueue() {
        if (isEmpty()) {
            System.out.println("Queue is empty");
            return;
        }
        System.out.print("Queue: ");
        Node temp = front;
        while (temp != null) {
            System.out.print(temp.data + " ");
            temp = temp.next;

        }
        System.out.println();
    }
    
    // Package-private access for QueueUtils
    Node getFront() {
        return front;
    }

    public static void main(String[] args){
        Queue q1 = new Queue ();
        Queue q2 = new Queue ();

        q1.enqueue(10);
        q1.enqueue(20);
        q1.enqueue(30);

        q1.enqueue(10);
        q1.enqueue(20);
        q1.enqueue(30);

        q1.printQueue();
        q1.printQueue();

        System.out.println ( " eşit mi ? " + QueueUtils.areEqual ( q1 , q2 ));

        q2.dequeue();
        q2.enqueue(40);

        System.out.println ( " eşit mi ? " + QueueUtils.areEqual ( q1 , q2 ));


    }


}
