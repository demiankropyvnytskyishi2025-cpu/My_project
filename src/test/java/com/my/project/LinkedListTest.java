package com.my.project;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LinkedListTest {

    @Test
    void testAddAndSize() {
        Linked_List<Integer> list = new Linked_List<>();
        list.add(10);
        list.add(5);
        list.add(20);

        // Перевіряємо розмір
        assertEquals(3, list.size());

        // Оскільки у вас add_sorted, елементи мають бути в порядку зростання
        assertEquals(10, list.get(0));
        assertEquals(5, list.get(1));
        assertEquals(20, list.get(2));
    }

    @Test
    void testRemove() {
        Linked_List<String> list = new Linked_List<>();
        list.add("B");
        list.add("A");

        list.remove(0); // Видаляємо "A" (індекс 0 після сортування)

        assertEquals(1, list.size());
        assertEquals("A", list.get(0));
    }
}
