"""
_debug.py — drop-in trace helper for every solution in this folder.

HOW TO USE
  1. from _debug import DEBUG, trace, tracefn
  2. Flip DEBUG = True to turn tracing on (leave False for normal runs / tests).
  3. Put a trace(...) call at each numbered step from the step-flow chart, e.g.:

        for i, x in enumerate(nums):
            need = target - x
            trace("step2", i=i, x=x, need=need, seen=seen)   # matches chart step 2
            ...

  4. Or wrap a whole function to log its args and return value:

        @tracefn
        def two_sum(nums, target): ...

Every trace line is prefixed with [trace] and the call depth, so nested
recursion (backtracking, DFS, DP) reads as an indented tree.
"""
import functools

DEBUG = False           # <-- set True to enable tracing
_depth = 0              # current recursion depth (for indentation)


def trace(label="", **kv):
    """Print one labelled step with keyword state. No-op when DEBUG is False."""
    if not DEBUG:
        return
    pad = "  " * _depth
    parts = " ".join(f"{k}={v!r}" for k, v in kv.items())
    print(f"[trace]{pad} {label} {parts}".rstrip())


def tracefn(fn):
    """Decorator: log a function's call args, return value, and depth."""
    @functools.wraps(fn)
    def wrapper(*args, **kwargs):
        global _depth
        if DEBUG:
            pad = "  " * _depth
            print(f"[trace]{pad} -> {fn.__name__}({args}, {kwargs})")
        _depth += 1
        try:
            result = fn(*args, **kwargs)
        finally:
            _depth -= 1
        if DEBUG:
            pad = "  " * _depth
            print(f"[trace]{pad} <- {fn.__name__} = {result!r}")
        return result
    return wrapper


if __name__ == "__main__":
    DEBUG = True

    @tracefn
    def demo_two_sum(nums, target):
        seen = {}
        for i, x in enumerate(nums):
            need = target - x
            trace("step2", i=i, x=x, need=need, seen=dict(seen))
            if need in seen:
                trace("step3-hit", pair=(seen[need], i))
                return [seen[need], i]
            seen[x] = i
        return []

    print("result:", demo_two_sum([2, 7, 11, 15], 9))
