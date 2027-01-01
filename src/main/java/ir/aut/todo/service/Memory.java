package ir.aut.todo.service;

import ir.aut.todo.domain.*;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Memory {
    final Map<String, User> users = new LinkedHashMap<>();
    final Map<Long, TodoList> lists = new LinkedHashMap<>();
    final Map<Long, Task> tasks = new LinkedHashMap<>();
    long nextList = 1;
    long nextTask = 1;
}
