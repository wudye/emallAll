{@link ...} 是 Javadoc 的内联标签，用来在生成的文档中创建指向类/方法/字段的超链接，并且在编译时会校验引用是否存在。你在注释里看到的 {@link GlobalErrorCodeConstants} 和 {@link ServiceErrorCodeRange} 就是指向这两个枚举/类的定义，便于阅读文档时跳转查看它们的具体说明。
要点：
会在生成的 Javadoc 中显示为可点击链接。
可以写完整签名或加显示文本：{@link com.pkg.ClassName} 或 {@link ClassName 自定义说明}。
如果引用不可解析，javadoc 会给出警告


@see 是 Javadoc 的标签，用于在生成的文档中添加“参见（See Also）”条目，指向相关的类、方法、字段或外部 URL。常见要点：
放在 Javadoc 注释内部，通常出现在描述末尾或专门的 See Also 区段。
可以写类全名、类成员签名、{@link ...} 或一个 URL。
可以出现多次，每个 @see 都会产生一个条目。
与 {@link ...} 的区别：@see 生成单独的 See Also 列表条目；{@link ...} 在文本中内联产生链接。

/**
* 处理用户请求。
*
* @see com.example.UserService
* @see com.example.UserDao#getById(java.lang.Long)
* @see <a href="https://example.com/docs">接口文档</a>
  */
  public class UserController { ... }
