# microservice-sdk-spring-processor 使用

## 适用范围

该`SDK`仅适用于`Spring`应用，不适用于`SpringBoot`应用。
如果启动入口`main`方法中有除创建`Spring`以外的特殊处理则要提取方法额外处理。

## 使用

### 引入依赖

在`pom`文件中添加

```java
<dependency>
<groupId>com.yuanrong.m2s</groupId>
<artifactId>microservice-sdk-spring-processor</artifactId>
<version>1.0.0</version>
</dependency>
```

### 配置

* 如果是纯注解形式的`Spring`的应用则不用再做额外的配置。
* 如果是基于`XML`的应用则要在任意类(建议配置类)添加`ConfigResource`注解。
  注解内容为配置文件路径，比如`applicationContext.xml`。

### 实现接口

`SDK`中提供了`com.yuanrong.sdk.api.Handler`接口，新建类实现该接口并使用`@FunctionHandler`注解标识即可开始进行业务处理。
参考代码。

```java

@FunctionHandler
public class MyHandler implements Handler {
    @Autowired
    private MyService myService;

    @Override
    public APIGTriggerResponse handle(APIGTriggerEvent event, Context context) {
        APIGTriggerResponse response = new APIGTriggerResponse();
        String service = this.myService.service();
        response.setBody(service);
        return response;
    }
}
```

使用了`@FunctionHandler`注解之后默认会生成一个该类名+"Handler"组成的函数入口类，比如在`MyHandler`类上添加该注解
则会生成名为`MyHandlerHandler`的入口类，建议起名时结尾不带`Handler`
，因为会拼接。该注解支持自定义名字，比如`@FunctionHandler("Custom")`
就会生成名为`CustomHandler`的入口类。包名暂时都是`com.yuanrong.function`。

> 生成的类可以在本地查看，相对项目路径为`target/generated-sources/annotations/com/yuanrong/function`。

### 部署

将函数执行入口修改为`com.yuanrong.function.`+`@FunctionHandler`所在类的类名+`Handler`+`.handle`即可。
比如`com.yuanrong.function.CustomHandler.handle`。