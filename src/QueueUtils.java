public class QueueUtils {
    public static boolean areEqual(Queue q1, Queue q2){
        if (q1 == null || q2 == null) {
            return q1 == q2; // Both null = equal
        }
        
        if (q1.size() != q2.size())
            return false;

        Node n1 = q1.getFront();
        Node n2 = q2.getFront();

        while (n1 != null && n2 != null) {
            if (n1.data != n2.data)
                return false;
            n1 = n1.next;
            n2 = n2.next;

        }
        return true;

    }
}
