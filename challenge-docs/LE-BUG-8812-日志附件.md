# LE-BUG-8812 联调附件（日志 / 请求 / DB / 工单）

## 堆栈与请求

```text
2026-08-01T21:14:03.201+08:00  INFO 7 --- [nio-8960-exec-4] c.l.b.security.AuthInterceptor : auth ok userId=2 path=/api/shopping-lists
2026-08-01T21:14:03.208+08:00  DEBUG 7 --- [nio-8960-exec-4] c.l.b.service.DishService : requireAccessibleDishes size=2 ids=[2101,2102]
2026-08-01T21:14:03.215+08:00  DEBUG 7 --- [nio-8960-exec-4] c.l.b.mapper.DishIngredientMapper : <==      Total: 7
2026-08-01T21:14:03.216+08:00  ERROR 7 --- [nio-8960-exec-4] c.l.b.api.GlobalExceptionHandler :

java.lang.NullPointerException: Cannot invoke "java.math.BigDecimal.multiply(java.math.BigDecimal)" because "quantityValue" is null
        at com.label.bookstore3399.service.ShoppingListService.lambda$create$2(ShoppingListService.java:83)
        at java.base/java.util.LinkedHashMap.computeIfAbsent(LinkedHashMap.java:722)
        at com.label.bookstore3399.service.ShoppingListService.create(ShoppingListService.java:79)
        at com.label.bookstore3399.service.ShoppingListService$$SpringCGLIB$$0.create(<generated>)
        at com.label.bookstore3399.controller.ShoppingListController.create(ShoppingListController.java:32)
        at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
        at org.springframework.aop.support.AopUtils.invokeJoinpointUsingReflection(AopUtils.java:354)
        at org.springframework.web.method.support.InvocableHandlerMethod.doInvoke(InvocableHandlerMethod.java:255)
        at org.springframework.web.servlet.mvc.method.annotation.ServletInvocableHandlerMethod.invokeAndHandle(ServletInvocableHandlerMethod.java:118)
        at org.springframework.web.servlet.DispatcherServlet.doDispatch(DispatcherServlet.java:1088)
        ... 48 common frames omitted

---- BEGIN REQUEST DUMP ----
POST /api/shopping-lists
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.******redacted******
Content-Type: application/json

{
  "name": "回归-空白单位",
  "dishIds": [2101, 2102, 2101],
  "servingsByDish": { "2101": 1, "2102": 1 }
}
---- END REQUEST DUMP ----
```

## DB 快照（dish_ingredient）

```text
id=9001 dish_id=2101 ingredient_id=3(鸡蛋) qty=2.00 unit='个'
id=9002 dish_id=2101 ingredient_id=8(盐)   qty=3.00 unit='克'
id=9003 dish_id=2102 ingredient_id=3(鸡蛋) qty=3.00 unit=' 个'
id=9004 dish_id=2102 ingredient_id=8(盐)   qty=2.00 unit='克'
id=9005 dish_id=2102 ingredient_id=11(葱)  qty=NULL unit='根'
id=9006 dish_id=2101 ingredient_id=21(油)  qty=0.00 unit='毫升'
id=9007 dish_id=2102 ingredient_id=21(油)  qty=0.00 unit='毫升'
```

## 历史 flaky 对比（非本次堆栈）

```text
2026-07-30T10:02:11.044+08:00  INFO  ... create shopping list id=556 itemCount=6
2026-07-30T10:02:11.050+08:00  DEBUG ... unit raw=' 个' key='3:: 个'   # trim 未生效会出现带空格 key
2026-07-30T10:02:11.051+08:00  DEBUG ... unit raw='个' key='3::个'
2026-07-30T10:02:11.052+08:00  WARN  ... duplicate visual rows for ingredient=鸡蛋
```

## 客服工单噪声

```text
工单 #48219：用户说「鸡蛋买双份了」；截图显示两行鸡蛋 2个 / 3个。
工单 #48227：用户说页面转圈后 toast「请求失败」，控制台 Network 500。
工单 #48230：客服用关键词「采购清单」搜索不到旧文案「至少选择一个菜品」。
工单 #48231：无关——烹饪步骤图片 404。
工单 #48235：无关——推荐点击埋点重复。
```
