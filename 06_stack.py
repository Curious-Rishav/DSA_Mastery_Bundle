"""
============================================================
 PATTERN 06 — STACK
============================================================
WHEN TO USE
  LIFO order: matching brackets, undo, expression evaluation,
  or any time the most-recent unresolved item is what you need
  next. Push to defer, pop to resolve.

GENERIC TEMPLATE (pseudocode)
  stack = []
  for token:
      if opens/pushes: stack.append(token)
      elif closes/resolves:
          top = stack.pop(); combine
============================================================
"""
from typing import List


def is_valid(s: str) -> bool:
    """
    Problem  : Valid Parentheses
    LeetCode : https://leetcode.com/problems/valid-parentheses/
    Pattern  : Stack
    TC       : O(n)      SC: O(n)

    PSEUDOCODE
      pairs = { ')':'(', ']':'[', '}':'{' }
      stack = []
      for ch:
          if ch is closer:
              if stack empty or stack.pop() != pairs[ch]: return False
          else: stack.push(ch)
      return stack is empty
    """
    pairs = {')': '(', ']': '[', '}': '{'}  # closer -> its matching opener
    stack: List[str] = []
    for ch in s:
        if ch in pairs:                     # a closing bracket
            # must match the most recent opener
            if not stack or stack.pop() != pairs[ch]:
                return False
        else:                               # an opening bracket
            stack.append(ch)
    return not stack                        # valid only if nothing left unmatched


class MinStack:
    """
    Problem  : Min Stack (push/pop/top/getMin all O(1))
    LeetCode : https://leetcode.com/problems/min-stack/
    Pattern  : Stack + auxiliary "running minimum" stack

    PSEUDOCODE
      keep a second stack whose top is always the min of the main stack.
      on push(x): mins.push(min(x, mins.top))
      on pop(): pop both
      getMin(): mins.top
    """
    def __init__(self):
        self.stack: List[int] = []          # the real values
        self.mins: List[int] = []           # mins[i] = min of stack[0..i]

    def push(self, val: int) -> None:
        self.stack.append(val)
        # new running minimum = smaller of val and previous minimum
        self.mins.append(val if not self.mins else min(val, self.mins[-1]))

    def pop(self) -> None:
        self.stack.pop()
        self.mins.pop()                     # keep the two stacks in lock-step

    def top(self) -> int:
        return self.stack[-1]

    def getMin(self) -> int:
        return self.mins[-1]                # O(1) minimum lookup


def eval_rpn(tokens: List[str]) -> int:
    """
    Problem  : Evaluate Reverse Polish Notation
    LeetCode : https://leetcode.com/problems/evaluate-reverse-polish-notation/
    Pattern  : Stack (postfix evaluation)
    TC       : O(n)      SC: O(n)

    PSEUDOCODE
      stack = []
      for tok:
          if operator: b=pop; a=pop; push(a op b)
          else: push(int(tok))
      return stack[0]
    """
    stack: List[int] = []
    ops = {"+", "-", "*", "/"}
    for tok in tokens:
        if tok in ops:
            b = stack.pop()                 # note order: second operand popped first
            a = stack.pop()
            if tok == "+":
                stack.append(a + b)
            elif tok == "-":
                stack.append(a - b)
            elif tok == "*":
                stack.append(a * b)
            else:
                # truncate toward zero (LeetCode spec), not Python floor division
                stack.append(int(a / b))
        else:
            stack.append(int(tok))          # operand
    return stack[0]


if __name__ == "__main__":
    assert is_valid("()[]{}") is True
    assert is_valid("(]") is False
    assert is_valid("([)]") is False
    assert is_valid("{[]}") is True

    ms = MinStack()
    ms.push(-2); ms.push(0); ms.push(-3)
    assert ms.getMin() == -3
    ms.pop()
    assert ms.top() == 0
    assert ms.getMin() == -2

    assert eval_rpn(["2", "1", "+", "3", "*"]) == 9
    assert eval_rpn(["4", "13", "5", "/", "+"]) == 6
    assert eval_rpn(["10", "6", "9", "3", "+", "-11", "*", "/", "*", "17", "+", "5", "+"]) == 22
    print("06 Stack: all tests passed")
