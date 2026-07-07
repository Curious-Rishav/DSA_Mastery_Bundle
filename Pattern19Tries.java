import java.util.*;

/*
 * ============================================================
 *  PATTERN 19 - TRIES (Prefix Trees)
 * ============================================================
 * WHEN TO USE
 *   Prefix queries, autocomplete, dictionary lookups, or scanning
 *   a board for many words at once. A trie stores strings by shared
 *   prefix, so prefix operations cost O(word length) regardless of
 *   how many words are stored.
 * ============================================================
 */
public class Pattern19Tries {

    static class TrieNode {
        Map<Character, TrieNode> children = new HashMap<>();
        boolean isEnd = false;                 // a word terminates here
    }

    /* Implement Trie  -  implement-trie-prefix-tree   all ops O(word length) */
    static class Trie {
        private final TrieNode root = new TrieNode();
        void insert(String word) {
            TrieNode node = root;
            for (char ch : word.toCharArray())
                node = node.children.computeIfAbsent(ch, k -> new TrieNode());  // create path
            node.isEnd = true;
        }
        boolean search(String word) {
            TrieNode node = find(word);
            return node != null && node.isEnd;  // exact word, not just a prefix
        }
        boolean startsWith(String prefix) { return find(prefix) != null; }
        private TrieNode find(String s) {
            TrieNode node = root;
            for (char ch : s.toCharArray()) {
                node = node.children.get(ch);
                if (node == null) return null;
            }
            return node;
        }
    }

    /* Design Add and Search Words ('.' = any char)  -  design-add-and-search-words-data-structure */
    static class WordDictionary {
        private final TrieNode root = new TrieNode();
        void addWord(String word) {
            TrieNode node = root;
            for (char ch : word.toCharArray())
                node = node.children.computeIfAbsent(ch, k -> new TrieNode());
            node.isEnd = true;
        }
        boolean search(String word) { return dfs(root, word, 0); }
        private boolean dfs(TrieNode node, String word, int i) {
            if (i == word.length()) return node.isEnd;
            char ch = word.charAt(i);
            if (ch == '.') {                    // wildcard: try every child
                for (TrieNode child : node.children.values())
                    if (dfs(child, word, i + 1)) return true;
                return false;
            }
            TrieNode nxt = node.children.get(ch);
            return nxt != null && dfs(nxt, word, i + 1);
        }
    }

    /* Word Search II  -  word-search-ii   TC O(m*n*4^L) SC O(total chars)
       Build one trie of all words, then DFS the board once against it. */
    static List<String> findWords(char[][] board, String[] words) {
        TrieNode root = new TrieNode();
        for (String w : words) {                // load words into a shared trie
            TrieNode node = root;
            for (char ch : w.toCharArray())
                node = node.children.computeIfAbsent(ch, k -> new TrieNode());
            node.isEnd = true;
        }
        Set<String> found = new HashSet<>();
        for (int r = 0; r < board.length; r++)
            for (int c = 0; c < board[0].length; c++)
                dfsBoard(board, r, c, root, new StringBuilder(), found);
        return new ArrayList<>(found);
    }
    private static void dfsBoard(char[][] b, int r, int c, TrieNode node,
                                 StringBuilder path, Set<String> found) {
        if (r < 0 || c < 0 || r >= b.length || c >= b[0].length) return;
        char ch = b[r][c];
        if (ch == '#' || !node.children.containsKey(ch)) return;  // visited or no word continues
        TrieNode nxt = node.children.get(ch);
        path.append(ch);
        if (nxt.isEnd) found.add(path.toString());               // completed a word
        b[r][c] = '#';                          // mark visited
        dfsBoard(b, r + 1, c, nxt, path, found); dfsBoard(b, r - 1, c, nxt, path, found);
        dfsBoard(b, r, c + 1, nxt, path, found); dfsBoard(b, r, c - 1, nxt, path, found);
        b[r][c] = ch;                           // restore
        path.deleteCharAt(path.length() - 1);   // backtrack path
    }

    private static void check(boolean c, String m) { if (!c) throw new AssertionError(m); }

    public static void main(String[] args) {
        Trie t = new Trie();
        t.insert("apple");
        check(t.search("apple"), "trie1");
        check(!t.search("app"), "trie2");
        check(t.startsWith("app"), "trie3");
        t.insert("app");
        check(t.search("app"), "trie4");

        WordDictionary wd = new WordDictionary();
        for (String w : new String[]{"bad", "dad", "mad"}) wd.addWord(w);
        check(!wd.search("pad"), "wd1");
        check(wd.search("bad"), "wd2");
        check(wd.search(".ad"), "wd3");
        check(wd.search("b.."), "wd4");

        char[][] board = {{'o','a','a','n'}, {'e','t','a','e'}, {'i','h','k','r'}, {'i','f','l','v'}};
        List<String> res = findWords(board, new String[]{"oath", "pea", "eat", "rain"});
        Collections.sort(res);
        check(res.equals(List.of("eat", "oath")), "wordsII");

        System.out.println("19 Tries: all tests passed");
    }
}
