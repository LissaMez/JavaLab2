import java.util.Scanner;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;


class MyList<T> {
    private Object[] data;
    private int size;

    public MyList() {
        data = new Object[10];
        size = 0;
    }

    public void add(T value) {
        if (size == data.length) {
            resize();
        }
        data[size++] = value;
    }

    @SuppressWarnings("unchecked")
    public T get(int index) {
        return (T) data[index];
    }

    public int size() {
        return size;
    }

    private void resize() {
        Object[] newData = new Object[data.length * 2];
        for (int i = 0; i < data.length; i++) {
            newData[i] = data[i];
        }
        data = newData;
    }
}


class MyQueue<T> {
    private Object[] data;
    private int head = 0, tail = 0, size = 0;

    public MyQueue() {
        data = new Object[16];
    }

    public void enqueue(T value) {
        if (size == data.length) resize();
        data[tail] = value;
        tail = (tail + 1) % data.length;
        size++;
    }

    @SuppressWarnings("unchecked")
    public T dequeue() {
        T val = (T) data[head];
        head = (head + 1) % data.length;
        size--;
        return val;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    private void resize() {
        Object[] newArr = new Object[data.length * 2];
        for (int i = 0; i < size; i++) {
            newArr[i] = data[(head + i) % data.length];
        }
        head = 0;
        tail = size;
        data = newArr;
    }
}


class TrieNode {
    TrieNode[] children;
    boolean isEnd;

    public TrieNode() {
        children = new TrieNode[26];
        isEnd = false;
    }
}


class Trie {
    private TrieNode root = new TrieNode();

    public void insert(String word) {
        TrieNode node = root;
        for (char c : word.toCharArray()) {
            int idx = c - 'a';
            if (idx < 0 || idx >= 26) continue; 
            if (node.children[idx] == null) {
                node.children[idx] = new TrieNode();
            }
            node = node.children[idx];
        }
        node.isEnd = true;
    }

    public boolean delete(String word) {
        return delete(root, word, 0);
    }

    private boolean delete(TrieNode node, String word, int depth) {
        if (node == null) return false;

        if (depth == word.length()) {
            if (!node.isEnd) return false;
            node.isEnd = false;
            return isEmptyNode(node);
        }

        int idx = word.charAt(depth) - 'a';
        if (idx < 0 || idx >= 26) return false;

        if (delete(node.children[idx], word, depth + 1)) {
            node.children[idx] = null;
            return !node.isEnd && isEmptyNode(node);
        }
        return false;
    }

    private boolean isEmptyNode(TrieNode node) {
        for (int i = 0; i < 26; i++) {
            if (node.children[i] != null) return false;
        }
        return true;
    }

    public boolean contains(String word) {
        TrieNode node = findNode(word);
        return node != null && node.isEnd;
    }

    public boolean startsWith(String prefix) {
        return findNode(prefix) != null;
    }

    public MyList<String> getByPrefix(String prefix) {
        MyList<String> result = new MyList<>();
        TrieNode node = findNode(prefix);

        if (node == null) return result;

        MyQueue<Pair> queue = new MyQueue<>();
        queue.enqueue(new Pair(node, prefix));

        while (!queue.isEmpty()) {
            Pair p = queue.dequeue();
            TrieNode cur = p.node;
            String word = p.word;

            if (cur.isEnd) {
                result.add(word);
            }

            for (int i = 0; i < 26; i++) {
                if (cur.children[i] != null) {
                    char next = (char) ('a' + i);
                    queue.enqueue(new Pair(cur.children[i], word + next));
                }
            }
        }
        return result;
    }

    public MyList<String> getAllWords() {
        return getByPrefix("");
    }

    private TrieNode findNode(String s) {
        TrieNode node = root;
        for (char c : s.toCharArray()) {
            int idx = c - 'a';
            if (idx < 0 || idx >= 26) return null;
            if (node.children[idx] == null) return null;
            node = node.children[idx];
        }
        return node;
    }

    static class Pair {
        TrieNode node;
        String word;

        Pair(TrieNode n, String w) {
            node = n;
            word = w;
        }
    }
}


class FileManager {
    private static final String FILENAME = "words.txt";

    public static void saveWords(Trie trie) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILENAME))) {
            MyList<String> allWords = trie.getAllWords();
            for (int i = 0; i < allWords.size(); i++) {
                writer.println(allWords.get(i));
            }
            System.out.println("Слова сохранены в файл: " + FILENAME);
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении в файл: " + e.getMessage());
        }
    }

    public static void loadWords(Trie trie) {
        if (!Files.exists(Paths.get(FILENAME))) {
            System.out.println("Файл слов не найден. Будет создан новый при сохранении.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(FILENAME))) {
            String line;
            int count = 0;
            while ((line = reader.readLine()) != null) {
                line = line.trim().toLowerCase();
                if (!line.isEmpty()) {
                    trie.insert(line);
                    count++;
                }
            }
            System.out.println("Загружено слов из файла: " + count);
        } catch (IOException e) {
            System.out.println("Ошибка при чтении файла: " + e.getMessage());
        }
    }
}

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Trie trie = new Trie();

        System.out.println("Загрузка слов из файла...");
        FileManager.loadWords(trie);

        while (true) {
            System.out.println("\nКоманды:");
            System.out.println("1) insert <word> - добавить слово");
            System.out.println("2) contains <word> - проверить слово");
            System.out.println("3) starts <prefix> - проверить префикс");
            System.out.println("4) list <prefix> - показать слова по префиксу");
            System.out.println("5) delete <word> - удалить слово");
            System.out.println("6) listall - показать все слова");
            System.out.println("7) save - сохранить слова в файл");
            System.out.println("8) exit - выход");

            System.out.print("> ");
            String cmd = sc.next();

            if (cmd.equals("insert")) {
                String w = sc.next().toLowerCase();
                trie.insert(w);
                System.out.println("Добавлено: " + w);
            }
            else if (cmd.equals("contains")) {
                String w = sc.next().toLowerCase();
                System.out.println("Слово '" + w + "' " + (trie.contains(w) ? "найдено" : "не найдено"));
            }
            else if (cmd.equals("starts")) {
                String p = sc.next().toLowerCase();
                System.out.println("Префикс '" + p + "' " + (trie.startsWith(p) ? "существует" : "не существует"));
            }
            else if (cmd.equals("list")) {
                String p = sc.next().toLowerCase();
                MyList<String> list = trie.getByPrefix(p);
                System.out.println("Найдено слов: " + list.size());
                for (int i = 0; i < list.size(); i++) {
                    System.out.println((i + 1) + ") " + list.get(i));
                }
            }
            else if (cmd.equals("delete")) {
                String w = sc.next().toLowerCase();
                if (trie.delete(w)) {
                    System.out.println("Слово '" + w + "' удалено");
                } else {
                    System.out.println("Слово '" + w + "' не найдено");
                }
            }
            else if (cmd.equals("listall")) {
                MyList<String> list = trie.getAllWords();
                System.out.println("Всего слов: " + list.size());
                for (int i = 0; i < list.size(); i++) {
                    System.out.println((i + 1) + ") " + list.get(i));
                }
            }
            else if (cmd.equals("save")) {
                FileManager.saveWords(trie);
            }
            else if (cmd.equals("exit")) {

                System.out.println("Сохранение слов перед выходом...");
                FileManager.saveWords(trie);
                break;
            }
            else {
                System.out.println("Неизвестная команда");
            }
        }
        
        sc.close();
    }
}