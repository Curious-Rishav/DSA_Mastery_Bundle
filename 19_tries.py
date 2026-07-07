"""
============================================================
 PATTERN 19 — TRIES (Prefix Trees)
============================================================
WHEN TO USE
  Prefix queries, autocomplete, dictionary lookups, or scanning a
  board for many words at once. A trie stores strings by shared
  prefix: each node is one character, so prefix operations cost
  O(word length) regardless of how many words are stored.

NODE SHAPE
  children: map char -> child node
  is_end:   True if a word ends at this node
============================================================
"""
from typing import List


class TrieNode:
    def __init__(self):
        self.children = {}                    # char -> TrieNode
        self.is_end = False                   # a word terminates here


class Trie:
    """
    Problem  : Implement Trie (Prefix Tree)   LeetCode: implement-trie-prefix-tree
    insert/search/startsWith all O(word length)
    """
    def __init__(self):
        self.root = TrieNode()

    def insert(self, word: str) -> None:
        node = self.root
        for ch in word:
            node = node.children.setdefault(ch, TrieNode())  # create path as needed
        node.is_end = True                    # mark the final node as a word end

    def search(self, word: str) -> bool:
        node = self._find(word)
        return node is not None and node.is_end   # must be an exact word, not just a prefix

    def starts_with(self, prefix: str) -> bool:
        return self._find(prefix) is not None

    def _find(self, s: str):
        node = self.root
        for ch in s:
            if ch not in node.children:
                return None
            node = node.children[ch]
        return node


class WordDictionary:
    """
    Problem  : Design Add and Search Words ('.' matches any char)
    LeetCode : design-add-and-search-words-data-structure
    """
    def __init__(self):
        self.root = TrieNode()

    def add_word(self, word: str) -> None:
        node = self.root
        for ch in word:
            node = node.children.setdefault(ch, TrieNode())
        node.is_end = True

    def search(self, word: str) -> bool:
        def dfs(node, i):
            if i == len(word):
                return node.is_end
            ch = word[i]
            if ch == ".":                     # wildcard: try every child
                return any(dfs(child, i + 1) for child in node.children.values())
            return ch in node.children and dfs(node.children[ch], i + 1)
        return dfs(self.root, 0)


def find_words(board: List[List[str]], words: List[str]) -> List[str]:
    """
    Problem  : Word Search II (find all words present on the board)
    LeetCode : word-search-ii     TC: O(m*n*4^L)  SC: O(total chars)
    Pattern  : Build a trie of the words, then DFS the board once against it
    """
    root = TrieNode()
    for w in words:                           # load all target words into one trie
        node = root
        for ch in w:
            node = node.children.setdefault(ch, TrieNode())
        node.is_end = True

    rows, cols = len(board), len(board[0])
    found = set()

    def dfs(r, c, node, path):
        if r < 0 or c < 0 or r >= rows or c >= cols:
            return
        ch = board[r][c]
        if ch == "#" or ch not in node.children:
            return                            # visited or no word continues with ch
        nxt = node.children[ch]
        if nxt.is_end:
            found.add(path + ch)              # completed a word
        board[r][c] = "#"                     # mark visited
        for dr, dc in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            dfs(r + dr, c + dc, nxt, path + ch)
        board[r][c] = ch                      # restore on backtrack

    for r in range(rows):
        for c in range(cols):
            dfs(r, c, root, "")
    return list(found)


if __name__ == "__main__":
    t = Trie()
    t.insert("apple")
    assert t.search("apple") is True
    assert t.search("app") is False
    assert t.starts_with("app") is True
    t.insert("app")
    assert t.search("app") is True

    wd = WordDictionary()
    for w in ["bad", "dad", "mad"]:
        wd.add_word(w)
    assert wd.search("pad") is False
    assert wd.search("bad") is True
    assert wd.search(".ad") is True
    assert wd.search("b..") is True

    board = [["o", "a", "a", "n"], ["e", "t", "a", "e"], ["i", "h", "k", "r"], ["i", "f", "l", "v"]]
    res = find_words(board, ["oath", "pea", "eat", "rain"])
    assert sorted(res) == ["eat", "oath"]
    print("19 Tries: all tests passed")
