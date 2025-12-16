public class MyHashMap<K, V> {
    //Узел для хранения пар ключ-значенеи
    private static class Node<K, V> {
        K key;
        V value;
        Node<K, V> next;

        Node(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    //Массив для хранения элементов (Бакетов)
    private Node<K, V>[] table;
    private int size;

    //Конструктор
    @SuppressWarnings("unchecked")
    public MyHashMap() {
        table = (Node<K, V>[]) new Node[16];
        size = 0;
    }

    //Метод PUT
    public V put(K key, V value) {
        //Если ключ содержит null, обабатываем методом для null ключа
        if (key == null) {
            return putForNullKey(value);
        }

        int index = getIndex(key);
        Node<K, V> current = table[index];

        //Проверяем есть ли такой ключ
        while (current != null) {
            if (current.key.equals(key)) {
                V oldValue = current.value;
                current.value = value;
                return oldValue;
            }
            current = current.next;
        }

        //Добавляем новый узел в начало списка
        Node<K, V> newNode = new Node<>(key, value);
        newNode.next = table[index];
        table[index] = newNode;
        size++;

        return null;
    }

    //Обработка null ключа
    public V putForNullKey(V value) {
        int index = 0; //null будет в нулевом бакете
        Node<K, V> current = table[index];

        //Проверяем есть ли такой ключ
        while (current != null) {
            if (current.key == null) {
                V oldValue = current.value;
                current.value = value;
                return oldValue;
            }
            current = current.next;
        }

        //Добавляем новый узел в начало списка
        Node<K, V> newNode = new Node<>(null, value);
        newNode.next = table[index];
        table[index] = newNode;
        size++;

        return null;
    }

    //Метод GET
    public V get(K key) {
        //Если ключ содержит null, обабатываем методом для null ключа
        if (key == null) {
            return getForNullKey();
        }

        int index = getIndex(key);
        Node<K, V> current = table[index];

        while (current != null) {
            if (current.key.equals(key)) {
                return current.value;
            }
            current = current.next;
        }
        return null;
    }

    //Обработка null ключа
    public V getForNullKey() {
        Node<K, V> current = table[0];

        while (current != null) {
            if (current.key == null) {
                return current.value;
            }
            current = current.next;
        }
        return null;
    }

    //Метод REMOVE
    public V remove(K key) {
        //Если ключ содержит null, обабатываем методом для null ключа
        if (key == null) {
            return removeForNullKey();
        }

        int index = getIndex(key);
        Node<K, V> current = table[index];
        Node<K, V> prev = null;

        while (current != null) {
            if (current.key.equals(key)) {
                if (prev == null) {
                    table[index] = current.next;
                } else {
                    prev.next = current.next;
                }
                size--;
                return current.value;
            }
            prev = current;
            current = current.next;
        }

        return null;
    }

    //Метод REMOVE
    public V removeForNullKey() {
        int index = 0;
        Node<K, V> current = table[index];
        Node<K, V> prev = null;

        while (current != null) {
            if (current.key == null) {
                if (prev == null) {
                    table[index] = current.next;
                } else {
                    prev.next = current.next;
                }
                size--;
                return current.value;
            }
            prev = current;
            current = current.next;
        }

        return null;
    }

    //Вспомогательный метод
    private int getIndex(K key) {
        if (key == null) return 0;
        int hash = key.hashCode();
        return Math.abs(hash) % table.length;
    }

    // Проверка наличия ключа
    public boolean containsKey(K key) {
        return get(key) != null;
    }

    //Переопределение equals
    @Override
    public boolean equals(Object obj) {
        //Проверка ссылки на самого себя
        if (this == obj) return true;

        //Проверка типа
        if (obj == null || getClass() != obj.getClass()) return false;

        //Приведение типа
        MyHashMap<K, V> otherMap = (MyHashMap<K, V>) obj;

        //Проверка размера
        if (this.size != otherMap.size) return false;

        //Проверка всех элементов
        for (int i = 0; i < table.length; i++) {
            Node<K, V> current = table[i];
            while (current != null) {
                Object value = otherMap.get(current.key);

                //Если ключа нет в другой карте
                if (value == null) {

                    //Проверяем, есть ли null значение для этого ключа в другой карте
                    if (!otherMap.containsKey(current.key)) {
                        return false;
                    }
                }

                //Если значения не равны
                else if (!value.equals(current.value)) {
                    return false;
                }
                current = current.next;
            }
        }
        return true;
    }

    // Переопределение hashCode
    @Override
    public int hashCode() {
        int result = 0;
        for (int i = 0; i < table.length; i++) {
            Node<K, V> current = table[i];
            while (current != null) {

                //Комбинируем hashCode ключа и значения
                int keyHash = (current.key == null) ? 0 : current.key.hashCode();
                int valueHash = (current.value == null) ? 0 : current.value.hashCode();

                //Используем формулу, похожую на стандартную HashMap
                result += keyHash ^ valueHash;
                current = current.next;
            }
        }
        return result;
    }
}