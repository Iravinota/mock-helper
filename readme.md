# mock helper

在使用mockito进行测试时，经常遇到下列问题：

- 需要测试的函数funcA()调用了另一个函数funcB()，但是funcB()特别复杂，或者已经单独测试过了，再执行一遍funcB()完全没必要，有什么方法不执行funcB()？
- 私有函数如何单独执行测试？
- 匿名/lambda函数如何进行mock？

我们提供了两个支持类：

- ReflectionHelper: 使用反射，执行私有方法，获取内部类型，等
- MockHelper: 直接修改字节码，清空函数的执行体，设置返回类型和异常值

测试实例参看helper-demos
