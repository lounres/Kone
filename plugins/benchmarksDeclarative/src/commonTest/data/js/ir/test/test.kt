interface Foo

fun foo(foo: Foo) {}

fun bar() {
    foo(
        object : Foo {}
    )
}