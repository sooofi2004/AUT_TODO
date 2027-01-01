package ir.aut.todo.domain;

public record ListName(String value) {
    public ListName {
        value = Text.checked(value, 40, "نام فهرست");
    }
}
