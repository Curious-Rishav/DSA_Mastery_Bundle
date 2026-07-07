import java.util.*;

/*
 * ============================================================
 *  PATTERN 06 - STACK
 * ============================================================
 * WHEN TO USE
 *   LIFO order: matching brackets, undo, expression evaluation,
 *   or whenever the most-recent unresolved item is what you need
 *   next. Push to defer, pop to resolve.
 *
 * GENERIC TEMPLATE (pseudocode)
 *   stack = []
 *   for token:
 *       if opens: stack.push(token)
 *       elif closes: top = stack.pop(); combine
 * ============================================================
 */
public class Pattern06Stack {

    /*
     * Problem  : Valid Parentheses   LeetCode: valid-parentheses
     * Pattern  : Stack   TC: O(n)   SC: O(n)
     */
    static boolean isValid(String s) {
        Map<Character, Character> pairs = Map.of(')', '(', ']', '[', '}', '{'); // closer -> opener
        Deque<Character> stack = new ArrayDeque<>();
        for (char ch : s.toCharArray()) {
            if (pairs.containsKey(ch)) {                    // a closing bracket
                if (stack.isEmpty() || stack.pop() != pairs.get(ch)) return false;
            } else {
                stack.push(ch);                             // an opening bracket
            }
        }
        return stack.isEmpty();                             // nothing left unmatched
    }

    /*
     * Problem  : Min Stack   LeetCode: min-stack
     * Pattern  : Stack + auxiliary "running minimum" stack (all ops O(1))
     */
    static class MinStack {
        private final Deque<Integer> stack = new ArrayDeque<>();  // real values
        private final Deque<Integer> mins = new ArrayDeque<>();   // running minimums

        void push(int val) {
            stack.push(val);
            // new running min = smaller of val and previous min
            mins.push(mins.isEmpty() ? val : Math.min(val, mins.peek()));
        }
        void pop()   { stack.pop(); mins.pop(); }            // keep both in lock-step
        int top()    { return stack.peek(); }
        int getMin() { return mins.peek(); }                 // O(1) minimum
    }

    /*
     * Problem  : Evaluate Reverse Polish Notation   LeetCode: evaluate-reverse-polish-notation
     * Pattern  : Stack (postfix evaluation)   TC: O(n)   SC: O(n)
     */
    static int evalRPN(String[] tokens) {
        Deque<Integer> stack = new ArrayDeque<>();
        Set<String> ops = Set.of("+", "-", "*", "/");
        for (String tok : tokens) {
            if (ops.contains(tok)) {
                int b = stack.pop();          // second operand popped first
                int a = stack.pop();
                switch (tok) {
                    case "+" -> stack.push(a + b);
                    case "-" -> stack.push(a - b);
                    case "*" -> stack.push(a * b);
                    default  -> stack.push(a / b);  // Java int division truncates toward zero
                }
            } else {
                stack.push(Integer.parseInt(tok));
            }
        }
        return stack.peek();
    }

    private static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); }

    public static void main(String[] args) {
        check(isValid("()[]{}"), "valid1");
        check(!isValid("(]"), "valid2");
        check(!isValid("([)]"), "valid3");
        check(isValid("{[]}"), "valid4");

        MinStack ms = new MinStack();
        ms.push(-2); ms.push(0); ms.push(-3);
        check(ms.getMin() == -3, "min1");
        ms.pop();
        check(ms.top() == 0, "min2");
        check(ms.getMin() == -2, "min3");

        check(evalRPN(new String[]{"2", "1", "+", "3", "*"}) == 9, "rpn1");
        check(evalRPN(new String[]{"4", "13", "5", "/", "+"}) == 6, "rpn2");
        check(evalRPN(new String[]{"10", "6", "9", "3", "+", "-11", "*", "/", "*", "17", "+", "5", "+"}) == 22, "rpn3");

        System.out.println("06 Stack: all tests passed");
    }
}
