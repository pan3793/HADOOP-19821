## Background

This is a simple project to verify [HADOOP-19821](https://issues.apache.org/jira/browse/HADOOP-19821).

JDK 24 introduces a behavior change on `ServiceLoader`'s returned iterator, `iterator.hasNext()` might throw
`NoClassDefFoundError`, which previously only happened on `iterator.next()`. See more details at OpenJDK
bug report [JDK-8350481](https://bugs.openjdk.org/browse/JDK-8350481)

Another issue is even the [Javadoc](https://docs.oracle.com/en/java/javase/25/docs/api//java.base/java/util/ServiceLoader.html#iterator())
of `ServiceLoader` say

> Its hasNext and next methods can therefore throw a ServiceConfigurationError for any of the reasons specified
> in the Errors section above. To write robust code it is only necessary to catch ServiceConfigurationError when
> using the iterator. If an error is thrown then subsequent invocations of the iterator will make a best effort
> to locate and instantiate the next available provider, but in general such recovery cannot be guaranteed.

but it actually might throw `NoClassDefFoundError`. See more details at OpenJDK bug report
[JDK-8196182](https://bugs.openjdk.org/browse/JDK-8196182)

## Test

```shell
./mvnw clean test
```

### Java 17 and 21

```
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running io.github.pan3793.LegacyServiceLoaderTest
Failed to load a Token implementation, due to:
java.util.ServiceConfigurationError: io.github.pan3793.Token: io.github.pan3793.JsonToken Unable to get public no-arg constructor
load a Token implementation: SimpleToken
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.026 s -- in io.github.pan3793.LegacyServiceLoaderTest
[INFO] Running io.github.pan3793.NewServiceLoaderTest
Failed to load a Token implementation, due to:
java.util.ServiceConfigurationError: io.github.pan3793.Token: io.github.pan3793.JsonToken Unable to get public no-arg constructor
load a Token implementation: SimpleToken
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in io.github.pan3793.NewServiceLoaderTest
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
```

### Java 25
```
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running io.github.pan3793.LegacyServiceLoaderTest
[ERROR] Tests run: 1, Failures: 0, Errors: 1, Skipped: 0, Time elapsed: 0.024 s <<< FAILURE! -- in io.github.pan3793.LegacyServiceLoaderTest
[ERROR] io.github.pan3793.LegacyServiceLoaderTest.legacyLoad -- Time elapsed: 0.015 s <<< ERROR!
java.lang.NoClassDefFoundError: com/fasterxml/jackson/core/JsonProcessingException
        at java.base/java.lang.Class.getDeclaredConstructors0(Native Method)
        at java.base/java.lang.Class.privateGetDeclaredConstructors(Class.java:2985)
        at java.base/java.lang.Class.getConstructor0(Class.java:3180)
        at java.base/java.lang.Class.getConstructor(Class.java:2199)
        at java.base/java.util.ServiceLoader.getConstructor(ServiceLoader.java:623)
        at java.base/java.util.ServiceLoader$LazyClassPathLookupIterator.hasNextService(ServiceLoader.java:1111)
        at java.base/java.util.ServiceLoader$LazyClassPathLookupIterator.hasNext(ServiceLoader.java:1142)
        at java.base/java.util.ServiceLoader$1.hasNext(ServiceLoader.java:1164)
        at java.base/java.util.ServiceLoader$2.hasNext(ServiceLoader.java:1246)
        at io.github.pan3793.LegacyServiceLoaderTest.legacyLoad(LegacyServiceLoaderTest.java:16)
Caused by: java.lang.ClassNotFoundException: com.fasterxml.jackson.core.JsonProcessingException
        at java.base/jdk.internal.loader.BuiltinClassLoader.loadClass(BuiltinClassLoader.java:580)
        at java.base/java.lang.ClassLoader.loadClass(ClassLoader.java:490)
        ... 10 more

[INFO] Running io.github.pan3793.NewServiceLoaderTest
Failed to load a Token implementation, due to:
java.lang.NoClassDefFoundError: com/fasterxml/jackson/core/JsonProcessingException
load a Token implementation: SimpleToken
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in io.github.pan3793.NewServiceLoaderTest
[INFO] 
[INFO] Results:
[INFO] 
[ERROR] Errors: 
[ERROR]   LegacyServiceLoaderTest.legacyLoad:16 » NoClassDefFound com/fasterxml/jackson/core/JsonProcessingException
[INFO] 
[ERROR] Tests run: 2, Failures: 0, Errors: 1, Skipped: 0
```
