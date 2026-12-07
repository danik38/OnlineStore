# Практический проект №1 • Java OOP

**Тема 4: Интернет-магазин**
Студент: Абралиев Данаел, группа 24.249 Smart-технологии

Запуск: открыть папку в IntelliJ IDEA, пометить `src` как Sources Root, запустить `Main`.

Тестовые данные: администратор `admin` / `admin123`, 6 товаров. Покупателей регистрируют через меню.

## Классы (16)

Main, ConsoleMenu, AuthService, ProductService, OrderService, User, Customer, Admin,
Product, Electronics, Clothing, Cart, CartItem, Order, Payment, AppException

## 

|Требование||
|-|-|
|Инкапсуляция, getters/setters|все классы: private поля + геттеры/сеттеры|
|Конструкторы|все классы|
|Наследование|User -> Customer / Admin; Product -> Electronics / Clothing|
|Абстракция|абстрактные классы User и Product (`getRole()`, `getFinalPrice()`)|
|@Override|Customer, Admin, Electronics, Clothing, toString()|
|Полиморфизм|`CartItem.getSum()` вызывает `product.getFinalPrice()` через ссылку Product; `List<User>` в AuthService|
|Ассоциация|Customer <-> Order, Order -> Customer|
|Агрегация|ProductService содержит Product (товары создаются в Main и живут отдельно)|
|Композиция|Customer создаёт Cart, Cart создаёт CartItem; без покупателя корзины нет|
|Зависимость|OrderService создаёт Payment при оплате|
|try / catch / throw / throws|AppException; throw в сервисах, catch в ConsoleMenu|
|Scanner|ConsoleMenu|

## Статусы заказа

NEW (ждёт оплаты) -> PAID -> SHIPPED (отправляет админ); из NEW можно перейти в CANCELLED.
Товар списывается со склада при оформлении заказа и возвращается при отмене.

## Цена

* Electronics: цена + 5% (расширенная гарантия).
* Clothing: скидка 10%.

