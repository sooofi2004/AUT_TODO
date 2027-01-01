package ir.aut.todo.domain;

public record Title(String value) {
    public Title {
        value = Text.checked(value, 80, "عنوان کار");
    }
}
